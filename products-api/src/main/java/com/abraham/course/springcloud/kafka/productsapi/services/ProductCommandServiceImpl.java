package com.abraham.course.springcloud.kafka.productsapi.services;

import com.abraham.course.springcloud.kafka.productsapi.messaging.ReplyInbox;
import com.abraham.course.springcloud.kafka.productsapi.models.Command;
import com.abraham.course.springcloud.kafka.productsapi.models.Reply;
import com.abraham.course.springcloud.kafka.productsapi.models.dto.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class ProductCommandServiceImpl implements ProductCommandService {
    public static final String COMMAND_SENT_TO_KAFKA = "***************\n-Command sent to Kafka: {}";
    public static final String LINE_SEPARATOR = "***************\n\n";
    public static final String NO_COMMAND_SENT_TO_KAFKA = "No command sent to Kafka";
    private final StreamBridge bridge;
    private static final Logger logger = LoggerFactory.getLogger(ProductCommandServiceImpl.class);
    private final ReplyInbox replyInbox;
    public ProductCommandServiceImpl(StreamBridge bridge, ReplyInbox replyInbox) {
        this.bridge = bridge;
        this.replyInbox = replyInbox;
    }

    @Override
    public void sendCreate(ProductDto productDto) {
        Command<ProductDto> command = new Command<>("CREATE", null, productDto);
        //add correlationId to the message header to associate the command with the response in the consumer
        Message<Command<ProductDto>> message = MessageBuilder
                .withPayload(command)
                .build();

        boolean sent = bridge.send("command-out-0", message);
        // see binding definition in application.properties

        logger.info(COMMAND_SENT_TO_KAFKA, command);
        logger.info(LINE_SEPARATOR);

        if(!sent){
            logger.error("Failed to send command to Kafka: {}", command);
            throw new IllegalStateException(NO_COMMAND_SENT_TO_KAFKA);
        }
    }

    @Override
    public Reply<?> sendCreateAndAwaitReply(ProductDto productDto, Duration timeout) {
        Command<ProductDto> command = new Command<>("CREATE", null, productDto);
        return sendAndAwait(command, timeout);
    }

    @Override
    public Reply<?> sendReadAndAwaitReply(Long productId, Duration timeout) {
        Command<ProductDto> command = new Command<>("READ", productId, null);
        return sendAndAwait(command, timeout);
    }

    @Override
    public Reply<?> sendReadAllAndAwaitReply(Duration timeout) {
        Command<Object> command = new Command<>("READ_ALL", null, null);
        return sendAndAwait(command, timeout);
    }

    @Override
    public Reply<?> sendUpdateAndAwaitReply(ProductDto productDto, Long id, Duration timeout) {
        Command<ProductDto> command = new Command<>("UPDATE", id, productDto);
        return sendAndAwait(command, timeout);
    }

    @Override
    public Reply<?> sendDeleteAndAwaitReply(Long id, Duration timeout) {
        Command<Object> command = new Command<>("DELETE", id, null);
        return sendAndAwait(command, timeout);
    }

    private Reply<?> sendAndAwait(Command<?> command, Duration timeout) {
        String correlationId = UUID.randomUUID().toString();
        //add correlationId to the message header to associate the command with the response in the consumer
        var futureReply = replyInbox.registerPendingReply(correlationId);

        var message = MessageBuilder
                .withPayload(command)
                .setHeader("correlationId", correlationId)
                .build();

        boolean sent = bridge.send("command-out-0", message);
        // see binding definition in application.properties

        logger.info(COMMAND_SENT_TO_KAFKA, command);
        logger.info("-CorrelationId: {}", correlationId);
        logger.info(LINE_SEPARATOR);

        if(!sent){
            logger.error("Failed to send command to Kafka: {}, CorrelationId: {}", command, correlationId);
            throw new IllegalStateException(NO_COMMAND_SENT_TO_KAFKA);
        }

        try {
            return futureReply.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            throw new RuntimeException("TIMEOUT occurred while waiting for products-commands reply from Kafka", e);
        }
    }
}

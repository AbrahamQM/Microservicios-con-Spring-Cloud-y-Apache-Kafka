package com.abraham.course.springcloud.kafka.productsapi.services;

import com.abraham.course.springcloud.kafka.productsapi.models.Command;
import com.abraham.course.springcloud.kafka.productsapi.models.dto.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductCommandServiceImpl implements ProductCommandService {
    private final StreamBridge bridge;
    private static final Logger logger = LoggerFactory.getLogger(ProductCommandServiceImpl.class);
    public ProductCommandServiceImpl(StreamBridge bridge) {
        this.bridge = bridge;
    }

    @Override
    public void sendCreate(ProductDto productDto) {
        String correlationId = UUID.randomUUID().toString();

        Command<ProductDto> command = new Command<>("create", null, productDto);
        //add correlationId to the message header to associate the command with the response in the consumer
        Message<Command<ProductDto>> message = MessageBuilder
                .withPayload(command)
                .setHeader("correlationId", correlationId)
                .build();

        boolean sent = bridge.send("command-out-0", message);
        // see binding definition in application.properties


        logger.info("\n\n***************\n-Command sent to Kafka: {}", command);
        logger.info("-CorrelationId: {}", correlationId);
        logger.info("***************\n\n");

        if(!sent){
            logger.error("Failed to send command to Kafka: {}, CorrelationId: {}", command, correlationId);
            throw new IllegalStateException("No se envió el comando a kafka");
        }
    }
}

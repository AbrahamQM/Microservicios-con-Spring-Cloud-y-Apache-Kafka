package com.abraham.course.springcloud.kafka.productscommand.handlers;

import com.abraham.course.springcloud.kafka.productscommand.models.Command;
import com.abraham.course.springcloud.kafka.productscommand.models.Reply;
import com.abraham.course.springcloud.kafka.productscommand.models.dto.ProductDto;
import com.abraham.course.springcloud.kafka.productscommand.services.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import java.util.function.Function;

@Configuration
public class ProductCommandConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ProductCommandConsumer.class);
    public static final String SUCCESS = "SUCCESS";
    private final ProductService productService;

    public ProductCommandConsumer(ProductService productService) {
        this.productService = productService;
    }

    //It is defined that method to manage topics in the application.properties file,
    // spring.cloud.function.definition=handleCommand
    @Bean public Function<Message<Command<ProductDto>>, Message<Reply<?>>> handleCommand() {
        return message -> {
            Command<ProductDto> command = message.getPayload();

            String type = command.type() == null ? "" : command.type().toUpperCase();
            Reply<ProductDto> reply = null;
            logger.info("Command received successfully:\n-Type: {} \n-Body: {}\n", type, command.body());

            switch (type) {
                case "CREATE" -> {
                    if(command.body() == null){
                        logger.warn("Create Product command received with null body");
                        reply = new Reply<>("ERROR", "Create empty body", null);
                    }
                    ProductDto productSaved = productService.create(command.body());

                    logger.info("Created product command: name={} price={}",
                            productSaved != null ? productSaved.name() : "Unknown",
                            productSaved != null ? productSaved.price() : "Unknown");

                    reply = reply != null ? reply : new Reply<>(SUCCESS, "Product created successfully", productSaved);
                }

                case "UPDATE" -> {
                    logger.info("Update Product command received: {}", command.body());
                    reply = new Reply<>(SUCCESS, "Update command received", null);
                }
                case "DELETE" -> {
                    logger.info("Delete Product command received: {}", command.body());
                    reply = new Reply<>(SUCCESS, "Delete command received", null);
                }
                case "READ_ALL" -> {
                    logger.info("Read all Products command received: {}", command.body());
                    reply = new Reply<>(SUCCESS, "Read all command received", null);
                }
                case "READ_ONE" -> {
                    logger.info("Read Product by id command received: {}", command.body());
                    reply = new Reply<>(SUCCESS, "Read one command received", null);
                }
                default -> {
                    logger.warn("Command type not recognized: {}", type);
                    reply = new Reply<>("ERROR", "Command type not recognized: " + type, null);
                }
            }

            String correlationId = message.getHeaders().get("correlationId", String.class);
            logger.info("Received correlationId: {}", correlationId);
            MessageBuilder<Reply<?>> outMessage = MessageBuilder.withPayload(reply);
            if (correlationId != null) {
                outMessage.setHeader("correlationId", correlationId);
            }
            return outMessage.build();
        };
    }
}

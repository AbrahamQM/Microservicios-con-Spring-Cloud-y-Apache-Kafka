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
    public static final String ERROR = "ERROR";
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
                    //body null
                    if(command.body() == null){
                        logger.warn("Create Product command received with null body");
                        reply = new Reply<>(ERROR, "Create empty body", null);
                        break;
                    }

                    logger.info("Create Product command received with name: {}", command.body().name());
                    ProductDto productSaved = productService.create(command.body());
                    //error saving product
                    if(productSaved == null){
                        logger.error("Error saving product: {}", command.body());
                        reply = new Reply<>(ERROR, "Error saving product", null);
                        break;
                    }
                    logger.info("Created product command: name={} price={}",productSaved.name(), productSaved.price());
                    reply = new Reply<>(SUCCESS, "Product created successfully", productSaved);
                }

                case "READ" -> {
                    //id received null
                    if(command.id() == null){
                        logger.warn("Read Product by id command received with null id");
                        reply = new Reply<>(ERROR, "Id is required to read a product", null);
                        break;
                    }

                    logger.info("Read Product by id {} command received.", command.id());
                    ProductDto productFound = productService.findById(command.id());
                    //received id but product not found
                    if (productFound == null) {
                        logger.warn("Product with id {} not found", command.id());
                        reply = new Reply<>(ERROR, "Product not found", null);
                        break;
                    }
                    //if product found, return success reply with product
                    reply = new Reply<>(SUCCESS, "Read command received", productFound);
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
                default -> {
                    logger.warn("Command type not recognized: {}", type);
                    reply = new Reply<>(ERROR, "Command type not recognized: " + type, null);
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

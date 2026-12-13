package com.abraham.course.springcloud.kafka.productsapi.controllers;

import com.abraham.course.springcloud.kafka.productsapi.models.Reply;
import com.abraham.course.springcloud.kafka.productsapi.models.dto.ProductDto;
import com.abraham.course.springcloud.kafka.productsapi.services.ProductCommandService;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {
    public static final String MESSAGE = "message";
    public static final String PRODUCT_COMMAND_SENT_SUCCESSFULLY = "Product %s command sent successfully: ";
    public static final String PRODUCT_COMMAND_FAILED = "Product %s command failed: ";
    private final ProductCommandService commandService;

    public ProductController(ProductCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createProduct(@Valid @RequestBody ProductDto productDto) {
//        @Deprecated, replaced by sendCreateAndAwaitReply Request-Reply pattern see documentation from lesson 4
//        commandService.sendCreate(productDto);
        Reply<?> reply = commandService.sendCreateAndAwaitReply(productDto, Duration.ofSeconds(50));
        return getResponseEntity(reply, "create");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, String>> getProductById(@PathVariable Long id) {
        Reply<?> reply = commandService.sendReadAndAwaitReply(id, Duration.ofSeconds(50));
        return getResponseEntity(reply, "read");
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> getAllProducts() {
        Reply<?> reply = commandService.sendReadAllAndAwaitReply(Duration.ofSeconds(50));
        return getResponseEntity(reply, "read all");
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDto productDto) {
        Reply<?> reply = commandService.sendUpdateAndAwaitReply(productDto, id, Duration.ofSeconds(50));
        return getResponseEntity(reply, "update");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id) {
        Reply<?> reply = commandService.sendDeleteAndAwaitReply(id, Duration.ofSeconds(50));
        return getResponseEntity(reply, "delete");
    }

    private static @NonNull ResponseEntity<Map<String, String>> getResponseEntity(Reply<?> reply, String type) {
        if ("SUCCESS".equals(reply.status())) {
            return ResponseEntity.ok()
                    .body(Map.of(MESSAGE, PRODUCT_COMMAND_SENT_SUCCESSFULLY.formatted(type) + reply.body()));
        }
        return ResponseEntity.badRequest()
                .body(Map.of(MESSAGE, PRODUCT_COMMAND_FAILED.formatted(type) + reply.message()));
    }
}

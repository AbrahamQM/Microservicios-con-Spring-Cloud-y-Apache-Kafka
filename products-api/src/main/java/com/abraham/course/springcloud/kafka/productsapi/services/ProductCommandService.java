package com.abraham.course.springcloud.kafka.productsapi.services;

import com.abraham.course.springcloud.kafka.productsapi.models.Reply;
import com.abraham.course.springcloud.kafka.productsapi.models.dto.ProductDto;

import java.time.Duration;

public interface ProductCommandService {
    //this method  was updated by sendCreateAndAwaitReply to return a Reply<?> object instead of void
    @Deprecated
    void sendCreate(ProductDto productDto);

    Reply<?> sendCreateAndAwaitReply(ProductDto productDto, Duration timeout);
    Reply<?> sendReadAndAwaitReply(Long productId, Duration timeout);
    Reply<?> sendReadAllAndAwaitReply(Duration timeout);
    Reply<?> sendUpdateAndAwaitReply(ProductDto productDto, Long id, Duration timeout);
    Reply<?> sendDeleteAndAwaitReply(Long id, Duration timeout);
}

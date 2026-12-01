package com.abraham.course.springcloud.kafka.productscommand.models;

//Consumer class that will receive the messages from the topic defined in application.properties
public record Command<T>(String type, Long id, T body) {
}

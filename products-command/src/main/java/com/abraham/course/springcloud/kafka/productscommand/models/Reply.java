package com.abraham.course.springcloud.kafka.productscommand.models;

//Producer class that will send the messages to the topic defined in application.properties
public record Reply<T>(String status, String message, T body) {
}

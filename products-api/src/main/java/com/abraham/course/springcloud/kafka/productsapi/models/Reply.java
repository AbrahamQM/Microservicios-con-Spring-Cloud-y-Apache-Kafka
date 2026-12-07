package com.abraham.course.springcloud.kafka.productsapi.models;

public record Reply<T>(String status, String message, T body) {
}

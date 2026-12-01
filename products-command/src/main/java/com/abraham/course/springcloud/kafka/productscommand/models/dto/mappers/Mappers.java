package com.abraham.course.springcloud.kafka.productscommand.models.dto.mappers;

import com.abraham.course.springcloud.kafka.productscommand.entities.Product;
import com.abraham.course.springcloud.kafka.productscommand.models.dto.ProductDto;

public final class Mappers {
    private Mappers() {
        throw new IllegalStateException("Utility class");
    }

    public static ProductDto toProductDto(Product product) {
        return new ProductDto(product.getId(), product.getName(), product.getPrice());
    }

    public static Product toProductEntity(ProductDto productDto) {
        return new Product(productDto.name(), productDto.price());
    }
}

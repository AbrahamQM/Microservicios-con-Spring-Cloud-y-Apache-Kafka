package com.abraham.course.springcloud.kafka.productscommand.services;

import com.abraham.course.springcloud.kafka.productscommand.models.dto.ProductDto;
import com.abraham.course.springcloud.kafka.productscommand.models.dto.mappers.Mappers;
import com.abraham.course.springcloud.kafka.productscommand.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public ProductDto create(ProductDto dto) {
        System.out.println("\n\n***************\n-Product created in DB: " + dto);
        System.out.println("***************\n\n");
        return Mappers.toProductDto(productRepository.save(Mappers.toProductEntity(dto)));
    }
}

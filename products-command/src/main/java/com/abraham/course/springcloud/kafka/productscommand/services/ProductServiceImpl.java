package com.abraham.course.springcloud.kafka.productscommand.services;

import com.abraham.course.springcloud.kafka.productscommand.models.dto.ProductDto;
import com.abraham.course.springcloud.kafka.productscommand.models.dto.mappers.Mappers;
import com.abraham.course.springcloud.kafka.productscommand.repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public ProductDto create(ProductDto dto) {
        logger.info("\n\n***************\n-Product created in DB: {}", dto);
        return Mappers.toProductDto(productRepository.save(Mappers.toProductEntity(dto)));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto findById(Long id) {
        logger.info("\n\n***************\n-Product find by id in DB: {}", id);
        return productRepository.findById(id)
                .map(Mappers::toProductDto)
                .orElse(null);
    }
}

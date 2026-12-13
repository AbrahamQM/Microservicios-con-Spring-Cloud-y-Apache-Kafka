package com.abraham.course.springcloud.kafka.productscommand.services;

import com.abraham.course.springcloud.kafka.productscommand.entities.Product;
import com.abraham.course.springcloud.kafka.productscommand.models.dto.ProductDto;
import com.abraham.course.springcloud.kafka.productscommand.models.dto.mappers.Mappers;
import com.abraham.course.springcloud.kafka.productscommand.repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> findAll() {
        logger.info("\n\n***************\n-Products find all in DB");
        return productRepository.findAll().stream()
                .map(Mappers::toProductDto)
                .toList();
    }

    @Override
    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product product = productRepository.findById(id).orElse(null);
        if(product == null){
            logger.error("Product to update not found with id: {}", id);
            return null;
        }

        logger.info("\n\n***************\n-Product:\n--{} updated in DB with:\n--{}", product, dto);
        product.setName(dto.name());
        product.setPrice(dto.price());
        return Mappers.toProductDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public boolean delete(Long id) {
        if (!productRepository.existsById(id)) {
            logger.error("Product to delete not found with id: {}", id);
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }
}

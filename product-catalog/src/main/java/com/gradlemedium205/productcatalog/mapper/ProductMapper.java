package com.gradlemedium205.productcatalog.mapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.gradlemedium205.productcatalog.dto.ProductDto;
import com.gradlemedium205.productcatalog.entity.Product;

/**
 * Mapper utility for converting between Product entity and ProductDto.
 * Provides methods to transform entities to DTOs and vice versa, as well as
 * handling lists and update operations.
 */
public class ProductMapper {

    /**
     * Converts a Product entity to a ProductDto.
     * Maps all relevant fields from the entity to the DTO including
     * category information when available.
     *
     * @param product the Product entity to convert (may be null)
     * @return a new ProductDto instance or null if input is null
     */
    public static ProductDto toDto(Product product) {
        if (product == null) {
            return null;
        }

        ProductDto productDto = new ProductDto();
        
        // Map basic fields
        productDto.setId(product.getId());
        productDto.setName(product.getName());
        productDto.setDescription(product.getDescription());
        productDto.setProductCode(product.getProductCode());
        productDto.setBrand(product.getBrand());
        productDto.setWeight(product.getWeight());
        productDto.setDimensions(product.getDimensions());
        productDto.setStatus(product.getStatus());
        
        // Map category information if available
        if (product.getCategory() != null) {
            productDto.setCategoryId(product.getCategory().getId());
            productDto.setCategoryName(product.getCategory().getName());
        }
        
        // TODO: Map additional fields like currentPrice and imageUrl when price and image services are available
        
        return productDto;
    }

    /**
     * Converts a ProductDto to a Product entity.
     * Creates a new entity instance with data from the DTO.
     * Note: This does not set relationships that require service layer resolution
     * such as setting the complete Category object (only the ID is set).
     *
     * @param productDto the ProductDto to convert (may be null)
     * @return a new Product entity or null if input is null
     */
    public static Product toEntity(ProductDto productDto) {
        if (productDto == null) {
            return null;
        }

        Product product = new Product();
        
        // Map basic properties
        product.setId(productDto.getId());
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setProductCode(productDto.getProductCode());
        product.setBrand(productDto.getBrand());
        product.setWeight(productDto.getWeight());
        product.setDimensions(productDto.getDimensions());
        product.setStatus(productDto.getStatus());
        
        // NOTE: Category must be set separately as it requires service layer resolution
        // FIXME: Consider adding a categoryService parameter to handle category resolution
        
        return product;
    }

    /**
     * Converts a list of Product entities to a list of ProductDtos.
     * Returns an empty list if the input is null or empty.
     *
     * @param products the list of Product entities to convert
     * @return a list of ProductDto objects
     */
    public static List<ProductDto> toDtoList(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return Collections.emptyList();
        }
        
        return products.stream()
                .filter(Objects::nonNull)
                .map(ProductMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of ProductDto objects to a list of Product entities.
     * Returns an empty list if the input is null or empty.
     *
     * @param productDtos the list of ProductDto objects to convert
     * @return a list of Product entities
     */
    public static List<Product> toEntityList(List<ProductDto> productDtos) {
        if (productDtos == null || productDtos.isEmpty()) {
            return Collections.emptyList();
        }
        
        return productDtos.stream()
                .filter(Objects::nonNull)
                .map(ProductMapper::toEntity)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing Product entity with data from a ProductDto.
     * Only modifies the entity properties without saving to the database.
     * This method does not modify the id, createdAt, or version fields.
     *
     * @param productDto the source of updated data
     * @param product the entity to update
     * @throws IllegalArgumentException if either parameter is null
     */
    public static void updateEntity(ProductDto productDto, Product product) {
        if (productDto == null) {
            throw new IllegalArgumentException("Source ProductDto cannot be null");
        }
        if (product == null) {
            throw new IllegalArgumentException("Target Product entity cannot be null");
        }

        // Update mutable fields from DTO to entity
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setProductCode(productDto.getProductCode());
        product.setBrand(productDto.getBrand());
        product.setWeight(productDto.getWeight());
        product.setDimensions(productDto.getDimensions());
        product.setStatus(productDto.getStatus());
        
        // NOTE: Category updates must be handled at the service layer
        // TODO: Add validation for required fields before updating
    }
    
    // Public constructor for use in Spring configuration
    public ProductMapper() {
    }
}
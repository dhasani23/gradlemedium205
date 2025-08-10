package com.gradlemedium205.productcatalog.service;

import com.gradlemedium205.productcatalog.dto.ProductDto;
import com.gradlemedium205.productcatalog.entity.Product;
import com.gradlemedium205.productcatalog.exception.ProductNotFoundException;
import com.gradlemedium205.productcatalog.mapper.ProductMapper;
import com.gradlemedium205.productcatalog.repository.ProductDynamoRepository;
import com.gradlemedium205.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Core product service handling product CRUD operations, validation, and business logic.
 * This service provides methods for managing products in the product catalog,
 * including creation, updates, retrieval, and deletion.
 */
@Service
public class ProductService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    
    private static final String ACTIVE_STATUS = "ACTIVE";
    private static final String INACTIVE_STATUS = "INACTIVE";
    private static final String DEFAULT_STATUS = ACTIVE_STATUS;
    
    // Regex pattern for valid product codes
    private static final Pattern PRODUCT_CODE_PATTERN = Pattern.compile("^[A-Z0-9]{3,20}$");
    
    private final ProductRepository productRepository;
    private final ProductDynamoRepository productDynamoRepository;
    private final ProductMapper productMapper;
    
    /**
     * Constructor for ProductService.
     * 
     * @param productRepository Repository for product entity
     * @param productDynamoRepository DynamoDB repository for product entity
     * @param productMapper Mapper for converting between entity and DTO
     */
    @Autowired
    public ProductService(ProductRepository productRepository, 
                          ProductDynamoRepository productDynamoRepository,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productDynamoRepository = productDynamoRepository;
        this.productMapper = productMapper;
    }
    
    /**
     * Creates a new product.
     * 
     * @param productDto The product data to create
     * @return The created product DTO with assigned ID
     * @throws IllegalArgumentException if the product data is invalid
     */
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        logger.debug("Creating new product: {}", productDto.getName());
        
        // Validate product data
        if (!validateProduct(productDto)) {
            throw new IllegalArgumentException("Invalid product data");
        }
        
        // Convert DTO to entity
        Product product = ProductMapper.toEntity(productDto);
        
        // Set default values if needed
        if (product.getStatus() == null) {
            product.setStatus(DEFAULT_STATUS);
        }
        
        // Set audit timestamps
        LocalDateTime now = LocalDateTime.now();
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        
        // Save to database
        Product savedProduct = productRepository.save(product);
        logger.info("Created new product with ID: {}", savedProduct.getId());
        
        // Save to DynamoDB (asynchronously in production)
        try {
            productDynamoRepository.save(savedProduct);
        } catch (Exception e) {
            // Log error but don't fail the transaction
            logger.error("Failed to save product to DynamoDB: {}", e.getMessage(), e);
            // TODO: Implement retry mechanism or queue for eventual consistency
        }
        
        // Return the DTO with the assigned ID
        return ProductMapper.toDto(savedProduct);
    }
    
    /**
     * Updates an existing product.
     * 
     * @param id The ID of the product to update
     * @param productDto The updated product data
     * @return The updated product DTO
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the product data is invalid
     */
    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        logger.debug("Updating product with ID: {}", id);
        
        // Validate product data
        if (!validateProduct(productDto)) {
            throw new IllegalArgumentException("Invalid product data");
        }
        
        // Find the existing product
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));
        
        // Update the entity from the DTO
        ProductMapper.updateEntity(productDto, existingProduct);
        
        // Update audit timestamp
        existingProduct.setUpdatedAt(LocalDateTime.now());
        
        // Save the updated product
        Product updatedProduct = productRepository.save(existingProduct);
        logger.info("Updated product with ID: {}", updatedProduct.getId());
        
        // Update in DynamoDB (asynchronously in production)
        try {
            productDynamoRepository.save(updatedProduct);
        } catch (Exception e) {
            // Log error but don't fail the transaction
            logger.error("Failed to update product in DynamoDB: {}", e.getMessage(), e);
        }
        
        return ProductMapper.toDto(updatedProduct);
    }
    
    /**
     * Gets a product by its ID.
     * 
     * @param id The ID of the product
     * @return The product DTO
     * @throws ProductNotFoundException if the product doesn't exist
     */
    public ProductDto getProductById(Long id) {
        logger.debug("Fetching product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));
        
        return ProductMapper.toDto(product);
    }
    
    /**
     * Gets a product by its product code.
     * 
     * @param productCode The product code
     * @return The product DTO
     * @throws ProductNotFoundException if the product doesn't exist
     */
    public ProductDto getProductByCode(String productCode) {
        logger.debug("Fetching product with code: {}", productCode);
        
        if (productCode == null || productCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Product code cannot be null or empty");
        }
        
        // Try to find in relational database first
        Optional<Product> productOptional = productRepository.findByProductCode(productCode);
        
        // If not found in relational DB, try DynamoDB
        if (!productOptional.isPresent()) {
            try {
                productOptional = productDynamoRepository.findByProductCode(productCode);
            } catch (Exception e) {
                logger.error("Error retrieving product from DynamoDB by code {}: {}", 
                        productCode, e.getMessage(), e);
            }
        }
        
        // If still not found, throw exception
        Product product = productOptional.orElseThrow(() -> 
                new ProductNotFoundException("code-" + productCode, 
                        "Product not found with code: " + productCode));
        
        return ProductMapper.toDto(product);
    }
    
    /**
     * Deletes a product by its ID.
     * 
     * @param id The ID of the product to delete
     * @throws ProductNotFoundException if the product doesn't exist
     */
    @Transactional
    public void deleteProduct(Long id) {
        logger.debug("Deleting product with ID: {}", id);
        
        // Verify product exists
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id.toString());
        }
        
        // Delete from relational database
        productRepository.deleteById(id);
        
        // Delete from DynamoDB (asynchronously in production)
        try {
            // FIXME: Need to implement delete method in DynamoRepository or convert ID to string
            // productDynamoRepository.delete(id.toString());
            logger.warn("DynamoDB deletion not implemented for product ID: {}", id);
        } catch (Exception e) {
            // Log error but don't fail the transaction
            logger.error("Failed to delete product from DynamoDB: {}", e.getMessage(), e);
        }
        
        logger.info("Deleted product with ID: {}", id);
    }
    
    /**
     * Gets all products.
     * 
     * @return List of all product DTOs
     */
    public List<ProductDto> getAllProducts() {
        logger.debug("Fetching all products");
        
        List<Product> products = productRepository.findAll();
        return ProductMapper.toDtoList(products);
    }
    
    /**
     * Gets products by category.
     * 
     * @param categoryId The category ID
     * @return List of product DTOs in the category
     */
    public List<ProductDto> getProductsByCategory(Long categoryId) {
        logger.debug("Fetching products for category ID: {}", categoryId);
        
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        
        List<Product> products = productRepository.findByCategoryId(categoryId);
        return ProductMapper.toDtoList(products);
    }
    
    /**
     * Gets products by brand.
     * 
     * @param brand The brand name
     * @return List of product DTOs with the brand
     */
    public List<ProductDto> getProductsByBrand(String brand) {
        logger.debug("Fetching products for brand: {}", brand);
        
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be null or empty");
        }
        
        List<Product> products = productRepository.findByBrand(brand);
        
        // If no products found in relational DB, try DynamoDB
        if (products.isEmpty()) {
            try {
                List<Product> dynamoProducts = productDynamoRepository.findByBrand(brand);
                products.addAll(dynamoProducts);
            } catch (Exception e) {
                logger.error("Error retrieving products from DynamoDB by brand {}: {}", 
                        brand, e.getMessage(), e);
            }
        }
        
        return ProductMapper.toDtoList(products);
    }
    
    /**
     * Validates product data.
     * 
     * @param productDto The product data to validate
     * @return true if the product data is valid, false otherwise
     */
    public boolean validateProduct(ProductDto productDto) {
        if (productDto == null) {
            logger.warn("Product validation failed: product is null");
            return false;
        }
        
        // Check required fields
        if (productDto.getName() == null || productDto.getName().trim().isEmpty()) {
            logger.warn("Product validation failed: name is required");
            return false;
        }
        
        if (productDto.getProductCode() == null || productDto.getProductCode().trim().isEmpty()) {
            logger.warn("Product validation failed: product code is required");
            return false;
        }
        
        // Validate product code format
        if (!PRODUCT_CODE_PATTERN.matcher(productDto.getProductCode()).matches()) {
            logger.warn("Product validation failed: invalid product code format: {}", 
                    productDto.getProductCode());
            return false;
        }
        
        // Check for duplicate product code (only for new products or product code changes)
        if (productDto.getId() == null || isProductCodeChanged(productDto)) {
            if (isProductCodeExists(productDto.getProductCode())) {
                logger.warn("Product validation failed: product code already exists: {}", 
                        productDto.getProductCode());
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Checks if a product with the given product code already exists.
     * 
     * @param productCode The product code to check
     * @return true if a product with the code exists, false otherwise
     */
    private boolean isProductCodeExists(String productCode) {
        // Check in relational database
        Optional<Product> existingProduct = productRepository.findByProductCode(productCode);
        
        // If not found in relational DB, check DynamoDB
        if (!existingProduct.isPresent()) {
            try {
                existingProduct = productDynamoRepository.findByProductCode(productCode);
            } catch (Exception e) {
                logger.error("Error checking product code in DynamoDB: {}", e.getMessage(), e);
            }
        }
        
        return existingProduct.isPresent();
    }
    
    /**
     * Checks if the product code has changed for an existing product.
     * 
     * @param productDto The product DTO
     * @return true if the product code has changed, false otherwise
     */
    private boolean isProductCodeChanged(ProductDto productDto) {
        if (productDto.getId() == null) {
            return false; // New product, not a change
        }
        
        try {
            Optional<Product> existingProductOpt = productRepository.findById(productDto.getId());
            if (existingProductOpt.isPresent()) {
                Product existingProduct = existingProductOpt.get();
                return !Objects.equals(existingProduct.getProductCode(), productDto.getProductCode());
            }
        } catch (Exception e) {
            logger.error("Error checking if product code changed: {}", e.getMessage(), e);
        }
        
        return false;
    }
    
    /**
     * Activates a product.
     * 
     * @param id The ID of the product to activate
     * @throws ProductNotFoundException if the product doesn't exist
     */
    @Transactional
    public void activateProduct(Long id) {
        logger.debug("Activating product with ID: {}", id);
        
        // Find the existing product
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));
        
        // Update status
        product.setStatus(ACTIVE_STATUS);
        product.setUpdatedAt(LocalDateTime.now());
        
        // Save changes
        productRepository.save(product);
        
        // Update in DynamoDB
        try {
            productDynamoRepository.updateProductStatus(id.toString(), ACTIVE_STATUS);
        } catch (Exception e) {
            logger.error("Failed to update product status in DynamoDB: {}", e.getMessage(), e);
        }
        
        logger.info("Activated product with ID: {}", id);
    }
    
    /**
     * Deactivates a product.
     * 
     * @param id The ID of the product to deactivate
     * @throws ProductNotFoundException if the product doesn't exist
     */
    @Transactional
    public void deactivateProduct(Long id) {
        logger.debug("Deactivating product with ID: {}", id);
        
        // Find the existing product
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));
        
        // Update status
        product.setStatus(INACTIVE_STATUS);
        product.setUpdatedAt(LocalDateTime.now());
        
        // Save changes
        productRepository.save(product);
        
        // Update in DynamoDB
        try {
            productDynamoRepository.updateProductStatus(id.toString(), INACTIVE_STATUS);
        } catch (Exception e) {
            logger.error("Failed to update product status in DynamoDB: {}", e.getMessage(), e);
        }
        
        logger.info("Deactivated product with ID: {}", id);
    }
    
    // TODO: Add methods for batch operations to improve performance
    
    // TODO: Implement caching mechanism for frequently accessed products
    
    /**
     * Gets a product entity by its ID.
     * This is for internal use by other services that need the actual entity.
     * 
     * @param id The ID of the product
     * @return The product entity
     * @throws ProductNotFoundException if the product doesn't exist
     */
    public Product getProductEntityById(Long id) {
        logger.debug("Fetching product entity with ID: {}", id);
        
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id.toString()));
    }
    // FIXME: Improve error handling for DynamoDB operations and implement retry mechanism
}
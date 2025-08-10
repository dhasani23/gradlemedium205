package com.gradlemedium205.productcatalog.controller;

import com.gradlemedium205.productcatalog.dto.ProductDto;
import com.gradlemedium205.productcatalog.exception.ProductNotFoundException;
import com.gradlemedium205.productcatalog.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing product management endpoints for CRUD operations.
 * Provides APIs for managing products in the catalog system.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    /**
     * Constructor for ProductController.
     * 
     * @param productService Service for product operations
     */
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Creates a new product.
     * 
     * @param productDto The product data to create
     * @return ResponseEntity containing the created product and HTTP status
     */
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto) {
        logger.info("REST request to create product: {}", productDto.getName());
        
        try {
            ProductDto createdProduct = productService.createProduct(productDto);
            logger.debug("Product created successfully with ID: {}", createdProduct.getId());
            return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to create product due to validation error: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error creating product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates an existing product.
     * 
     * @param id The ID of the product to update
     * @param productDto The updated product data
     * @return ResponseEntity containing the updated product and HTTP status
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody ProductDto productDto) {
        logger.info("REST request to update product with ID: {}", id);
        
        try {
            // Ensure the ID in path matches the product DTO
            if (productDto.getId() != null && !productDto.getId().equals(id)) {
                logger.warn("Product ID mismatch: path ID = {}, body ID = {}", id, productDto.getId());
                return ResponseEntity.badRequest().build();
            }
            
            // Set the ID from path to ensure it's used for the update
            productDto.setId(id);
            
            ProductDto updatedProduct = productService.updateProduct(id, productDto);
            logger.debug("Product updated successfully: {}", updatedProduct.getId());
            return ResponseEntity.ok(updatedProduct);
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for update: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            logger.error("Failed to update product due to validation error: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error updating product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets product by ID.
     * 
     * @param id The ID of the product to retrieve
     * @return ResponseEntity containing the product and HTTP status
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id) {
        logger.info("REST request to get product with ID: {}", id);
        
        try {
            ProductDto product = productService.getProductById(id);
            logger.debug("Retrieved product: {}", product.getId());
            return ResponseEntity.ok(product);
        } catch (ProductNotFoundException e) {
            logger.error("Product not found: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error retrieving product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets product by product code.
     * 
     * @param productCode The product code to search for
     * @return ResponseEntity containing the product and HTTP status
     */
    @GetMapping("/code/{productCode}")
    public ResponseEntity<ProductDto> getProductByCode(@PathVariable String productCode) {
        logger.info("REST request to get product with code: {}", productCode);
        
        try {
            ProductDto product = productService.getProductByCode(productCode);
            logger.debug("Retrieved product by code: {}", productCode);
            return ResponseEntity.ok(product);
        } catch (ProductNotFoundException e) {
            logger.error("Product not found by code: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid product code: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving product by code: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Deletes a product.
     * 
     * @param id The ID of the product to delete
     * @return ResponseEntity with HTTP status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        logger.info("REST request to delete product with ID: {}", id);
        
        try {
            productService.deleteProduct(id);
            logger.debug("Product deleted successfully: {}", id);
            return ResponseEntity.noContent().build();
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for deletion: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error deleting product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets all products.
     * 
     * @return ResponseEntity containing list of products and HTTP status
     */
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        logger.info("REST request to get all products");
        
        try {
            List<ProductDto> products = productService.getAllProducts();
            logger.debug("Retrieved {} products", products.size());
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error retrieving all products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets products by category.
     * 
     * @param categoryId The category ID to filter by
     * @return ResponseEntity containing list of products and HTTP status
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDto>> getProductsByCategory(@PathVariable Long categoryId) {
        logger.info("REST request to get products by category ID: {}", categoryId);
        
        try {
            List<ProductDto> products = productService.getProductsByCategory(categoryId);
            logger.debug("Retrieved {} products in category {}", products.size(), categoryId);
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid category ID: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving products by category: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets products by brand.
     * 
     * @param brand The brand to filter by
     * @return ResponseEntity containing list of products and HTTP status
     */
    @GetMapping("/brand/{brand}")
    public ResponseEntity<List<ProductDto>> getProductsByBrand(@PathVariable String brand) {
        logger.info("REST request to get products by brand: {}", brand);
        
        try {
            List<ProductDto> products = productService.getProductsByBrand(brand);
            logger.debug("Retrieved {} products for brand {}", products.size(), brand);
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid brand parameter: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving products by brand: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Activates a product by setting its status to active.
     * 
     * @param id The ID of the product to activate
     * @return ResponseEntity with HTTP status
     */
    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activateProduct(@PathVariable Long id) {
        logger.info("REST request to activate product with ID: {}", id);
        
        try {
            productService.activateProduct(id);
            logger.debug("Product activated successfully: {}", id);
            return ResponseEntity.noContent().build();
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for activation: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error activating product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Deactivates a product by setting its status to inactive.
     * 
     * @param id The ID of the product to deactivate
     * @return ResponseEntity with HTTP status
     */
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long id) {
        logger.info("REST request to deactivate product with ID: {}", id);
        
        try {
            productService.deactivateProduct(id);
            logger.debug("Product deactivated successfully: {}", id);
            return ResponseEntity.noContent().build();
        } catch (ProductNotFoundException e) {
            logger.error("Product not found for deactivation: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error deactivating product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint for batch operations (bulk create, update, delete)
    
    // TODO: Implement pagination for product listing endpoints to improve performance
    
    // TODO: Add filtering and sorting capabilities to product listing endpoints
    
    // FIXME: Consider adding request validation using bean validation annotations
}
package com.gradlemedium205.awsintegration.repository;

import java.util.List;

/**
 * Repository interface for product-related operations in DynamoDB.
 *
 * @param <T> the entity type
 */
public interface ProductDynamoDbRepository<T> {

    /**
     * Find products by category.
     *
     * @param category the category name
     * @return list of products in the category
     */
    List<T> findByCategory(String category);
    
    /**
     * Find products within a price range.
     *
     * @param minPrice the minimum price (inclusive)
     * @param maxPrice the maximum price (inclusive)
     * @return list of products in the price range
     */
    List<T> findByPriceRange(Double minPrice, Double maxPrice);
    
    /**
     * Find products by status.
     *
     * @param status the status code
     * @return list of products with the status
     */
    List<T> findByStatus(String status);
    
    /**
     * Find all available products.
     *
     * @return list of available products
     */
    List<T> findAvailableProducts();
    
    /**
     * Find products by name.
     *
     * @param name the name or partial name to search for
     * @return list of products matching the name
     */
    List<T> findByName(String name);
    
    /**
     * Find a product by its SKU.
     *
     * @param sku the unique SKU
     * @return the product, or null if not found
     */
    T findBySku(String sku);
    
    /**
     * Save a product.
     *
     * @param entity the product to save
     * @return the saved product
     */
    T save(T entity);
    
    /**
     * Find a product by its ID.
     *
     * @param id the product ID
     * @return the product, or null if not found
     */
    T findById(String id);
    
    /**
     * Find all products.
     *
     * @return list of all products
     */
    List<T> findAll();
    
    /**
     * Delete a product by its ID.
     *
     * @param id the product ID
     */
    void deleteById(String id);
    
    /**
     * Delete a product.
     *
     * @param entity the product to delete
     */
    void delete(T entity);
    
    /**
     * Check if a product exists by ID.
     *
     * @param id the product ID
     * @return true if the product exists
     */
    boolean existsById(String id);
    
    /**
     * Count all products.
     *
     * @return the number of products
     */
    long count();
}
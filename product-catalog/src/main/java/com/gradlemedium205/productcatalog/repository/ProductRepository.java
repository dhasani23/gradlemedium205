package com.gradlemedium205.productcatalog.repository;

import com.gradlemedium205.productcatalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Product entity providing CRUD operations and custom query methods.
 * This interface extends JpaRepository to inherit basic CRUD operations and adds
 * custom methods for specific product search and filtering requirements.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Finds a product by its unique product code
     * 
     * @param productCode the product code to search for
     * @return an Optional containing the product if found, empty otherwise
     */
    Optional<Product> findByProductCode(String productCode);
    
    /**
     * Finds products whose names contain the specified search term (case insensitive)
     * 
     * @param name the search term to look for in product names
     * @return a list of products matching the search criteria
     */
    List<Product> findByNameContainingIgnoreCase(String name);
    
    /**
     * Finds all products belonging to a specific category
     * 
     * @param categoryId the ID of the category to filter by
     * @return a list of products in the specified category
     */
    List<Product> findByCategoryId(Long categoryId);
    
    /**
     * Finds all products of a specific brand
     * 
     * @param brand the brand name to filter by
     * @return a list of products from the specified brand
     */
    List<Product> findByBrand(String brand);
    
    /**
     * Finds all products with a specific status
     * 
     * @param status the status to filter by (e.g., "ACTIVE", "INACTIVE", "DISCONTINUED")
     * @return a list of products with the specified status
     */
    List<Product> findByStatus(String status);
    
    /**
     * Finds products by name or description containing the search terms (case insensitive) with pagination
     * 
     * @param name the search term to look for in product names
     * @param description the search term to look for in product descriptions
     * @param pageable pagination information including page number, size, and sorting
     * @return a Page object containing products matching the search criteria
     */
    Page<Product> findByNameOrDescriptionContainingIgnoreCase(String name, String description, Pageable pageable);
    
    /**
     * Counts the number of products with a specific status
     * 
     * @param status the status to count (e.g., "ACTIVE", "INACTIVE", "DISCONTINUED")
     * @return the count of products with the specified status
     */
    long countByStatus(String status);
    
    // TODO: Add method for finding products with low inventory levels
    
    // FIXME: Query optimization needed for large category searches
}
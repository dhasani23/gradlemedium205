package com.gradlemedium205.productcatalog.controller;

import com.gradlemedium205.productcatalog.dto.ProductDto;
import com.gradlemedium205.productcatalog.dto.ProductSearchRequest;
import com.gradlemedium205.productcatalog.dto.ProductSearchResponse;
import com.gradlemedium205.productcatalog.service.ProductSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller providing product search and filtering endpoints.
 * This controller exposes APIs for searching products with various criteria
 * including by name, category, price range, and retrieving popular or featured products.
 */
@RestController
@RequestMapping("/api/products/search")
public class ProductSearchController {

    private static final Logger logger = LoggerFactory.getLogger(ProductSearchController.class);
    
    private final ProductSearchService productSearchService;

    /**
     * Constructor for dependency injection
     * 
     * @param productSearchService service for handling product search operations
     */
    @Autowired
    public ProductSearchController(ProductSearchService productSearchService) {
        this.productSearchService = productSearchService;
    }

    /**
     * Main search endpoint that supports complex search criteria and filters
     * 
     * @param searchRequest the search criteria and filtering options
     * @return search results with pagination information
     */
    @PostMapping
    public ResponseEntity<ProductSearchResponse> searchProducts(@RequestBody ProductSearchRequest searchRequest) {
        logger.info("Received search request: {}", searchRequest);
        
        try {
            if (searchRequest == null) {
                logger.warn("Search request is null");
                return ResponseEntity.badRequest().build();
            }
            
            if (!searchRequest.isValid()) {
                logger.warn("Invalid search parameters in request: {}", searchRequest);
                return ResponseEntity.badRequest().build();
            }
            
            ProductSearchResponse response = productSearchService.searchProducts(searchRequest);
            logger.info("Search completed with {} results", response.getProducts().size());
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid search parameters: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error during product search: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Search products by name
     * 
     * @param name product name (partial matches supported)
     * @return list of products matching the name
     */
    @GetMapping("/by-name")
    public ResponseEntity<List<ProductDto>> searchByName(@RequestParam String name) {
        logger.info("Searching products by name: {}", name);
        
        try {
            if (name == null || name.trim().isEmpty()) {
                logger.warn("Name parameter is null or empty");
                return ResponseEntity.badRequest().build();
            }
            
            List<ProductDto> products = productSearchService.searchByName(name);
            logger.info("Found {} products matching name '{}'", products.size(), name);
            
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error searching products by name: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Search products by category
     * 
     * @param categoryId ID of the category to search within
     * @return list of products in the specified category
     */
    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<ProductDto>> searchByCategory(@PathVariable Long categoryId) {
        logger.info("Searching products by category ID: {}", categoryId);
        
        try {
            if (categoryId == null) {
                logger.warn("Category ID is null");
                return ResponseEntity.badRequest().build();
            }
            
            List<ProductDto> products = productSearchService.searchByCategory(categoryId);
            logger.info("Found {} products in category ID {}", products.size(), categoryId);
            
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error searching products by category: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Search products by price range
     * 
     * @param minPrice minimum price (inclusive)
     * @param maxPrice maximum price (inclusive)
     * @return list of products within the price range
     */
    @GetMapping("/by-price")
    public ResponseEntity<List<ProductDto>> searchByPriceRange(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        logger.info("Searching products by price range: {} to {}", minPrice, maxPrice);
        
        try {
            // Validate that at least one price parameter is provided
            if (minPrice == null && maxPrice == null) {
                logger.warn("Both price parameters are null");
                return ResponseEntity.badRequest().build();
            }
            
            // Validate price range
            if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
                logger.warn("Invalid price range: min price ({}) is greater than max price ({})", 
                        minPrice, maxPrice);
                return ResponseEntity.badRequest().build();
            }
            
            List<ProductDto> products = productSearchService.searchByPriceRange(minPrice, maxPrice);
            logger.info("Found {} products in price range {} to {}", 
                    products.size(), minPrice, maxPrice);
            
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid price parameters: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error searching products by price range: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get popular products
     * 
     * @param limit maximum number of products to return
     * @return list of popular products
     */
    @GetMapping("/popular")
    public ResponseEntity<List<ProductDto>> getPopularProducts(
            @RequestParam(defaultValue = "10") int limit) {
        logger.info("Getting {} popular products", limit);
        
        try {
            // Validate limit parameter
            if (limit <= 0) {
                logger.warn("Invalid limit parameter: {}", limit);
                limit = 10; // Use default limit
            }
            
            List<ProductDto> products = productSearchService.getPopularProducts(limit);
            logger.info("Returning {} popular products", products.size());
            
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error getting popular products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get recent products
     * 
     * @param limit maximum number of products to return
     * @return list of recently added products
     */
    @GetMapping("/recent")
    public ResponseEntity<List<ProductDto>> getRecentProducts(
            @RequestParam(defaultValue = "10") int limit) {
        logger.info("Getting {} recent products", limit);
        
        try {
            // Validate limit parameter
            if (limit <= 0) {
                logger.warn("Invalid limit parameter: {}", limit);
                limit = 10; // Use default limit
            }
            
            List<ProductDto> products = productSearchService.getRecentProducts(limit);
            logger.info("Returning {} recent products", products.size());
            
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error getting recent products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get featured products
     * 
     * @param limit maximum number of products to return
     * @return list of featured products
     */
    @GetMapping("/featured")
    public ResponseEntity<List<ProductDto>> getFeaturedProducts(
            @RequestParam(defaultValue = "10") int limit) {
        logger.info("Getting {} featured products", limit);
        
        try {
            // Validate limit parameter
            if (limit <= 0) {
                logger.warn("Invalid limit parameter: {}", limit);
                limit = 10; // Use default limit
            }
            
            List<ProductDto> products = productSearchService.getFeaturedProducts(limit);
            logger.info("Returning {} featured products", products.size());
            
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error getting featured products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get products similar to a specific product
     * 
     * @param productId ID of the reference product
     * @param limit maximum number of similar products to return
     * @return list of similar products
     */
    @GetMapping("/similar/{productId}")
    public ResponseEntity<List<ProductDto>> getSimilarProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "5") int limit) {
        logger.info("Getting {} products similar to product ID {}", limit, productId);
        
        try {
            if (productId == null) {
                logger.warn("Product ID is null");
                return ResponseEntity.badRequest().build();
            }
            
            // TODO: Implement this endpoint once the getSimilarProducts method is ready
            // For now, we'll return an appropriate response code
            
            // FIXME: Currently using a method from ProductSearchService that might not be
            // properly implemented or tested
            List<ProductDto> products = productSearchService.getSimilarProducts(productId);
            
            if (products == null || products.isEmpty()) {
                logger.info("No similar products found for product ID {}", productId);
                return ResponseEntity.noContent().build();
            }
            
            logger.info("Found {} similar products for product ID {}", products.size(), productId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            logger.error("Error getting similar products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
package com.gradlemedium205.productcatalog.service;

import com.gradlemedium205.productcatalog.dto.ProductDto;
import com.gradlemedium205.productcatalog.dto.ProductSearchRequest;
import com.gradlemedium205.productcatalog.dto.ProductSearchResponse;
import com.gradlemedium205.productcatalog.entity.Product;
import com.gradlemedium205.productcatalog.mapper.ProductMapper;
import com.gradlemedium205.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Product search service providing advanced search, filtering, and sorting capabilities.
 * This service handles various product search operations including search by name,
 * category, brand, price range, and popularity.
 */
@Service
public class ProductSearchService {

    private static final Logger logger = LoggerFactory.getLogger(ProductSearchService.class);
    private static final int DEFAULT_SEARCH_LIMIT = 20;
    private static final int MAX_SEARCH_LIMIT = 100;

    private final ProductRepository productRepository;
    private final ProductService productService;
    private final ProductMapper productMapper;

    /**
     * Constructor for ProductSearchService.
     *
     * @param productRepository repository for product entity operations
     * @param productService service for product business logic
     * @param productMapper mapper for entity-DTO conversion
     */
    @Autowired
    public ProductSearchService(
            ProductRepository productRepository,
            ProductService productService,
            ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productService = productService;
        this.productMapper = productMapper;
    }

    /**
     * Searches products based on criteria in the search request.
     * Supports filtering by name, category, brand, price range, etc.
     *
     * @param searchRequest the search criteria and pagination options
     * @return a ProductSearchResponse with matching products and pagination details
     */
    public ProductSearchResponse searchProducts(ProductSearchRequest searchRequest) {
        logger.debug("Searching products with criteria: {}", searchRequest);
        
        if (searchRequest == null) {
            logger.warn("Search request is null, returning empty results");
            return ProductSearchResponse.createWithPagination(0, 10, 0);
        }
        
        // Validate request
        if (!searchRequest.isValid()) {
            logger.warn("Invalid search request parameters: {}", searchRequest);
            throw new IllegalArgumentException("Invalid search parameters");
        }

        // Create pageable object for pagination and sorting
        Pageable pageable = createPageable(searchRequest);
        
        // Execute search based on criteria
        Page<Product> productPage;
        
        if (searchRequest.getSearchTerm() != null && !searchRequest.getSearchTerm().isEmpty()) {
            // Search by term in name or description
            String searchTerm = searchRequest.getSearchTerm();
            productPage = productRepository.findByNameOrDescriptionContainingIgnoreCase(
                    searchTerm, searchTerm, pageable);
            
        } else if (searchRequest.hasFilters()) {
            // TODO: Implement more complex filtering with specification pattern
            // For now, handle simple cases
            
            if (searchRequest.getCategoryId() != null) {
                // Get products by category and manually apply other filters
                List<Product> products = productRepository.findByCategoryId(searchRequest.getCategoryId());
                products = applyFilters(products, searchRequest);
                
                // Manual pagination
                productPage = manualPagination(products, pageable);
            } else if (searchRequest.getBrand() != null && !searchRequest.getBrand().isEmpty()) {
                // Get products by brand and manually apply other filters
                List<Product> products = productRepository.findByBrand(searchRequest.getBrand());
                products = applyFilters(products, searchRequest);
                
                // Manual pagination
                productPage = manualPagination(products, pageable);
            } else if (searchRequest.hasPriceFilter()) {
                // For price filtering, we need to fetch all and filter manually
                // FIXME: This approach won't scale well for large catalogs
                List<Product> allProducts = productRepository.findAll();
                List<Product> filteredProducts = applyFilters(allProducts, searchRequest);
                
                // Manual pagination
                productPage = manualPagination(filteredProducts, pageable);
            } else {
                // Fallback to get all with pagination
                productPage = productRepository.findAll(pageable);
            }
        } else {
            // No search term or filters - return all products with pagination
            productPage = productRepository.findAll(pageable);
        }
        
        // Create response with pagination details
        ProductSearchResponse response = ProductSearchResponse.createWithPagination(
                searchRequest.getPage(),
                searchRequest.getSize(),
                productPage.getTotalElements());
        
        // Convert entities to DTOs
        List<ProductDto> productDtos = ProductMapper.toDtoList(productPage.getContent());
        response.setProducts(productDtos);
        
        logger.info("Search found {} products (total: {})", 
                productDtos.size(), productPage.getTotalElements());
        
        return response;
    }

    /**
     * Searches products by name.
     *
     * @param name the product name to search for (partial match)
     * @return a list of matching product DTOs
     */
    public List<ProductDto> searchByName(String name) {
        logger.debug("Searching products by name: {}", name);
        
        if (name == null || name.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Product> products = productRepository.findByNameContainingIgnoreCase(name.trim());
        return ProductMapper.toDtoList(products);
    }

    /**
     * Searches products by category.
     *
     * @param categoryId the category ID to filter by
     * @return a list of products in the specified category
     */
    public List<ProductDto> searchByCategory(Long categoryId) {
        logger.debug("Searching products by category ID: {}", categoryId);
        
        if (categoryId == null) {
            return Collections.emptyList();
        }
        
        List<Product> products = productRepository.findByCategoryId(categoryId);
        return ProductMapper.toDtoList(products);
    }

    /**
     * Searches products by brand.
     *
     * @param brand the brand name to filter by
     * @return a list of products from the specified brand
     */
    public List<ProductDto> searchByBrand(String brand) {
        logger.debug("Searching products by brand: {}", brand);
        
        if (brand == null || brand.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Product> products = productRepository.findByBrand(brand.trim());
        return ProductMapper.toDtoList(products);
    }

    /**
     * Searches products by price range.
     *
     * @param minPrice the minimum price (inclusive)
     * @param maxPrice the maximum price (inclusive)
     * @return a list of products within the specified price range
     */
    public List<ProductDto> searchByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        logger.debug("Searching products by price range: {} to {}", minPrice, maxPrice);
        
        // Validate price range
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            logger.warn("Invalid price range: min price is greater than max price");
            throw new IllegalArgumentException("Min price cannot be greater than max price");
        }
        
        // FIXME: Current implementation requires fetching all products and filtering in memory
        // This should be replaced with a proper database query when price entity is fully integrated
        List<Product> allProducts = productRepository.findAll();
        
        List<Product> filteredProducts = allProducts.stream()
                .filter(product -> {
                    // Normally we'd filter based on product.getPrice(), but we need to work with
                    // related price entity or productDto.getCurrentPrice()
                    // This is a simplified implementation
                    // TODO: Implement proper price filtering when price entity is available
                    return true;
                })
                .collect(Collectors.toList());
        
        return ProductMapper.toDtoList(filteredProducts);
    }

    /**
     * Gets popular products based on some popularity metric.
     *
     * @param limit the maximum number of products to return
     * @return a list of popular product DTOs
     */
    public List<ProductDto> getPopularProducts(int limit) {
        logger.debug("Getting {} popular products", limit);
        
        // Validate limit
        int validLimit = validateLimit(limit);
        
        // TODO: Implement actual popularity metrics (views, sales, ratings)
        // For now, we'll just return active products
        
        List<Product> activeProducts = productRepository.findByStatus("ACTIVE");
        
        // Sort by some criteria (this would be replaced by actual popularity metrics)
        // For now, we'll just use ID as a stand-in for popularity
        List<Product> sortedProducts = activeProducts.stream()
                .sorted(Comparator.comparing(Product::getId).reversed())
                .limit(validLimit)
                .collect(Collectors.toList());
        
        return ProductMapper.toDtoList(sortedProducts);
    }

    /**
     * Gets the most recently added products.
     *
     * @param limit the maximum number of products to return
     * @return a list of recent product DTOs
     */
    public List<ProductDto> getRecentProducts(int limit) {
        logger.debug("Getting {} recent products", limit);
        
        // Validate limit
        int validLimit = validateLimit(limit);
        
        // Get products sorted by creation date
        Pageable pageable = PageRequest.of(0, validLimit, Sort.by(Direction.DESC, "createdAt"));
        Page<Product> productPage = productRepository.findAll(pageable);
        
        return ProductMapper.toDtoList(productPage.getContent());
    }

    /**
     * Gets featured products (products specifically marked as featured).
     *
     * @param limit the maximum number of products to return
     * @return a list of featured product DTOs
     */
    public List<ProductDto> getFeaturedProducts(int limit) {
        logger.debug("Getting {} featured products", limit);
        
        // Validate limit
        int validLimit = validateLimit(limit);
        
        // FIXME: This is a placeholder implementation
        // In a real application, we would have a featured flag on products
        // or a separate table tracking featured products
        
        // For now, just return some active products
        List<Product> activeProducts = productRepository.findByStatus("ACTIVE");
        
        // Take a subset to simulate featured products
        List<Product> featuredProducts = activeProducts.stream()
                .limit(validLimit)
                .collect(Collectors.toList());
        
        return ProductMapper.toDtoList(featuredProducts);
    }

    /**
     * Gets products similar to a specific product.
     *
     * @param productId the ID of the product to find similar items for
     * @return a list of similar product DTOs
     */
    public List<ProductDto> getSimilarProducts(Long productId) {
        logger.debug("Finding products similar to product ID: {}", productId);
        
        if (productId == null) {
            return Collections.emptyList();
        }
        
        try {
            // Get the source product
            Product sourceProduct = productRepository.findById(productId)
                    .orElse(null);
            
            if (sourceProduct == null) {
                logger.warn("Cannot find similar products - source product {} not found", productId);
                return Collections.emptyList();
            }
            
            // Find products in the same category
            List<Product> sameCategoryProducts = productRepository.findByCategoryId(
                    sourceProduct.getCategory().getId());
            
            // Filter out the source product itself
            List<Product> similarProducts = sameCategoryProducts.stream()
                    .filter(product -> !product.getId().equals(productId))
                    .limit(DEFAULT_SEARCH_LIMIT)
                    .collect(Collectors.toList());
            
            return ProductMapper.toDtoList(similarProducts);
            
        } catch (Exception e) {
            logger.error("Error finding similar products for product ID {}: {}", 
                    productId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Applies filters from a search request to a list of products.
     * 
     * @param products the list of products to filter
     * @param searchRequest the search request containing filters
     * @return a filtered list of products
     */
    private List<Product> applyFilters(List<Product> products, ProductSearchRequest searchRequest) {
        if (products == null || products.isEmpty() || searchRequest == null) {
            return Collections.emptyList();
        }
        
        List<Product> filteredProducts = new ArrayList<>(products);
        
        // Apply category filter if not already filtered by category
        if (searchRequest.getCategoryId() != null) {
            filteredProducts = filteredProducts.stream()
                    .filter(product -> product.getCategory() != null && 
                            searchRequest.getCategoryId().equals(product.getCategory().getId()))
                    .collect(Collectors.toList());
        }
        
        // Apply brand filter if not already filtered by brand
        if (searchRequest.getBrand() != null && !searchRequest.getBrand().isEmpty()) {
            filteredProducts = filteredProducts.stream()
                    .filter(product -> product.getBrand() != null && 
                            searchRequest.getBrand().equalsIgnoreCase(product.getBrand()))
                    .collect(Collectors.toList());
        }
        
        // Apply status filter
        if (searchRequest.getStatus() != null && !searchRequest.getStatus().isEmpty()) {
            filteredProducts = filteredProducts.stream()
                    .filter(product -> product.getStatus() != null && 
                            searchRequest.getStatus().equalsIgnoreCase(product.getStatus()))
                    .collect(Collectors.toList());
        }
        
        // Apply price filters
        // TODO: Implement proper price filtering when price entity is available
        // This is a placeholder that assumes Product has price information
        if (searchRequest.getMinPrice() != null || searchRequest.getMaxPrice() != null) {
            logger.warn("Price filtering not fully implemented - needs price entity integration");
        }
        
        return filteredProducts;
    }
    
    /**
     * Creates a Pageable object based on search request parameters.
     * 
     * @param searchRequest the search request with pagination and sorting info
     * @return a configured Pageable object
     */
    private Pageable createPageable(ProductSearchRequest searchRequest) {
        // Determine sort direction
        Direction direction = "DESC".equalsIgnoreCase(searchRequest.getSortDirection()) ?
                Direction.DESC : Direction.ASC;
        
        // Determine sort field with fallback to "name" if invalid
        String sortBy = searchRequest.getSortBy();
        if (sortBy == null || 
                (!sortBy.equals("name") && !sortBy.equals("price") && !sortBy.equals("createdDate"))) {
            sortBy = "name";
        }
        
        // Convert "createdDate" to the actual entity field name
        if ("createdDate".equals(sortBy)) {
            sortBy = "createdAt";
        }
        
        // Create the pageable object
        return PageRequest.of(
                searchRequest.getPage(),
                searchRequest.getSize(),
                Sort.by(direction, sortBy));
    }
    
    /**
     * Creates a Page object from a filtered list with manual pagination.
     * This is a simplified implementation for when JPA repository methods cannot handle
     * all filter conditions directly.
     * 
     * @param filteredList the pre-filtered list of products
     * @param pageable the pagination and sorting parameters
     * @return a Page object with the specified subset of results
     */
    private Page<Product> manualPagination(List<Product> filteredList, Pageable pageable) {
        // Apply sorting
        if (pageable.getSort().isSorted()) {
            // Get the first sort order (we'll ignore multiple sort criteria for simplicity)
            Sort.Order order = pageable.getSort().iterator().next();
            
            // Sort based on property
            String property = order.getProperty();
            boolean ascending = order.getDirection().isAscending();
            
            if ("name".equals(property)) {
                filteredList.sort((p1, p2) -> {
                    if (p1.getName() == null) return ascending ? -1 : 1;
                    if (p2.getName() == null) return ascending ? 1 : -1;
                    return ascending ? 
                            p1.getName().compareTo(p2.getName()) : 
                            p2.getName().compareTo(p1.getName());
                });
            } else if ("createdAt".equals(property)) {
                filteredList.sort((p1, p2) -> {
                    if (p1.getCreatedAt() == null) return ascending ? -1 : 1;
                    if (p2.getCreatedAt() == null) return ascending ? 1 : -1;
                    return ascending ? 
                            p1.getCreatedAt().compareTo(p2.getCreatedAt()) : 
                            p2.getCreatedAt().compareTo(p1.getCreatedAt());
                });
            }
            // Note: price sorting would be implemented here when price entity is available
        }
        
        // Calculate pagination
        int totalElements = filteredList.size();
        int pageSize = pageable.getPageSize();
        int pageIndex = pageable.getPageNumber();
        int fromIndex = pageIndex * pageSize;
        
        // Adjust if out of bounds
        if (fromIndex >= totalElements) {
            return Page.empty(pageable);
        }
        
        int toIndex = Math.min(fromIndex + pageSize, totalElements);
        List<Product> pageContent = filteredList.subList(fromIndex, toIndex);
        
        // Create and return a Page object
        return new org.springframework.data.domain.PageImpl<>(
                pageContent, pageable, totalElements);
    }
    
    /**
     * Validates the limit parameter and returns a valid limit value.
     * 
     * @param limit the requested limit
     * @return a valid limit value (between 1 and MAX_SEARCH_LIMIT)
     */
    private int validateLimit(int limit) {
        if (limit <= 0) {
            return DEFAULT_SEARCH_LIMIT;
        }
        return Math.min(limit, MAX_SEARCH_LIMIT);
    }
}
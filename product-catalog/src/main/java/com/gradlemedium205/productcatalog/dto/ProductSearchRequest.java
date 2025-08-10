package com.gradlemedium205.productcatalog.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Request DTO for product search containing search criteria and filters.
 * Used by the ProductSearchService to filter and search for products in the catalog.
 */
public class ProductSearchRequest {

    // Search term for product name/description
    private String searchTerm;
    
    // Category filter
    private Long categoryId;
    
    // Brand filter
    private String brand;
    
    // Minimum price filter
    private BigDecimal minPrice;
    
    // Maximum price filter
    private BigDecimal maxPrice;
    
    // Status filter
    private String status;
    
    // Sort field (name, price, createdDate)
    private String sortBy;
    
    // Sort direction (ASC, DESC)
    private String sortDirection;
    
    // Page number
    private int page;
    
    // Page size
    private int size;

    /**
     * Default constructor
     */
    public ProductSearchRequest() {
        // Default values for pagination
        this.page = 0;
        this.size = 10;
        this.sortDirection = "ASC";
        this.sortBy = "name";
    }

    /**
     * Gets search term
     * @return search term string
     */
    public String getSearchTerm() {
        return searchTerm;
    }

    /**
     * Sets search term
     * @param searchTerm the search term for product name/description
     */
    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    /**
     * Gets category ID filter
     * @return category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets category ID filter
     * @param categoryId the category ID to filter by
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Gets brand filter
     * @return brand name
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Sets brand filter
     * @param brand the brand name to filter by
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Gets minimum price filter
     * @return minimum price
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }

    /**
     * Sets minimum price filter
     * @param minPrice the minimum price to filter by
     */
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    /**
     * Gets maximum price filter
     * @return maximum price
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    /**
     * Sets maximum price filter
     * @param maxPrice the maximum price to filter by
     */
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    /**
     * Gets status filter
     * @return product status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets status filter
     * @param status the product status to filter by
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets sort field
     * @return field to sort by
     */
    public String getSortBy() {
        return sortBy;
    }

    /**
     * Sets sort field
     * @param sortBy the field to sort by (name, price, createdDate)
     */
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    /**
     * Gets sort direction
     * @return sort direction (ASC or DESC)
     */
    public String getSortDirection() {
        return sortDirection;
    }

    /**
     * Sets sort direction
     * @param sortDirection the sort direction (ASC or DESC)
     */
    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }

    /**
     * Gets page number
     * @return page number
     */
    public int getPage() {
        return page;
    }

    /**
     * Sets page number
     * @param page the page number for pagination
     */
    public void setPage(int page) {
        this.page = page;
    }

    /**
     * Gets page size
     * @return page size
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets page size
     * @param size the page size for pagination
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Checks if any filters are applied
     * @return true if any filter is applied, false otherwise
     */
    public boolean hasFilters() {
        return categoryId != null || 
               brand != null && !brand.isEmpty() || 
               status != null && !status.isEmpty() || 
               hasPriceFilter();
    }

    /**
     * Checks if price filter is applied
     * @return true if minimum or maximum price filter is applied, false otherwise
     */
    public boolean hasPriceFilter() {
        return minPrice != null || maxPrice != null;
    }

    /**
     * Validates the search request parameters
     * @return true if request is valid, false otherwise
     */
    public boolean isValid() {
        // Check if sort direction is valid
        if (sortDirection != null && 
            !sortDirection.equals("ASC") && 
            !sortDirection.equals("DESC")) {
            return false;
        }
        
        // Check if sort field is valid
        if (sortBy != null && 
            !sortBy.equals("name") && 
            !sortBy.equals("price") && 
            !sortBy.equals("createdDate")) {
            return false;
        }
        
        // Check if price range is valid when both are specified
        if (minPrice != null && maxPrice != null && 
            minPrice.compareTo(maxPrice) > 0) {
            return false;
        }
        
        // Check if pagination parameters are valid
        return page >= 0 && size > 0;
    }
    
    @Override
    public String toString() {
        return "ProductSearchRequest{" +
                "searchTerm='" + searchTerm + '\'' +
                ", categoryId=" + categoryId +
                ", brand='" + brand + '\'' +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", status='" + status + '\'' +
                ", sortBy='" + sortBy + '\'' +
                ", sortDirection='" + sortDirection + '\'' +
                ", page=" + page +
                ", size=" + size +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductSearchRequest that = (ProductSearchRequest) o;
        return page == that.page &&
                size == that.size &&
                Objects.equals(searchTerm, that.searchTerm) &&
                Objects.equals(categoryId, that.categoryId) &&
                Objects.equals(brand, that.brand) &&
                Objects.equals(minPrice, that.minPrice) &&
                Objects.equals(maxPrice, that.maxPrice) &&
                Objects.equals(status, that.status) &&
                Objects.equals(sortBy, that.sortBy) &&
                Objects.equals(sortDirection, that.sortDirection);
    }

    @Override
    public int hashCode() {
        return Objects.hash(searchTerm, categoryId, brand, minPrice, maxPrice, status, 
                           sortBy, sortDirection, page, size);
    }
}
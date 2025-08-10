package com.gradlemedium205.productcatalog.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO for product search results with pagination support.
 * This class encapsulates search results along with pagination metadata
 * to facilitate proper client-side rendering and navigation through search results.
 */
public class ProductSearchResponse {
    
    /**
     * List of products matching the search criteria
     */
    private List<ProductDto> products;
    
    /**
     * Total number of elements across all pages
     */
    private long totalElements;
    
    /**
     * Total number of pages available for the search query
     */
    private int totalPages;
    
    /**
     * Current page number (0-based)
     */
    private int currentPage;
    
    /**
     * Page size (number of elements per page)
     */
    private int pageSize;
    
    /**
     * Indicates if there is a next page available
     */
    private boolean hasNext;
    
    /**
     * Indicates if there is a previous page available
     */
    private boolean hasPrevious;
    
    /**
     * Default constructor initializing an empty product list
     */
    public ProductSearchResponse() {
        this.products = new ArrayList<>();
    }
    
    /**
     * Gets the list of products in the search results
     * 
     * @return list of products matching search criteria
     */
    public List<ProductDto> getProducts() {
        return products;
    }
    
    /**
     * Sets the list of products in the search results
     * 
     * @param products list of products matching search criteria
     */
    public void setProducts(List<ProductDto> products) {
        this.products = products;
    }
    
    /**
     * Gets the total number of elements across all pages
     * 
     * @return total number of elements
     */
    public long getTotalElements() {
        return totalElements;
    }
    
    /**
     * Sets the total number of elements across all pages
     * 
     * @param totalElements total number of elements
     */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }
    
    /**
     * Gets the total number of pages available
     * 
     * @return total number of pages
     */
    public int getTotalPages() {
        return totalPages;
    }
    
    /**
     * Sets the total number of pages available
     * 
     * @param totalPages total number of pages
     */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }
    
    /**
     * Gets the current page number
     * 
     * @return current page number (0-based)
     */
    public int getCurrentPage() {
        return currentPage;
    }
    
    /**
     * Sets the current page number
     * 
     * @param currentPage current page number (0-based)
     */
    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }
    
    /**
     * Gets the page size (elements per page)
     * 
     * @return number of elements per page
     */
    public int getPageSize() {
        return pageSize;
    }
    
    /**
     * Sets the page size (elements per page)
     * 
     * @param pageSize number of elements per page
     */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
    
    /**
     * Checks if there is a next page available
     * 
     * @return true if there is a next page, false otherwise
     */
    public boolean isHasNext() {
        return hasNext;
    }
    
    /**
     * Sets whether there is a next page available
     * 
     * @param hasNext true if there is a next page, false otherwise
     */
    public void setHasNext(boolean hasNext) {
        this.hasNext = hasNext;
    }
    
    /**
     * Checks if there is a previous page available
     * 
     * @return true if there is a previous page, false otherwise
     */
    public boolean isHasPrevious() {
        return hasPrevious;
    }
    
    /**
     * Sets whether there is a previous page available
     * 
     * @param hasPrevious true if there is a previous page, false otherwise
     */
    public void setHasPrevious(boolean hasPrevious) {
        this.hasPrevious = hasPrevious;
    }
    
    /**
     * Helper method to calculate pagination metadata based on current page and total results
     * 
     * @param currentPage the current page number (0-based)
     * @param pageSize the number of elements per page
     * @param totalElements the total number of elements across all pages
     * @return the configured ProductSearchResponse with pagination metadata
     */
    public static ProductSearchResponse createWithPagination(int currentPage, int pageSize, long totalElements) {
        ProductSearchResponse response = new ProductSearchResponse();
        response.setCurrentPage(currentPage);
        response.setPageSize(pageSize);
        response.setTotalElements(totalElements);
        
        // Calculate total pages
        int totalPages = pageSize > 0 ? (int) Math.ceil((double) totalElements / pageSize) : 0;
        response.setTotalPages(totalPages);
        
        // Set navigation flags
        response.setHasNext(currentPage < totalPages - 1);
        response.setHasPrevious(currentPage > 0);
        
        return response;
    }
    
    @Override
    public String toString() {
        return "ProductSearchResponse{" +
                "products=" + (products != null ? products.size() : 0) + " items" +
                ", totalElements=" + totalElements +
                ", totalPages=" + totalPages +
                ", currentPage=" + currentPage +
                ", pageSize=" + pageSize +
                ", hasNext=" + hasNext +
                ", hasPrevious=" + hasPrevious +
                '}';
    }
    
    // TODO: Add builder pattern for easier response construction
    
    // TODO: Consider adding convenience methods for working with page data
    
    // FIXME: The isHasNext/isHasPrevious method names should follow Java Bean conventions
    // but this would require renaming the fields or adjusting the getters
}
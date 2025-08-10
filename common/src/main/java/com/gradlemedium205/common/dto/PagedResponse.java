package com.gradlemedium205.common.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response wrapper for paginated data including page information, total counts, and data collection.
 * Extends the generic ApiResponse class to provide standardized pagination information for REST endpoints.
 *
 * @param <T> The type of elements in the content list
 */
public class PagedResponse<T> extends ApiResponse<List<T>> {

    private final int pageNumber;
    private final int pageSize;
    private final long totalElements;
    private final int totalPages;
    private final boolean first;
    private final boolean last;
    private final boolean hasNext;
    private final boolean hasPrevious;

    /**
     * Constructor for creating a paged response with pagination details.
     *
     * @param content The list of items for the current page
     * @param pageNumber The current page number (0-based)
     * @param pageSize The number of items per page
     * @param totalElements The total number of elements across all pages
     */
    public PagedResponse(List<T> content, int pageNumber, int pageSize, long totalElements) {
        // Call the superclass constructor to set up base response fields
        super(true, "Successfully retrieved page data", content, LocalDateTime.now(), null);
        
        // Initialize pagination fields
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
        
        // Calculate derived pagination values
        this.totalPages = pageSize > 0 ? (int) Math.ceil((double) totalElements / (double) pageSize) : 0;
        this.first = pageNumber == 0;
        this.last = pageNumber >= totalPages - 1;
        this.hasNext = !last;
        this.hasPrevious = !first;
    }

    /**
     * Gets the content list for the current page.
     *
     * @return List of items for the current page
     */
    public List<T> getContent() {
        return getData();
    }

    /**
     * Gets the current page number (0-based).
     *
     * @return The current page number
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * Gets the page size (number of items per page).
     *
     * @return The page size
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Gets the total number of elements across all pages.
     *
     * @return The total number of elements
     */
    public long getTotalElements() {
        return totalElements;
    }

    /**
     * Gets the total number of pages.
     *
     * @return The total number of pages
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Checks if this is the first page.
     *
     * @return true if this is the first page, false otherwise
     */
    public boolean isFirst() {
        return first;
    }

    /**
     * Checks if this is the last page.
     *
     * @return true if this is the last page, false otherwise
     */
    public boolean isLast() {
        return last;
    }

    /**
     * Checks if there is a next page.
     *
     * @return true if there is a next page, false otherwise
     */
    public boolean hasNext() {
        return hasNext;
    }

    /**
     * Checks if there is a previous page.
     *
     * @return true if there is a previous page, false otherwise
     */
    public boolean hasPrevious() {
        return hasPrevious;
    }
    
    // FIXME: Consider adding support for custom sorting information
    
    // TODO: Add method to convert from Spring Data Page object when integrating with Spring Data repositories
}
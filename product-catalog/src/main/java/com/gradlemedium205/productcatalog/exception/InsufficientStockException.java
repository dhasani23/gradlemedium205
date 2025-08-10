package com.gradlemedium205.productcatalog.exception;

import com.gradlemedium205.common.constants.ErrorCodes;
import com.gradlemedium205.common.exception.BaseException;

/**
 * Exception thrown when inventory operations fail due to insufficient stock.
 * This exception is typically thrown during operations like product reservation or
 * order processing when the requested quantity exceeds the available quantity.
 *
 * This exception provides information about:
 * - The product that has insufficient stock
 * - The quantity that was requested
 * - The available quantity in stock
 */
public class InsufficientStockException extends BaseException {

    private final String productId;
    private final int requestedQuantity;
    private final int availableQuantity;

    /**
     * Constructs an InsufficientStockException with details about the product stock issue.
     *
     * @param productId The ID of the product with insufficient stock
     * @param requestedQuantity The quantity that was requested
     * @param availableQuantity The available quantity in stock
     */
    public InsufficientStockException(String productId, int requestedQuantity, int availableQuantity) {
        super(
            ErrorCodes.BUSINESS_RULE_VIOLATION,
            String.format("Insufficient stock for product ID %s: requested %d, available %d", 
                productId, requestedQuantity, availableQuantity)
        );
        
        this.productId = productId;
        this.requestedQuantity = requestedQuantity;
        this.availableQuantity = availableQuantity;
        
        // Set a more specific user-friendly message
        setUserMessage(String.format("The requested quantity (%d) for product %s exceeds available stock (%d)", 
            requestedQuantity, productId, availableQuantity));
    }

    /**
     * Gets the ID of the product with insufficient stock.
     *
     * @return The product ID
     */
    public String getProductId() {
        return productId;
    }

    /**
     * Gets the quantity that was requested.
     *
     * @return The requested quantity
     */
    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    /**
     * Gets the available quantity in stock.
     *
     * @return The available quantity
     */
    public int getAvailableQuantity() {
        return availableQuantity;
    }
    
    /**
     * Calculates the shortage amount (how many items are missing).
     *
     * @return The shortage amount (requested - available)
     */
    public int getShortageAmount() {
        return requestedQuantity - availableQuantity;
    }
    
    /**
     * Determines if any stock is available at all.
     *
     * @return true if some stock is available but insufficient, false if no stock is available
     */
    public boolean hasPartialStock() {
        return availableQuantity > 0;
    }
    
    // TODO: Add additional helper methods as needed for inventory management
}
package com.gradlemedium205.productcatalog.exception;

import com.gradlemedium205.common.constants.ErrorCodes;
import com.gradlemedium205.common.exception.BaseException;

/**
 * Exception thrown when a requested product is not found in the catalog.
 * This exception is used by the product catalog service layer when attempting
 * to retrieve, update, or perform operations on a product that doesn't exist.
 */
public class ProductNotFoundException extends BaseException {
    
    private final String productId;
    
    /**
     * Constructs a new ProductNotFoundException with the specified product ID.
     * Uses a default error message format.
     *
     * @param productId the ID of the product that was not found
     */
    public ProductNotFoundException(String productId) {
        super(ErrorCodes.RESOURCE_NOT_FOUND, String.format("Product not found with ID: %s", productId));
        this.productId = productId;
        
        // Set a user-friendly message
        setUserMessage(String.format("We couldn't find the product you're looking for (ID: %s).", productId));
    }
    
    /**
     * Constructs a new ProductNotFoundException with the specified product ID and custom message.
     *
     * @param productId the ID of the product that was not found
     * @param message custom error message
     */
    public ProductNotFoundException(String productId, String message) {
        super(ErrorCodes.RESOURCE_NOT_FOUND, message);
        this.productId = productId;
        
        // Set a user-friendly message based on the custom message
        setUserMessage(String.format("Product not found: %s", message));
    }
    
    /**
     * Returns the ID of the product that was not found.
     *
     * @return the product ID
     */
    public String getProductId() {
        return productId;
    }
    
    // FIXME: Add support for including additional product metadata if available
    
    /**
     * Creates a structured error response that can be used in REST API responses.
     * 
     * @return an error map containing relevant error details
     * @deprecated Use the ApiResponse utility for generating structured error responses
     */
    @Deprecated
    public Object toErrorResponse() {
        // TODO: Implement structured error response for API consumers
        return null;
    }
}
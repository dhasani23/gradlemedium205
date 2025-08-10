package com.ecommerce.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ecommerce.common.dto.ErrorResponse;
import com.ecommerce.common.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler that catches and processes all uncaught exceptions across the application.
 * Provides centralized exception handling for the application, ensuring consistent error responses
 * for clients regardless of where an exception occurs.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Logger instance for exception logging
    private final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles generic exceptions and returns standardized error response
     *
     * @param ex The exception that was thrown
     * @return A ResponseEntity containing standardized error information
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        logger.error("Unhandled exception occurred", ex);
        
        // Create a standard error response for any unhandled exceptions
        ErrorResponse errorResponse = new ErrorResponse(
            "INTERNAL_SERVER_ERROR",
            "An unexpected error occurred. Please try again later or contact support.",
            ex.getMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            LocalDateTime.now()
        );
        
        // Return a response with 500 Internal Server Error status
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Handles validation exceptions from request body validation
     *
     * @param ex The MethodArgumentNotValidException thrown during validation
     * @return A ResponseEntity containing validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        logger.warn("Validation exception occurred", ex);
        
        // Extract field validation errors
        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            validationErrors.put(error.getField(), error.getDefaultMessage())
        );
        
        // Create a validation error response
        ErrorResponse errorResponse = new ErrorResponse(
            "VALIDATION_ERROR",
            "Validation failed for the request",
            "One or more fields failed validation. Please check your input and try again.",
            HttpStatus.BAD_REQUEST.value(),
            LocalDateTime.now()
        );
        
        // Add validation details to the error response
        errorResponse.setValidationErrors(validationErrors);
        
        // Return a response with 400 Bad Request status
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles resource not found exceptions
     *
     * @param ex The ResourceNotFoundException that was thrown
     * @return A ResponseEntity indicating the resource was not found
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        logger.warn("Resource not found: {}", ex.getMessage());
        
        // Create a resource not found error response
        ErrorResponse errorResponse = new ErrorResponse(
            "RESOURCE_NOT_FOUND",
            ex.getMessage(),
            ex.getResourceId() != null ? 
                "The requested resource with ID " + ex.getResourceId() + " could not be found." :
                "The requested resource could not be found.",
            HttpStatus.NOT_FOUND.value(),
            LocalDateTime.now()
        );
        
        // Add resource type information if available
        if (ex.getResourceType() != null) {
            Map<String, Object> additionalDetails = new HashMap<>();
            additionalDetails.put("resourceType", ex.getResourceType());
            if (ex.getResourceId() != null) {
                additionalDetails.put("resourceId", ex.getResourceId());
            }
            errorResponse.setAdditionalDetails(additionalDetails);
        }
        
        // Return a response with 404 Not Found status
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
}
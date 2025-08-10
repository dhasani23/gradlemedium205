package com.gradlemedium205.common.constants;

/**
 * Enumeration defining standardized error codes used throughout the application 
 * for consistent error handling. Each error code includes a string code representation 
 * and a default error message.
 *
 * These codes are used by the exception classes to provide consistent error reporting
 * across the application.
 */
public enum ErrorCodes {

    /**
     * Error code for validation failures (e.g., missing required fields, invalid format).
     */
    VALIDATION_ERROR("VAL_ERR", "Validation error occurred"),
    
    /**
     * Error code for business rule violations (e.g., insufficient funds, expired subscription).
     */
    BUSINESS_RULE_VIOLATION("BUS_ERR", "Business rule violation"),
    
    /**
     * Error code for resource not found scenarios (e.g., entity not found by ID).
     */
    RESOURCE_NOT_FOUND("NOT_FOUND", "Requested resource not found"),
    
    /**
     * Error code for unauthorized access attempts (e.g., insufficient permissions).
     */
    UNAUTHORIZED_ACCESS("UNAUTH", "Unauthorized access"),
    
    /**
     * Error code for system-level errors (e.g., database connection failure, external service timeout).
     */
    SYSTEM_ERROR("SYS_ERR", "System error occurred"),
    
    /**
     * Error code for service unavailability (e.g., external service down, maintenance mode).
     */
    SERVICE_UNAVAILABLE("SVC_UNAVAIL", "Service is currently unavailable");
    
    private final String code;
    private final String message;
    
    /**
     * Constructor for ErrorCodes enum.
     *
     * @param code    The error code string representation
     * @param message The default error message
     */
    ErrorCodes(String code, String message) {
        this.code = code;
        this.message = message;
    }
    
    /**
     * Gets the error code string.
     *
     * @return The error code string representation
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Gets the default error message.
     *
     * @return The default error message associated with this error code
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Returns a string representation of the error code.
     * 
     * @return A string in the format "ERROR_NAME [CODE]: Message"
     */
    @Override
    public String toString() {
        return this.name() + " [" + code + "]: " + message;
    }
    
    // TODO: Add method to lookup ErrorCode by string code if needed in the future
}
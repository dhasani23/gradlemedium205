package com.gradlemedium205.common.exception;

import com.gradlemedium205.common.constants.ErrorCodes;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Exception thrown when business rule violations occur.
 * This exception extends BaseException and provides additional information about
 * the specific business rule that was violated along with contextual data.
 * 
 * @author GradleMedium205
 * @version 1.0
 */
public class BusinessException extends BaseException {
    
    private String businessRule;
    private Map<String, Object> contextData;
    
    /**
     * Constructor with business error message.
     * Initializes the exception with the BUSINESS_RULE_VIOLATION error code.
     * 
     * @param message The error message describing the business rule violation
     */
    public BusinessException(String message) {
        super(ErrorCodes.BUSINESS_RULE_VIOLATION, message);
        this.contextData = new HashMap<>();
    }
    
    /**
     * Constructor with business rule description and message.
     * Initializes the exception with the BUSINESS_RULE_VIOLATION error code and
     * specific business rule that was violated.
     * 
     * @param businessRule Description of the business rule that was violated
     * @param message The error message describing the business rule violation
     */
    public BusinessException(String businessRule, String message) {
        super(ErrorCodes.BUSINESS_RULE_VIOLATION, message);
        this.businessRule = businessRule;
        this.contextData = new HashMap<>();
    }
    
    /**
     * Constructor with business rule description, message, and cause.
     * 
     * @param businessRule Description of the business rule that was violated
     * @param message The error message describing the business rule violation
     * @param cause The underlying cause of this exception
     */
    public BusinessException(String businessRule, String message, Throwable cause) {
        super(ErrorCodes.BUSINESS_RULE_VIOLATION, message, cause);
        this.businessRule = businessRule;
        this.contextData = new HashMap<>();
    }
    
    /**
     * Gets the description of the violated business rule.
     * 
     * @return The business rule description
     */
    public String getBusinessRule() {
        return businessRule;
    }
    
    /**
     * Sets the description of the violated business rule.
     * 
     * @param businessRule The business rule description to set
     */
    public void setBusinessRule(String businessRule) {
        this.businessRule = businessRule;
    }
    
    /**
     * Gets the context data related to the business rule violation.
     * The returned map is unmodifiable to prevent direct modification.
     * Use addContextData method to add new context data.
     * 
     * @return Unmodifiable map of context data
     */
    public Map<String, Object> getContextData() {
        return Collections.unmodifiableMap(contextData);
    }
    
    /**
     * Adds context data to the exception.
     * This method allows adding additional contextual information about the business rule violation.
     * 
     * @param key The key for the context data
     * @param value The value associated with the key
     * @throws IllegalArgumentException if key is null or empty
     */
    public void addContextData(String key, Object value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Context data key cannot be null or empty");
        }
        this.contextData.put(key, value);
    }
    
    /**
     * Returns a string representation of this exception including the error code,
     * business rule, and context data.
     * 
     * @return String representation of the exception
     */
    @Override
    public String toString() {
        return String.format("BusinessException [errorCode=%s, businessRule=%s, message=%s, contextData=%s]",
                getErrorCode(), businessRule, getMessage(), contextData);
    }
    
    // TODO: Add methods for bulk adding context data (Map<String, Object>)
    
    // FIXME: Consider adding validation for business rule parameter in constructors
}
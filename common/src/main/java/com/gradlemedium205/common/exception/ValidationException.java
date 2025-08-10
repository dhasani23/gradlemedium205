package com.gradlemedium205.common.exception;

import com.gradlemedium205.common.constants.ErrorCodes;

/**
 * Exception thrown when data validation fails, extending BaseException with validation-specific error information.
 * This exception is used throughout the application to indicate that input data failed validation rules.
 */
public class ValidationException extends BaseException {

    private final String fieldName;
    private final Object rejectedValue;

    /**
     * Constructor with validation error message.
     * Sets the default error code to VALIDATION_ERROR.
     *
     * @param message The validation error message
     */
    public ValidationException(String message) {
        super(ErrorCodes.VALIDATION_ERROR, message);
        this.fieldName = null;
        this.rejectedValue = null;
    }

    /**
     * Constructor with field name, rejected value, and message.
     * This constructor allows for more detailed validation error information.
     *
     * @param fieldName     Name of the field that failed validation
     * @param rejectedValue The value that was rejected during validation
     * @param message       The validation error message
     */
    public ValidationException(String fieldName, Object rejectedValue, String message) {
        super(ErrorCodes.VALIDATION_ERROR, message);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    /**
     * Gets the name of the field that failed validation.
     *
     * @return The field name or null if not specified
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * Gets the value that was rejected during validation.
     *
     * @return The rejected value or null if not specified
     */
    public Object getRejectedValue() {
        return rejectedValue;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        
        if (fieldName != null) {
            sb.append(" [Field: ").append(fieldName);
            
            if (rejectedValue != null) {
                sb.append(", Rejected value: ").append(rejectedValue);
            }
            
            sb.append("]");
        }
        
        return sb.toString();
    }
}
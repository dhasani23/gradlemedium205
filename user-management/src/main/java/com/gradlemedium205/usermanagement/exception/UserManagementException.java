package com.gradlemedium205.usermanagement.exception;

import com.gradlemedium205.common.constants.ErrorCodes;
import com.gradlemedium205.common.exception.BaseException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom exception class for user management specific errors.
 * 
 * This class extends the application's BaseException and adds user management specific
 * functionality such as error codes and additional error details. It provides methods
 * for adding contextual information about the error that occurred.
 */
public class UserManagementException extends BaseException {

    private final String errorCode;
    private final Map<String, Object> details;

    /**
     * Constructor with error message only.
     * Uses system error code by default.
     *
     * @param message The error message
     */
    public UserManagementException(String message) {
        super(ErrorCodes.SYSTEM_ERROR, message);
        this.errorCode = ErrorCodes.SYSTEM_ERROR.getCode();
        this.details = new HashMap<>();
    }

    /**
     * Constructor with error message and cause.
     * Uses system error code by default.
     *
     * @param message The error message
     * @param cause The underlying cause of this exception
     */
    public UserManagementException(String message, Throwable cause) {
        super(ErrorCodes.SYSTEM_ERROR, message, cause);
        this.errorCode = ErrorCodes.SYSTEM_ERROR.getCode();
        this.details = new HashMap<>();
    }

    /**
     * Constructor with error code and message.
     * Allows specifying a custom error code for the user management domain.
     *
     * @param errorCode The specific error code for this user management error
     * @param message The error message
     */
    public UserManagementException(String errorCode, String message) {
        super(ErrorCodes.SYSTEM_ERROR, message);
        this.errorCode = errorCode;
        this.details = new HashMap<>();
    }
    
    /**
     * Constructor with error code, message, and cause.
     * Allows specifying a custom error code and underlying cause.
     *
     * @param errorCode The specific error code for this user management error
     * @param message The error message
     * @param cause The underlying cause of this exception
     */
    public UserManagementException(String errorCode, String message, Exception cause) {
        super(ErrorCodes.SYSTEM_ERROR, message, cause);
        this.errorCode = errorCode;
        this.details = new HashMap<>();
    }

    /**
     * Adds additional error detail to the exception.
     * This method is useful for including context-specific information about the error.
     *
     * @param key The key for the error detail
     * @param value The value of the error detail
     * @return This exception instance for method chaining
     */
    public UserManagementException addDetail(String key, Object value) {
        if (key != null && value != null) {
            this.details.put(key, value);
        }
        return this;
    }

    /**
     * Gets the specific error code for the user management error.
     *
     * @return The error code
     */
    public String getSpecificErrorCode() {
        return errorCode;
    }

    /**
     * Gets the additional error details.
     *
     * @return An unmodifiable view of the error details map
     */
    public Map<String, Object> getDetails() {
        return Collections.unmodifiableMap(details);
    }

    /**
     * Returns a detailed string representation of the exception including
     * the specific error code and any additional details.
     * 
     * @return A detailed string representation of the exception
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        sb.append("\nSpecific Error Code: ").append(errorCode);
        
        if (!details.isEmpty()) {
            sb.append("\nDetails: ");
            details.forEach((key, value) -> sb.append("\n  ").append(key).append(": ").append(value));
        }
        
        return sb.toString();
    }

    // TODO: Add more specialized constructors for specific user management error scenarios
    
    // FIXME: Consider using enum for user management specific error codes instead of strings
}
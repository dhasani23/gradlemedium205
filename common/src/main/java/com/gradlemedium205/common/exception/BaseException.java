package com.gradlemedium205.common.exception;

import com.gradlemedium205.common.constants.ErrorCodes;
import java.time.LocalDateTime;

/**
 * Abstract base exception class providing common exception handling functionality
 * and standardized error information across the application.
 * 
 * This class extends RuntimeException and adds structured error handling with:
 * - Standardized error codes from the ErrorCodes enum
 * - User-friendly error messages
 * - Timestamp tracking for when exceptions occur
 *
 * All application-specific exceptions should extend this class to ensure
 * consistent error handling and reporting throughout the application.
 */
public abstract class BaseException extends RuntimeException {
    
    private final ErrorCodes errorCode;
    private String userMessage;
    private final LocalDateTime timestamp;
    
    /**
     * Constructor with error code and message.
     *
     * @param errorCode The error code associated with this exception
     * @param message The technical error message
     */
    public BaseException(ErrorCodes errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.userMessage = errorCode.getMessage(); // Default to the error code's message
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with error code, message, and cause.
     *
     * @param errorCode The error code associated with this exception
     * @param message The technical error message
     * @param cause The underlying cause of this exception
     */
    public BaseException(ErrorCodes errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.userMessage = errorCode.getMessage(); // Default to the error code's message
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Gets the error code associated with this exception.
     *
     * @return The error code
     */
    public ErrorCodes getErrorCode() {
        return errorCode;
    }
    
    /**
     * Gets the user-friendly error message.
     * This message is intended to be displayed to end users.
     *
     * @return The user-friendly error message
     */
    public String getUserMessage() {
        return userMessage;
    }
    
    /**
     * Sets the user-friendly error message.
     * This should be called when the default message from the error code
     * needs to be overridden with a more specific message.
     *
     * @param userMessage The user-friendly message to set
     */
    public void setUserMessage(String userMessage) {
        this.userMessage = userMessage;
    }
    
    /**
     * Gets the timestamp when this exception occurred.
     *
     * @return The timestamp of when the exception occurred
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Returns a detailed string representation of the exception including
     * error code, technical message, user message, and timestamp.
     * 
     * @return A detailed string representation of the exception
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " [" + 
               errorCode.getCode() + "] - " +
               getMessage() + " (User: " + userMessage + ") - " +
               "Time: " + timestamp;
    }
    
    // FIXME: Consider implementing serialization support if these exceptions 
    // need to be transmitted across process boundaries
}
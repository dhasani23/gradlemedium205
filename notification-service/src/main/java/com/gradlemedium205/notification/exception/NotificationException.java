package com.gradlemedium205.notification.exception;

import com.gradlemedium205.common.constants.ErrorCodes;
import com.gradlemedium205.common.exception.BaseException;

/**
 * Custom exception for notification service specific errors.
 * 
 * This exception is thrown when notification operations encounter errors that are specific
 * to the notification service domain, such as template issues, delivery failures,
 * channel configuration problems, etc.
 * 
 * It extends the BaseException to provide consistent error handling across the application.
 */
public class NotificationException extends BaseException {
    
    /**
     * Constructor with error message.
     * 
     * @param message The technical error message describing the notification issue
     */
    public NotificationException(String message) {
        super(ErrorCodes.SYSTEM_ERROR, message);
        // By default, use SYSTEM_ERROR for notification issues
        // TODO: Consider creating more specific error codes for notification issues
    }
    
    /**
     * Constructor with error message and cause.
     * 
     * @param message The technical error message describing the notification issue
     * @param cause The underlying exception that caused this notification exception
     */
    public NotificationException(String message, Throwable cause) {
        super(ErrorCodes.SYSTEM_ERROR, message, cause);
        // By default, use SYSTEM_ERROR for notification issues
        // TODO: Consider creating more specific error codes for notification issues
    }
    
    /**
     * Constructor with specific error code, message and cause.
     * 
     * @param errorCode The specific error code for this notification exception
     * @param message The technical error message describing the notification issue
     * @param cause The underlying exception that caused this notification exception
     */
    protected NotificationException(ErrorCodes errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
    
    /**
     * Constructor with specific error code and message.
     * 
     * @param errorCode The specific error code for this notification exception
     * @param message The technical error message describing the notification issue
     */
    protected NotificationException(ErrorCodes errorCode, String message) {
        super(errorCode, message);
    }
    
    // FIXME: Add specific notification error handling methods if needed
}
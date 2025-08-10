package com.gradlemedium205.notification.exception;

import com.gradlemedium205.common.constants.ErrorCodes;

/**
 * Exception thrown when notification delivery fails.
 * 
 * This exception indicates that a notification could not be delivered to the intended 
 * recipient through the selected channel. This could be due to various reasons such as:
 * - Invalid recipient address
 * - Channel service unavailability
 * - Rate limiting
 * - Authentication failure with the delivery service
 * - Network connectivity issues
 * 
 * It extends the NotificationException to maintain consistent exception hierarchy.
 */
public class NotificationDeliveryException extends NotificationException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Constructor with error message.
     * 
     * @param message The technical error message describing the delivery failure
     */
    public NotificationDeliveryException(String message) {
        // Using a more specific error code for delivery failures
        super(ErrorCodes.SERVICE_UNAVAILABLE, message);
    }
    
    /**
     * Constructor with error message and cause.
     * 
     * @param message The technical error message describing the delivery failure
     * @param cause The underlying exception that caused this delivery failure
     */
    public NotificationDeliveryException(String message, Throwable cause) {
        super(ErrorCodes.SERVICE_UNAVAILABLE, message, cause);
    }
    
    /**
     * Utility method to create an exception with information about the notification
     * and the delivery channel that failed.
     * 
     * @param notificationId ID of the notification that failed to deliver
     * @param channel The channel through which delivery was attempted
     * @param errorDetails Specific error details about why the delivery failed
     * @return A constructed NotificationDeliveryException with formatted message
     */
    public static NotificationDeliveryException deliveryFailure(String notificationId, 
                                                              String channel, 
                                                              String errorDetails) {
        String message = String.format("Failed to deliver notification [%s] through channel [%s]. Error: %s", 
                                      notificationId, channel, errorDetails);
        return new NotificationDeliveryException(message);
    }
    
    /**
     * Utility method to create an exception with information about the notification
     * and the delivery channel that failed, including the underlying cause.
     * 
     * @param notificationId ID of the notification that failed to deliver
     * @param channel The channel through which delivery was attempted
     * @param errorDetails Specific error details about why the delivery failed
     * @param cause The underlying exception that caused this delivery failure
     * @return A constructed NotificationDeliveryException with formatted message and cause
     */
    public static NotificationDeliveryException deliveryFailure(String notificationId, 
                                                              String channel, 
                                                              String errorDetails, 
                                                              Throwable cause) {
        String message = String.format("Failed to deliver notification [%s] through channel [%s]. Error: %s", 
                                      notificationId, channel, errorDetails);
        return new NotificationDeliveryException(message, cause);
    }
    
    // TODO: Add more specific delivery failure scenarios (e.g., recipientNotFound, channelUnavailable)
    
    // FIXME: Consider adding metadata about delivery attempts and failures to help with diagnostics
}
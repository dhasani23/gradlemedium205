package com.gradlemedium205.notification.enums;

/**
 * Enumeration defining notification delivery status.
 * <p>
 * This enum represents the different states a notification can have during
 * its lifecycle from creation to final delivery (or failure).
 * </p>
 * 
 * @author gradlemedium205
 * @version 1.0
 */
public enum NotificationStatus {
    /**
     * Notification is waiting to be processed and sent.
     * Initial state for all notifications.
     */
    PENDING,
    
    /**
     * Notification has been sent to the delivery service/provider 
     * but confirmation of delivery to the end recipient is not yet received.
     */
    SENT,
    
    /**
     * Notification has been successfully delivered to the intended recipient.
     * This is the final successful state in the notification lifecycle.
     */
    DELIVERED,
    
    /**
     * Notification delivery has failed.
     * This could be due to various reasons like invalid recipient address,
     * network issues, service provider errors, etc.
     * 
     * TODO: Consider adding failure reason codes to provide more granular error information
     */
    FAILED;
    
    /**
     * Determines if the notification is in a terminal state.
     * Terminal states are those that don't transition to another state.
     * 
     * @return true if the notification is in a terminal state (DELIVERED or FAILED), false otherwise
     */
    public boolean isTerminalState() {
        return this == DELIVERED || this == FAILED;
    }
    
    /**
     * Checks if notification delivery was successful.
     * 
     * @return true if the notification was successfully delivered, false otherwise
     */
    public boolean isSuccessful() {
        return this == DELIVERED;
    }
    
    /**
     * Checks if notification is still in progress (not in terminal state).
     * 
     * @return true if the notification is still in progress, false otherwise
     */
    public boolean isInProgress() {
        return this == PENDING || this == SENT;
    }
    
    // FIXME: Consider adding metrics tracking for status transitions
}
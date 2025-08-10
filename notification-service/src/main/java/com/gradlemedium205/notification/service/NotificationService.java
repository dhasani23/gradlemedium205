package com.gradlemedium205.notification.service;

import com.gradlemedium205.notification.dto.NotificationRequest;
import com.gradlemedium205.notification.dto.NotificationResponse;

import java.util.List;

/**
 * Main service interface for notification operations.
 * <p>
 * This interface defines the core operations for the notification system,
 * including sending, scheduling, tracking, and managing notifications.
 * Implementations of this interface should handle the complex logic of
 * notification routing, delivery, and status tracking across different
 * channels (email, SMS, push notifications).
 * </p>
 * <p>
 * The notification service is designed to be:
 * <ul>
 *   <li>Channel-agnostic: supporting multiple notification channels</li>
 *   <li>Reliable: ensuring notifications are delivered or properly tracked if failed</li>
 *   <li>Scalable: capable of handling large volumes of notifications</li>
 *   <li>Flexible: supporting immediate and scheduled deliveries</li>
 * </ul>
 * </p>
 *
 * @author gradlemedium205
 * @version 1.0
 */
public interface NotificationService {

    /**
     * Sends a notification based on the request immediately.
     * <p>
     * This method processes a notification request and attempts to deliver it through
     * the specified channel. The method returns a response object containing delivery
     * status and tracking information.
     * </p>
     * 
     * @param request the notification request containing recipient and content details
     * @return a response object with delivery status and tracking information
     * @throws IllegalArgumentException if the request is invalid
     */
    NotificationResponse sendNotification(NotificationRequest request);

    /**
     * Schedules a notification for future delivery.
     * <p>
     * This method queues a notification for delivery at a future time specified in the
     * request. The scheduledAt field in the request must be set to a future time.
     * </p>
     * <p>
     * Returns a response object with PENDING status and a notification ID that can be
     * used to track or cancel the scheduled notification.
     * </p>
     * 
     * @param request the notification request containing recipient, content, and schedule details
     * @return a response object with PENDING status and notification ID
     * @throws IllegalArgumentException if the request is invalid or scheduledAt is not in the future
     */
    NotificationResponse scheduleNotification(NotificationRequest request);

    /**
     * Gets the current status of a notification.
     * <p>
     * This method retrieves the latest status information for a previously sent or
     * scheduled notification. It includes delivery status, timestamps, and any
     * error messages if applicable.
     * </p>
     * 
     * @param notificationId the unique identifier of the notification
     * @return a response object with the current status information
     * @throws IllegalArgumentException if the notification ID is invalid
     */
    NotificationResponse getNotificationStatus(String notificationId);

    /**
     * Cancels a scheduled notification that has not yet been sent.
     * <p>
     * This method attempts to cancel a scheduled notification. If the notification
     * has already been sent or does not exist, it returns false. Otherwise, it
     * cancels the scheduled delivery and returns true.
     * </p>
     * 
     * @param notificationId the unique identifier of the scheduled notification
     * @return true if the notification was successfully canceled, false otherwise
     * @throws IllegalArgumentException if the notification ID is invalid
     */
    boolean cancelNotification(String notificationId);

    /**
     * Gets notification history for a specific recipient.
     * <p>
     * This method retrieves a list of all notifications sent to the specified recipient,
     * ordered by timestamp (most recent first). The list includes status information
     * and tracking details for each notification.
     * </p>
     * <p>
     * This method may implement pagination if the result set is large.
     * </p>
     * 
     * @param recipientId the unique identifier of the recipient
     * @return a list of notification responses representing the notification history
     * @throws IllegalArgumentException if the recipient ID is invalid
     */
    List<NotificationResponse> getNotificationHistory(String recipientId);
    
    /**
     * Validates a notification request before processing.
     * <p>
     * This method checks if a notification request contains all the required information
     * for the specified channel and performs any necessary validation.
     * </p>
     * 
     * @param request the notification request to validate
     * @return true if the request is valid, false otherwise
     */
    default boolean validateRequest(NotificationRequest request) {
        if (request == null) {
            return false;
        }
        
        // Check for required fields based on different validation criteria
        boolean hasRecipientInfo = request.getRecipientId() != null || request.getRecipientAddress() != null;
        boolean hasChannel = request.getChannel() != null;
        boolean hasContent = request.hasTemplate() || (request.getContent() != null && !request.getContent().isEmpty());
        
        // For scheduled notifications, ensure scheduledAt is in the future
        if (request.getScheduledAt() != null && !request.isImmediate()) {
            // Additional scheduled notification validation logic could be added here
        }
        
        // TODO: Add channel-specific validation (e.g., email address format for EMAIL channel)
        
        return hasRecipientInfo && hasChannel && hasContent;
    }
}
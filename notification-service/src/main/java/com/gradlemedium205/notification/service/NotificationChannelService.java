package com.gradlemedium205.notification.service;

import com.gradlemedium205.notification.dto.NotificationRequest;
import com.gradlemedium205.notification.enums.NotificationChannel;

/**
 * Service interface for managing notification channels and delivery mechanisms.
 * Implementations of this interface provide functionality specific to different 
 * notification channels (EMAIL, SMS, PUSH).
 * 
 * Each implementation is responsible for:
 * 1. Handling the validation of recipient addresses
 * 2. Channel-specific message formatting
 * 3. Delivery of notifications through the specific channel
 * 4. Monitoring channel availability and performance
 */
public interface NotificationChannelService {
    
    /**
     * Send notification through a specific channel.
     * 
     * @param request The notification request containing recipient, content, and delivery preferences
     * @return true if notification was successfully sent, false otherwise
     * @throws com.gradlemedium205.notification.exception.NotificationDeliveryException if delivery fails
     */
    boolean sendNotification(NotificationRequest request);
    
    /**
     * Validate if the recipient address is properly formatted for the channel.
     * For example:
     * - Email addresses must contain @ and proper domain
     * - Phone numbers must have correct format for SMS
     * - Push notification tokens must have valid structure
     * 
     * @param recipientAddress The address to validate (email, phone number, device token)
     * @return true if the address is valid for the channel, false otherwise
     */
    boolean validateRecipient(String recipientAddress);
    
    /**
     * Get the notification channel that this service implementation supports.
     * This method allows the notification service to route requests to
     * the appropriate channel service implementation.
     * 
     * @return The notification channel supported by this service
     */
    NotificationChannel getSupportedChannel();
    
    /**
     * Check if the notification channel is currently available and operational.
     * This can be used to check external service availability or API status.
     * 
     * @return true if the channel is available for sending notifications, false otherwise
     * 
     * @implNote Implementations should consider connection timeouts, 
     *           service quotas and rate limits when determining availability
     */
    boolean isChannelAvailable();
    
    // TODO: Add method for handling delivery status callbacks from external services
    
    // FIXME: Consider adding retry mechanisms for failed notifications
}
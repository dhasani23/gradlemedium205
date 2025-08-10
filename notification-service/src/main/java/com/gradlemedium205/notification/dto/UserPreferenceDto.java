package com.gradlemedium205.notification.dto;

import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;

/**
 * Data Transfer Object for user notification preferences.
 * This class represents the user's preferences for receiving various types of notifications
 * through different channels, including settings for frequency and quiet hours.
 *
 * @since 1.0
 */
public class UserPreferenceDto {

    /**
     * Unique identifier of the user
     */
    private String userId;
    
    /**
     * Type of notification (ORDER_CONFIRMATION, SHIPPING_UPDATE, PROMOTIONAL, SYSTEM_ALERT)
     */
    private NotificationType type;
    
    /**
     * Preferred channel for notification delivery (EMAIL, SMS, PUSH)
     */
    private NotificationChannel channel;
    
    /**
     * Flag indicating whether notifications of this type and channel are enabled for the user
     */
    private boolean isEnabled;
    
    /**
     * Frequency preference for notifications (e.g., "IMMEDIATE", "DAILY", "WEEKLY")
     */
    private String frequency;
    
    /**
     * Start time for quiet hours in HH:mm format when notifications should not be sent
     */
    private String quietHoursStart;
    
    /**
     * End time for quiet hours in HH:mm format when notifications can resume
     */
    private String quietHoursEnd;
    
    /**
     * Default constructor
     */
    public UserPreferenceDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param userId User identifier
     * @param type Notification type
     * @param channel Notification channel
     * @param isEnabled Whether notifications are enabled
     * @param frequency Frequency of notifications
     * @param quietHoursStart Start of quiet hours (HH:mm)
     * @param quietHoursEnd End of quiet hours (HH:mm)
     */
    public UserPreferenceDto(String userId, NotificationType type, NotificationChannel channel, 
                            boolean isEnabled, String frequency, String quietHoursStart, 
                            String quietHoursEnd) {
        this.userId = userId;
        this.type = type;
        this.channel = channel;
        this.isEnabled = isEnabled;
        this.frequency = frequency;
        this.quietHoursStart = quietHoursStart;
        this.quietHoursEnd = quietHoursEnd;
    }

    /**
     * Get the user ID
     * 
     * @return The user ID
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Set the user ID
     * 
     * @param userId The user ID to set
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Get the notification type
     * 
     * @return The notification type
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Set the notification type
     * 
     * @param type The notification type to set
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Get the notification channel
     * 
     * @return The notification channel
     */
    public NotificationChannel getChannel() {
        return channel;
    }

    /**
     * Set the notification channel
     * 
     * @param channel The notification channel to set
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    /**
     * Check if notifications are enabled
     * 
     * @return true if notifications are enabled, false otherwise
     */
    public boolean isEnabled() {
        return isEnabled;
    }

    /**
     * Set notification enabled status
     * 
     * @param enabled The enabled status to set
     */
    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
    }

    /**
     * Get the notification frequency preference
     * 
     * @return The frequency preference
     */
    public String getFrequency() {
        return frequency;
    }

    /**
     * Set the notification frequency preference
     * 
     * @param frequency The frequency preference to set
     */
    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    /**
     * Get the quiet hours start time
     * 
     * @return The quiet hours start time in HH:mm format
     */
    public String getQuietHoursStart() {
        return quietHoursStart;
    }

    /**
     * Set the quiet hours start time
     * 
     * @param quietHoursStart The quiet hours start time in HH:mm format
     */
    public void setQuietHoursStart(String quietHoursStart) {
        // TODO: Add validation for time format (HH:mm)
        this.quietHoursStart = quietHoursStart;
    }

    /**
     * Get the quiet hours end time
     * 
     * @return The quiet hours end time in HH:mm format
     */
    public String getQuietHoursEnd() {
        return quietHoursEnd;
    }

    /**
     * Set the quiet hours end time
     * 
     * @param quietHoursEnd The quiet hours end time in HH:mm format
     */
    public void setQuietHoursEnd(String quietHoursEnd) {
        // TODO: Add validation for time format (HH:mm)
        this.quietHoursEnd = quietHoursEnd;
    }

    @Override
    public String toString() {
        return "UserPreferenceDto{" +
                "userId='" + userId + '\'' +
                ", type=" + type +
                ", channel=" + channel +
                ", isEnabled=" + isEnabled +
                ", frequency='" + frequency + '\'' +
                ", quietHoursStart='" + quietHoursStart + '\'' +
                ", quietHoursEnd='" + quietHoursEnd + '\'' +
                '}';
    }
    
    /**
     * Validates if quiet hours are properly set
     * 
     * @return true if quiet hours configuration is valid
     */
    public boolean validateQuietHours() {
        // FIXME: Implement proper validation for quiet hours format and range
        if (quietHoursStart != null && quietHoursEnd != null) {
            // Basic validation that both start and end are present
            return true;
        }
        return false;
    }
}
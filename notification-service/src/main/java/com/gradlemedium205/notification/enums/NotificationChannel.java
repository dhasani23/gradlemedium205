package com.gradlemedium205.notification.enums;

/**
 * Enumeration defining different notification channels supported by the notification service.
 * 
 * This enum is used throughout the notification service to identify and process
 * various communication channels for delivering notifications to users.
 * 
 * @since 1.0.0
 */
public enum NotificationChannel {
    
    /**
     * Email notification channel.
     * Used for delivering notifications via email to users.
     */
    EMAIL,
    
    /**
     * SMS notification channel.
     * Used for delivering notifications via text messages to users' mobile devices.
     */
    SMS,
    
    /**
     * Push notification channel.
     * Used for delivering notifications via mobile application push notifications.
     */
    PUSH;
    
    /**
     * Checks if the channel is suitable for long-form content.
     * 
     * @return true if the channel supports long-form content, false otherwise
     */
    public boolean supportsLongContent() {
        // Email supports long-form content, while SMS and PUSH typically have size limitations
        return this == EMAIL;
    }
    
    /**
     * Returns the typical character limit for this notification channel.
     * 
     * @return the recommended maximum character count for messages on this channel
     */
    public int getCharacterLimit() {
        switch (this) {
            case EMAIL:
                // Email has no practical character limit for our purposes
                return Integer.MAX_VALUE;
            case SMS:
                // Standard SMS character limit
                return 160;
            case PUSH:
                // Conservative limit for push notifications across platforms
                return 240;
            default:
                // FIXME: Handle any future enum values that might be added
                return 100;
        }
    }
    
    /**
     * Determines if the notification channel requires additional authentication.
     * 
     * @return true if the channel typically needs additional authentication steps
     */
    public boolean requiresAuthentication() {
        // TODO: Implement proper authentication requirements based on security policies
        return this == EMAIL;
    }
}
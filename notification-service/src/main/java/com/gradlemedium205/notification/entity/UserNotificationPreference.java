package com.gradlemedium205.notification.entity;

import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import com.gradlemedium205.common.entity.BaseEntity;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;

/**
 * Entity representing user preferences for different notification types and channels.
 * 
 * This entity stores information about how users want to receive different types
 * of notifications, including their preferred channels, frequency settings,
 * and quiet hours preferences.
 * 
 * @since 1.0
 */
@Entity
@Table(name = "user_notification_preferences")
public class UserNotificationPreference extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    @NotNull
    private String userId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false)
    @NotNull
    private NotificationType type;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_channel", nullable = false)
    @NotNull
    private NotificationChannel channel;
    
    @Column(name = "is_enabled", nullable = false)
    private boolean isEnabled = true;
    
    @Column(name = "frequency", length = 20)
    private String frequency;
    
    @Column(name = "quiet_hours_start")
    private LocalTime quietHoursStart;
    
    @Column(name = "quiet_hours_end")
    private LocalTime quietHoursEnd;
    
    /**
     * Default constructor required by JPA
     */
    public UserNotificationPreference() {
        // Required by JPA
    }
    
    /**
     * Constructor with required fields
     * 
     * @param userId User identifier
     * @param type Notification type
     * @param channel Notification channel
     */
    public UserNotificationPreference(String userId, NotificationType type, NotificationChannel channel) {
        this.userId = userId;
        this.type = type;
        this.channel = channel;
        this.isEnabled = true;
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param userId User identifier
     * @param type Notification type
     * @param channel Notification channel
     * @param isEnabled Whether notifications are enabled
     * @param frequency Frequency of notifications (IMMEDIATE, DAILY, WEEKLY)
     * @param quietHoursStart Start time of quiet hours
     * @param quietHoursEnd End time of quiet hours
     */
    public UserNotificationPreference(String userId, NotificationType type, NotificationChannel channel,
            boolean isEnabled, String frequency, LocalTime quietHoursStart, LocalTime quietHoursEnd) {
        this.userId = userId;
        this.type = type;
        this.channel = channel;
        this.isEnabled = isEnabled;
        this.frequency = frequency;
        this.quietHoursStart = quietHoursStart;
        this.quietHoursEnd = quietHoursEnd;
    }

    /**
     * Gets the user ID
     * 
     * @return The user ID
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Sets the user ID
     * 
     * @param userId The user ID to set
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Gets the notification type
     * 
     * @return The notification type
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Sets the notification type
     * 
     * @param type The notification type to set
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Gets the notification channel
     * 
     * @return The notification channel
     */
    public NotificationChannel getChannel() {
        return channel;
    }

    /**
     * Sets the notification channel
     * 
     * @param channel The notification channel to set
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    /**
     * Checks if notifications are enabled for this type and channel
     * 
     * @return True if notifications are enabled, false otherwise
     */
    public boolean isEnabled() {
        return isEnabled;
    }

    /**
     * Sets the enabled status for notifications
     * 
     * @param enabled The enabled status to set
     */
    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
    }

    /**
     * Gets the notification frequency
     * 
     * @return The notification frequency (IMMEDIATE, DAILY, WEEKLY)
     */
    public String getFrequency() {
        return frequency;
    }

    /**
     * Sets the notification frequency
     * 
     * @param frequency The notification frequency to set
     */
    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    /**
     * Gets the start time for quiet hours
     * 
     * @return The quiet hours start time
     */
    public LocalTime getQuietHoursStart() {
        return quietHoursStart;
    }

    /**
     * Sets the start time for quiet hours
     * 
     * @param quietHoursStart The quiet hours start time to set
     */
    public void setQuietHoursStart(LocalTime quietHoursStart) {
        this.quietHoursStart = quietHoursStart;
    }

    /**
     * Gets the end time for quiet hours
     * 
     * @return The quiet hours end time
     */
    public LocalTime getQuietHoursEnd() {
        return quietHoursEnd;
    }

    /**
     * Sets the end time for quiet hours
     * 
     * @param quietHoursEnd The quiet hours end time to set
     */
    public void setQuietHoursEnd(LocalTime quietHoursEnd) {
        this.quietHoursEnd = quietHoursEnd;
    }
    
    /**
     * Determines if the current time is within the user's defined quiet hours.
     * During quiet hours, non-critical notifications may be delayed.
     * 
     * @param currentTime The time to check
     * @return True if the given time is within quiet hours, false otherwise
     */
    public boolean isWithinQuietHours(LocalTime currentTime) {
        // If quiet hours aren't set, return false
        if (quietHoursStart == null || quietHoursEnd == null) {
            return false;
        }
        
        // Handle case where quiet hours span midnight
        if (quietHoursStart.isAfter(quietHoursEnd)) {
            return currentTime.isAfter(quietHoursStart) || currentTime.isBefore(quietHoursEnd);
        } 
        
        // Normal case - quietHoursStart before quietHoursEnd
        return currentTime.isAfter(quietHoursStart) && currentTime.isBefore(quietHoursEnd);
    }
    
    /**
     * Checks if this preference allows immediate notification delivery.
     * 
     * @return True if notifications can be delivered immediately, false if they should be batched
     */
    public boolean isImmediateDelivery() {
        // TODO: Implement proper frequency handling for batched notifications
        return frequency == null || "IMMEDIATE".equalsIgnoreCase(frequency);
    }

    @Override
    public String toString() {
        return "UserNotificationPreference [userId=" + userId + ", type=" + type + ", channel=" + channel
                + ", isEnabled=" + isEnabled + ", frequency=" + frequency + "]";
    }
}
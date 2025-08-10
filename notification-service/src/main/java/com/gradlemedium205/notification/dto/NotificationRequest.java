package com.gradlemedium205.notification.dto;

import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object for notification requests.
 * 
 * This class encapsulates all the information required to send a notification
 * to a recipient through the notification system. It includes details about
 * the recipient, the content of the notification, delivery preferences, and
 * scheduling information.
 * 
 * @since 1.0.0
 */
public class NotificationRequest {
    
    /**
     * ID of the notification recipient.
     * This is typically a user ID in the system.
     */
    private String recipientId;
    
    /**
     * Recipient address used for delivery.
     * This could be an email address, phone number, or device token,
     * depending on the notification channel.
     */
    private String recipientAddress;
    
    /**
     * Preferred notification channel for delivery.
     * @see NotificationChannel
     */
    private NotificationChannel channel;
    
    /**
     * Type of notification being sent.
     * @see NotificationType
     */
    private NotificationType type;
    
    /**
     * Subject or title of the notification.
     * Primarily used for email notifications, but can be used as a title for other channels.
     */
    private String subject;
    
    /**
     * Main content of the notification.
     * For email, this is the message body. For SMS/push, this is the notification message.
     */
    private String content;
    
    /**
     * Template ID to use for formatting the notification.
     * If provided, the system will use this template instead of the raw content.
     */
    private String templateId;
    
    /**
     * Variables to substitute in the notification template.
     * These key-value pairs will replace placeholders in the template.
     */
    private Map<String, Object> templateVariables = new HashMap<>();
    
    /**
     * Priority level of the notification.
     * Higher values indicate higher priority.
     * Typical values range from 0 (low) to 5 (critical).
     */
    private Integer priority;
    
    /**
     * When to send the notification.
     * If null or in the past, the notification is sent immediately.
     * If in the future, the notification is scheduled for delivery at that time.
     */
    private LocalDateTime scheduledAt;
    
    /**
     * Default constructor.
     */
    public NotificationRequest() {
        // Default constructor
    }
    
    /**
     * Returns the recipient ID.
     * 
     * @return The ID of the notification recipient
     */
    public String getRecipientId() {
        return recipientId;
    }
    
    /**
     * Sets the recipient ID.
     * 
     * @param recipientId The ID of the notification recipient
     */
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }
    
    /**
     * Returns the notification channel.
     * 
     * @return The preferred notification channel
     */
    public NotificationChannel getChannel() {
        return channel;
    }
    
    /**
     * Sets the notification channel.
     * 
     * @param channel The preferred notification channel
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }
    
    /**
     * Returns the recipient address.
     * 
     * @return The address used for delivery (email, phone, device token)
     */
    public String getRecipientAddress() {
        return recipientAddress;
    }
    
    /**
     * Sets the recipient address.
     * 
     * @param recipientAddress The address used for delivery
     */
    public void setRecipientAddress(String recipientAddress) {
        this.recipientAddress = recipientAddress;
    }
    
    /**
     * Returns the notification type.
     * 
     * @return The type of notification
     */
    public NotificationType getType() {
        return type;
    }
    
    /**
     * Sets the notification type.
     * 
     * @param type The type of notification
     */
    public void setType(NotificationType type) {
        this.type = type;
    }
    
    /**
     * Returns the notification subject.
     * 
     * @return The subject of the notification
     */
    public String getSubject() {
        return subject;
    }
    
    /**
     * Sets the notification subject.
     * 
     * @param subject The subject of the notification
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    /**
     * Returns the notification content.
     * 
     * @return The content of the notification
     */
    public String getContent() {
        return content;
    }
    
    /**
     * Sets the notification content.
     * 
     * @param content The content of the notification
     */
    public void setContent(String content) {
        this.content = content;
    }
    
    /**
     * Returns the template ID.
     * 
     * @return The ID of the template to use
     */
    public String getTemplateId() {
        return templateId;
    }
    
    /**
     * Sets the template ID.
     * 
     * @param templateId The ID of the template to use
     */
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }
    
    /**
     * Returns the template variables.
     * 
     * @return The variables to substitute in the template
     */
    public Map<String, Object> getTemplateVariables() {
        return templateVariables;
    }
    
    /**
     * Sets the template variables.
     * 
     * @param templateVariables The variables to substitute in the template
     */
    public void setTemplateVariables(Map<String, Object> templateVariables) {
        this.templateVariables = templateVariables;
    }
    
    /**
     * Returns the priority level.
     * 
     * @return The priority of the notification
     */
    public Integer getPriority() {
        return priority;
    }
    
    /**
     * Sets the priority level.
     * 
     * @param priority The priority of the notification
     */
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    /**
     * Returns the scheduled delivery time.
     * 
     * @return When to send the notification
     */
    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }
    
    /**
     * Sets the scheduled delivery time.
     * 
     * @param scheduledAt When to send the notification
     */
    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
    
    /**
     * Checks if this notification request contains a template.
     *
     * @return true if a template ID is specified, false otherwise
     */
    public boolean hasTemplate() {
        return templateId != null && !templateId.isEmpty();
    }
    
    /**
     * Checks if the notification should be sent immediately.
     *
     * @return true if the notification should be sent now, false if scheduled
     */
    public boolean isImmediate() {
        // If scheduledAt is null or in the past, send immediately
        return scheduledAt == null || scheduledAt.isBefore(LocalDateTime.now());
    }
    
    /**
     * Validates that the request contains the minimum required information.
     * 
     * @return true if the request contains all required fields
     */
    public boolean isValid() {
        // TODO: Implement more sophisticated validation based on channel type
        boolean hasRecipient = recipientId != null || recipientAddress != null;
        boolean hasContent = hasTemplate() || (content != null && !content.isEmpty());
        boolean hasChannel = channel != null;
        
        return hasRecipient && hasContent && hasChannel;
    }
    
    /**
     * Returns a string representation of this notification request.
     * 
     * @return A string representation of this object
     */
    @Override
    public String toString() {
        return "NotificationRequest{" +
                "recipientId='" + recipientId + '\'' +
                ", recipientAddress='" + recipientAddress + '\'' +
                ", channel=" + channel +
                ", type=" + type +
                ", subject='" + subject + '\'' +
                ", hasContent=" + (content != null) +
                ", templateId='" + templateId + '\'' +
                ", hasTemplateVariables=" + (templateVariables != null && !templateVariables.isEmpty()) +
                ", priority=" + priority +
                ", scheduledAt=" + scheduledAt +
                '}';
    }
}
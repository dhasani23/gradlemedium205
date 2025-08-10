package com.gradlemedium205.notification.dto;

import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;

/**
 * Data Transfer Object (DTO) for creating or updating notification templates.
 * This class encapsulates all the necessary information needed to define 
 * a notification template within the system.
 *
 * @since 1.0.0
 */
public class TemplateRequest {

    /**
     * Unique identifier for the template.
     * For updates, this should match an existing template ID.
     * For new templates, this may be null and will be generated.
     */
    private String templateId;
    
    /**
     * Human-readable name of the template.
     * This should be descriptive and indicate the template's purpose.
     */
    private String name;
    
    /**
     * Type of notification this template is used for.
     * @see NotificationType
     */
    private NotificationType type;
    
    /**
     * Target notification channel for this template.
     * Different channels may require different template formats.
     * @see NotificationChannel
     */
    private NotificationChannel channel;
    
    /**
     * Subject template with placeholders.
     * For email notifications, this will be used as the email subject.
     * For other channels, this might be used as a title or headline.
     */
    private String subject;
    
    /**
     * Content template with placeholders.
     * Contains the main body of the notification message with variables 
     * that will be replaced with actual values when sending.
     */
    private String content;
    
    /**
     * Flag indicating whether the template is active.
     * Inactive templates are stored but not available for use in notifications.
     */
    private boolean isActive;
    
    /**
     * Default constructor required for deserialization.
     */
    public TemplateRequest() {
        // Default constructor
    }
    
    /**
     * Constructs a template request with required fields.
     * 
     * @param name The name of the template
     * @param type The notification type
     * @param channel The notification channel
     * @param subject The subject template
     * @param content The content template
     */
    public TemplateRequest(String name, NotificationType type, NotificationChannel channel, 
                          String subject, String content) {
        this.name = name;
        this.type = type;
        this.channel = channel;
        this.subject = subject;
        this.content = content;
        this.isActive = true; // Default to active
    }
    
    /**
     * Gets the template ID.
     * 
     * @return the template's unique identifier
     */
    public String getTemplateId() {
        return templateId;
    }
    
    /**
     * Sets the template ID.
     * 
     * @param templateId the template's unique identifier
     */
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }
    
    /**
     * Gets the template name.
     * 
     * @return the human-readable name of the template
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the template name.
     * 
     * @param name the human-readable name of the template
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets the notification type.
     * 
     * @return the type of notification
     */
    public NotificationType getType() {
        return type;
    }
    
    /**
     * Sets the notification type.
     * 
     * @param type the type of notification
     */
    public void setType(NotificationType type) {
        this.type = type;
    }
    
    /**
     * Gets the notification channel.
     * 
     * @return the target notification channel
     */
    public NotificationChannel getChannel() {
        return channel;
    }
    
    /**
     * Sets the notification channel.
     * 
     * @param channel the target notification channel
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
        
        // TODO: Validate that the template content is appropriate for the selected channel
        // For example, SMS templates should be shorter than email templates
    }
    
    /**
     * Gets the subject template.
     * 
     * @return the subject template with placeholders
     */
    public String getSubject() {
        return subject;
    }
    
    /**
     * Sets the subject template.
     * 
     * @param subject the subject template with placeholders
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    /**
     * Gets the content template.
     * 
     * @return the content template with placeholders
     */
    public String getContent() {
        return content;
    }
    
    /**
     * Sets the content template.
     * 
     * @param content the content template with placeholders
     */
    public void setContent(String content) {
        this.content = content;
        
        // FIXME: Need to implement validation for content size based on channel
        // Currently no size validation is performed which could lead to truncation
    }
    
    /**
     * Checks if the template is active.
     * 
     * @return true if the template is active, false otherwise
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Sets the active status of the template.
     * 
     * @param isActive true to activate the template, false to deactivate
     */
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }
    
    /**
     * Validates that the template request contains all necessary information
     * and that the content is appropriate for the selected channel.
     * 
     * @return true if the template request is valid, false otherwise
     */
    public boolean isValid() {
        // Basic validation
        if (name == null || name.trim().isEmpty() ||
            type == null || channel == null || 
            content == null || content.trim().isEmpty()) {
            return false;
        }
        
        // Channel-specific validation
        if (channel == NotificationChannel.SMS && 
            content.length() > channel.getCharacterLimit()) {
            // Content too long for SMS
            return false;
        }
        
        return true;
    }
    
    @Override
    public String toString() {
        return "TemplateRequest{" +
                "templateId='" + templateId + '\'' +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", channel=" + channel +
                ", subject='" + (subject != null ? subject.substring(0, Math.min(subject.length(), 20)) + "..." : null) + '\'' +
                ", contentLength=" + (content != null ? content.length() : 0) +
                ", isActive=" + isActive +
                '}';
    }
}
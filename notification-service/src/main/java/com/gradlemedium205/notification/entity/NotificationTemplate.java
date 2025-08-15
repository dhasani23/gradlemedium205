package com.gradlemedium205.notification.entity;

import com.gradlemedium205.common.entity.BaseEntity;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Entity representing notification templates for different types and channels.
 * 
 * Notification templates provide standardized content structures for various
 * notification types across different communication channels. Templates support
 * placeholders that can be substituted with actual values when sending notifications.
 * 
 * Templates are version-controlled and can be activated or deactivated as needed.
 */
@Entity
@Table(name = "notification_templates")
public class NotificationTemplate extends BaseEntity {

    @NotBlank
    @Column(name = "template_id", unique = true, nullable = false)
    private String templateId;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private NotificationChannel channel;

    @Size(max = 255)
    @Column(name = "subject")
    private String subject;

    @NotBlank
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @NotNull
    @Column(name = "version", nullable = false)
    private Long version = 1L;

    /**
     * Default constructor required by JPA.
     */
    public NotificationTemplate() {
        // Required by JPA
    }

    /**
     * Constructs a notification template with essential fields.
     *
     * @param templateId Unique identifier for the template
     * @param name Human readable name of the template
     * @param type Type of notification this template supports
     * @param channel Channel this template is designed for
     * @param content Content template with placeholders
     */
    public NotificationTemplate(String templateId, String name, NotificationType type, 
                               NotificationChannel channel, String content) {
        this.templateId = templateId;
        this.name = name;
        this.type = type;
        this.channel = channel;
        this.content = content;
        
        // Email templates typically require a subject
        if (channel == NotificationChannel.EMAIL) {
            // TODO: Enforce subject requirement for email templates
        }
    }

    /**
     * Get the unique identifier for the template.
     *
     * @return the template ID
     */
    public String getTemplateId() {
        return templateId;
    }

    /**
     * Set the unique identifier for the template.
     *
     * @param templateId the template ID to set
     */
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    /**
     * Get the human readable name of the template.
     *
     * @return the template name
     */
    public String getName() {
        return name;
    }

    /**
     * Set the human readable name of the template.
     *
     * @param name the template name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get the notification type this template supports.
     *
     * @return the notification type
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Set the notification type this template supports.
     *
     * @param type the notification type to set
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Get the notification channel this template is designed for.
     *
     * @return the notification channel
     */
    public NotificationChannel getChannel() {
        return channel;
    }

    /**
     * Set the notification channel this template is designed for.
     *
     * @param channel the notification channel to set
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
        
        // FIXME: Need to validate subject when channel is changed to EMAIL
        if (channel == NotificationChannel.EMAIL && (subject == null || subject.isEmpty())) {
            // Subject should be required for email templates
        }
    }

    /**
     * Get the subject template with placeholders.
     * Primarily used for email notifications.
     *
     * @return the subject template
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Set the subject template with placeholders.
     * Primarily used for email notifications.
     *
     * @param subject the subject template to set
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Get the content template with placeholders.
     *
     * @return the content template
     */
    public String getContent() {
        return content;
    }

    /**
     * Set the content template with placeholders.
     *
     * @param content the content template to set
     */
    public void setContent(String content) {
        this.content = content;
        
        // TODO: Implement validation for content size based on channel restrictions
        if (channel != null && content != null && 
            content.length() > channel.getCharacterLimit() && 
            !channel.supportsLongContent()) {
            // Content exceeds channel limit
        }
    }

    /**
     * Check if the template is active.
     *
     * @return true if the template is active, false otherwise
     */
    public boolean isActive() {
        return isActive;
    }

    /**
     * Set the active status of the template.
     *
     * @param active the active status to set
     */
    public void setActive(boolean active) {
        this.isActive = active;
    }

    /**
     * Get the version number of the template.
     *
     * @return the version number
     */
    @Override
    public Long getVersion() {
        return version;
    }

    /**
     * Set the version number of the template.
     *
     * @param version the version number to set
     */
    public void setVersion(Long version) {
        this.version = version;
    }

    /**
     * Creates a new version of this template.
     * Increments version number and keeps the same templateId.
     *
     * @return a new instance of NotificationTemplate with incremented version
     */
    public NotificationTemplate createNewVersion() {
        NotificationTemplate newVersion = new NotificationTemplate();
        newVersion.setTemplateId(this.templateId);
        newVersion.setName(this.name);
        newVersion.setType(this.type);
        newVersion.setChannel(this.channel);
        newVersion.setSubject(this.subject);
        newVersion.setContent(this.content);
        newVersion.setActive(true);
        newVersion.setVersion(this.version + 1);
        
        // Current version should be deactivated when a new version is created
        this.setActive(false);
        
        return newVersion;
    }

    /**
     * Validates that the template content is compatible with its notification channel.
     * 
     * @return true if the template is valid, false otherwise
     */
    public boolean validateTemplateForChannel() {
        if (channel == null || content == null) {
            return false;
        }
        
        // For email channel, subject should be present
        if (channel == NotificationChannel.EMAIL && (subject == null || subject.trim().isEmpty())) {
            return false;
        }
        
        // Check content length against channel limitations
        if (!channel.supportsLongContent() && content.length() > channel.getCharacterLimit()) {
            return false;
        }
        
        // TODO: Implement more sophisticated template validation
        return true;
    }

    @Override
    public String toString() {
        return "NotificationTemplate{" +
                "templateId='" + templateId + '\'' +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", channel=" + channel +
                ", version=" + version +
                ", isActive=" + isActive +
                ", id=" + getId() +
                '}';
    }
}
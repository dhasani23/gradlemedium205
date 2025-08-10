package com.gradlemedium205.awsintegration.dto;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Data transfer object for notifications being sent through SNS service.
 * This class represents a notification with its content and metadata that can be
 * published to an AWS SNS topic or endpoint.
 *
 * @author gradlemedium205
 */
public class NotificationDto {

    /**
     * Unique identifier for the notification
     */
    private String id;
    
    /**
     * Subject of the notification
     */
    private String subject;
    
    /**
     * Message content of the notification
     */
    private String message;
    
    /**
     * ARN of the SNS topic or endpoint
     */
    private String targetArn;
    
    /**
     * Timestamp when the notification was created
     */
    private Long timestamp;
    
    /**
     * Additional attributes for the notification
     */
    private Map<String, String> messageAttributes;

    /**
     * Default constructor.
     * Initializes a new notification with a random UUID and current timestamp.
     */
    public NotificationDto() {
        this.id = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
        this.messageAttributes = new HashMap<>();
    }

    /**
     * Constructor with subject, message, and target ARN.
     * 
     * @param subject The subject of the notification
     * @param message The message content of the notification
     * @param targetArn The ARN of the SNS topic or endpoint
     */
    public NotificationDto(String subject, String message, String targetArn) {
        this();
        this.subject = subject;
        this.message = message;
        this.targetArn = targetArn;
    }

    /**
     * Get the notification ID.
     * 
     * @return The notification ID
     */
    public String getId() {
        return id;
    }

    /**
     * Set the notification ID.
     * 
     * @param id The notification ID to set
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Get the notification subject.
     * 
     * @return The notification subject
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Set the notification subject.
     * 
     * @param subject The notification subject to set
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Get the notification message.
     * 
     * @return The notification message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Set the notification message.
     * 
     * @param message The notification message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Get the target ARN.
     * 
     * @return The target ARN
     */
    public String getTargetArn() {
        return targetArn;
    }

    /**
     * Set the target ARN.
     * 
     * @param targetArn The target ARN to set
     */
    public void setTargetArn(String targetArn) {
        this.targetArn = targetArn;
    }

    /**
     * Get the notification timestamp.
     * 
     * @return The notification timestamp
     */
    public Long getTimestamp() {
        return timestamp;
    }

    /**
     * Set the notification timestamp.
     * 
     * @param timestamp The notification timestamp to set
     */
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Get the message attributes.
     * 
     * @return The message attributes
     */
    public Map<String, String> getMessageAttributes() {
        return messageAttributes;
    }

    /**
     * Set the message attributes.
     * 
     * @param messageAttributes The message attributes to set
     */
    public void setMessageAttributes(Map<String, String> messageAttributes) {
        this.messageAttributes = messageAttributes;
    }
    
    /**
     * Add a single attribute to the message attributes map.
     * 
     * @param key The attribute key
     * @param value The attribute value
     * @return The current NotificationDto instance for chaining
     */
    public NotificationDto addAttribute(String key, String value) {
        if (this.messageAttributes == null) {
            this.messageAttributes = new HashMap<>();
        }
        this.messageAttributes.put(key, value);
        return this;
    }
    
    /**
     * Validate that this notification has all required fields set.
     * 
     * @return true if the notification is valid, false otherwise
     */
    public boolean isValid() {
        return subject != null && !subject.isEmpty() 
            && message != null && !message.isEmpty()
            && targetArn != null && !targetArn.isEmpty();
    }
    
    /**
     * Creates a string representation of the notification.
     * 
     * @return A string representing this notification object
     */
    @Override
    public String toString() {
        return "NotificationDto{" +
                "id='" + id + '\'' +
                ", subject='" + subject + '\'' +
                ", message='" + message + '\'' +
                ", targetArn='" + targetArn + '\'' +
                ", timestamp=" + timestamp +
                ", messageAttributes=" + messageAttributes +
                '}';
    }
}
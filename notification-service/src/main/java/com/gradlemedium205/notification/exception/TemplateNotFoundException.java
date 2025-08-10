package com.gradlemedium205.notification.exception;

import com.gradlemedium205.common.constants.ErrorCodes;

/**
 * Exception thrown when a notification template is not found in the system.
 * 
 * This exception is specifically used when the system attempts to retrieve or use
 * a notification template that doesn't exist in the database or template store.
 * It extends NotificationException to provide consistent error handling within
 * the notification service domain.
 */
public class TemplateNotFoundException extends NotificationException {
    
    private final String templateId;
    
    /**
     * Constructor with template ID.
     * 
     * @param templateId The ID of the template that was not found
     */
    public TemplateNotFoundException(String templateId) {
        super(ErrorCodes.RESOURCE_NOT_FOUND, String.format("Notification template with ID '%s' not found", templateId));
        this.templateId = templateId;
        
        // Set a more specific user-friendly message
        setUserMessage(String.format("The requested notification template could not be found"));
    }
    
    /**
     * Constructor with template ID and cause.
     * 
     * @param templateId The ID of the template that was not found
     * @param cause The underlying exception that caused this template not found exception
     */
    public TemplateNotFoundException(String templateId, Throwable cause) {
        super(ErrorCodes.RESOURCE_NOT_FOUND, String.format("Notification template with ID '%s' not found", templateId), cause);
        this.templateId = templateId;
        
        // Set a more specific user-friendly message
        setUserMessage(String.format("The requested notification template could not be found"));
    }
    
    /**
     * Gets the ID of the template that was not found.
     * 
     * @return The template ID
     */
    public String getTemplateId() {
        return templateId;
    }
    
    // TODO: Consider adding methods to provide additional context about the missing template
    
    /**
     * Returns a detailed string representation of the exception including
     * template ID and other exception details.
     * 
     * @return A detailed string representation of the exception
     */
    @Override
    public String toString() {
        return super.toString() + " - Template ID: " + templateId;
    }
}
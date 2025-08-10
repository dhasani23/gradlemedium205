package com.gradlemedium205.notification.service.impl;

import com.gradlemedium205.awsintegration.service.SnsService;
import com.gradlemedium205.notification.dto.NotificationRequest;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.exception.NotificationDeliveryException;
import com.gradlemedium205.notification.service.NotificationChannelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Service implementation for email notification delivery.
 * 
 * This service handles sending notifications through the email channel using
 * AWS SNS service. It validates email addresses, formats messages appropriately
 * for email delivery, and handles the actual sending process.
 * 
 * @author gradlemedium205
 * @version 1.0.0
 */
@Service
public class EmailNotificationService implements NotificationChannelService {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationService.class);
    
    /**
     * Email validation pattern
     * Matches standard email format with username, @ symbol, and domain
     */
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    
    /**
     * AWS SNS service for email delivery
     */
    private final SnsService snsService;
    
    /**
     * Topic ARN for email notifications
     */
    private String emailTopicArn;

    /**
     * Constructs a new EmailNotificationService with the required dependencies.
     *
     * @param snsService The AWS SNS service for sending emails
     */
    @Autowired
    public EmailNotificationService(SnsService snsService) {
        this.snsService = snsService;
        // FIXME: This should be loaded from configuration or environment variables
        this.emailTopicArn = "arn:aws:sns:us-east-1:123456789012:email-notifications";
    }

    /**
     * Sends an email notification to the recipient specified in the request.
     * 
     * @param request The notification request containing recipient, content, and delivery preferences
     * @return true if notification was successfully sent, false otherwise
     * @throws NotificationDeliveryException if delivery fails
     */
    @Override
    public boolean sendNotification(NotificationRequest request) {
        logger.debug("Processing email notification request: {}", request);
        
        // Validate recipient address
        if (!validateRecipient(request.getRecipientAddress())) {
            logger.error("Invalid email address: {}", request.getRecipientAddress());
            throw new NotificationDeliveryException("Invalid email address format");
        }
        
        try {
            // Prepare email attributes
            Map<String, String> emailAttributes = new HashMap<>();
            emailAttributes.put("recipientAddress", request.getRecipientAddress());
            emailAttributes.put("subject", request.getSubject());
            
            // Add notification type as attribute if available
            if (request.getType() != null) {
                emailAttributes.put("notificationType", request.getType().name());
            }
            
            // Add user ID if available
            if (request.getRecipientId() != null) {
                emailAttributes.put("userId", request.getRecipientId());
            }
            
            // Determine the content to send
            String content;
            if (request.hasTemplate()) {
                // If using a template, the content would normally be processed by a template engine
                // TODO: Implement template processing with variables
                content = "TEMPLATE: " + request.getTemplateId() + " (template processing not implemented)";
                logger.debug("Using template ID: {}", request.getTemplateId());
            } else {
                content = request.getContent();
            }
            
            // Send email via SNS
            String messageId = snsService.sendEmailNotification(
                request.getRecipientAddress(),
                request.getSubject(),
                content,
                emailAttributes
            );
            
            logger.info("Email notification sent successfully to {}, message ID: {}", 
                    request.getRecipientAddress(), messageId);
            
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to send email notification", e);
            throw new NotificationDeliveryException("Email delivery failed: " + e.getMessage(), e);
        }
    }

    /**
     * Validates the format of an email address.
     * 
     * @param recipientAddress The email address to validate
     * @return true if the email address format is valid, false otherwise
     */
    @Override
    public boolean validateRecipient(String recipientAddress) {
        if (recipientAddress == null || recipientAddress.trim().isEmpty()) {
            return false;
        }
        
        return EMAIL_PATTERN.matcher(recipientAddress).matches();
    }

    /**
     * Returns the notification channel supported by this service.
     * 
     * @return The EMAIL notification channel
     */
    @Override
    public NotificationChannel getSupportedChannel() {
        return NotificationChannel.EMAIL;
    }

    /**
     * Checks if the email notification channel is available.
     * 
     * @return true if the email service is available, false otherwise
     */
    @Override
    public boolean isChannelAvailable() {
        try {
            // Perform a lightweight check to see if SNS is responsive
            // This could be improved by implementing a proper health check
            // TODO: Implement a more robust health check mechanism
            snsService.checkServiceAvailability();
            return true;
        } catch (Exception e) {
            logger.warn("Email notification channel is currently unavailable", e);
            return false;
        }
    }
    
    /**
     * Sets the SNS topic ARN for email notifications.
     * 
     * @param emailTopicArn The ARN of the SNS topic for email notifications
     */
    public void setEmailTopicArn(String emailTopicArn) {
        this.emailTopicArn = emailTopicArn;
    }
}
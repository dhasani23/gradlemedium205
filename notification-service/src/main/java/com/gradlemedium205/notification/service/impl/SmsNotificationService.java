package com.gradlemedium205.notification.service.impl;

import com.amazonaws.services.sns.model.MessageAttributeValue;
import com.gradlemedium205.awsintegration.dto.NotificationDto;
import com.gradlemedium205.awsintegration.service.SnsPublisher;
import com.gradlemedium205.notification.dto.NotificationRequest;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.exception.NotificationDeliveryException;
import com.gradlemedium205.notification.service.NotificationChannelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Service implementation for SMS notification delivery using AWS SNS.
 * This service handles sending SMS notifications through AWS SNS service
 * and provides validation for phone numbers.
 *
 * @author gradlemedium205
 */
@Service
public class SmsNotificationService implements NotificationChannelService {

    private static final Logger logger = LoggerFactory.getLogger(SmsNotificationService.class);
    
    /**
     * Pattern for validating phone numbers in E.164 format.
     * E.164 format: +[country code][subscriber number] e.g., +12065550100
     */
    private static final Pattern PHONE_NUMBER_PATTERN = Pattern.compile("^\\+[1-9]\\d{1,14}$");
    
    /**
     * AWS SNS service for SMS delivery
     */
    private final SnsPublisher snsService;
    
    /**
     * The SNS topic ARN used for SMS notifications
     */
    @Value("${aws.sns.sms.topic-arn:}")
    private String smsTopicArn;
    
    /**
     * Constructor with dependency injection.
     *
     * @param snsService AWS SNS service for SMS delivery
     */
    @Autowired
    public SmsNotificationService(SnsPublisher snsService) {
        this.snsService = snsService;
    }

    /**
     * Send SMS notification using AWS SNS.
     *
     * @param request The notification request containing recipient, content, and delivery preferences
     * @return true if notification was successfully sent, false otherwise
     * @throws NotificationDeliveryException if delivery fails
     */
    @Override
    public boolean sendNotification(NotificationRequest request) {
        if (request == null || !validateRecipient(request.getRecipientAddress())) {
            logger.error("Invalid SMS notification request or recipient address: {}", 
                    request != null ? request.getRecipientAddress() : "null");
            return false;
        }
        
        try {
            // Check if the content exceeds SMS character limit
            String content = request.getContent();
            if (content != null && content.length() > NotificationChannel.SMS.getCharacterLimit()) {
                // Truncate content if it exceeds the limit
                logger.warn("SMS content exceeds character limit ({}). Content will be truncated.", 
                        NotificationChannel.SMS.getCharacterLimit());
                content = content.substring(0, NotificationChannel.SMS.getCharacterLimit() - 3) + "...";
            }
            
            // Direct SMS sending to a phone number
            if (smsTopicArn == null || smsTopicArn.isEmpty()) {
                // When no topic is specified, send directly to the phone number as endpoint
                Map<String, MessageAttributeValue> messageAttributes = createMessageAttributes(request);
                
                logger.debug("Sending SMS directly to phone number: {}", request.getRecipientAddress());
                snsService.publishMessageWithAttributes(
                        request.getRecipientAddress(),  // Phone number is the endpoint
                        content,
                        messageAttributes
                );
            } else {
                // Using an SNS topic for SMS distribution
                NotificationDto notification = new NotificationDto();
                notification.setTargetArn(smsTopicArn);
                notification.setMessage(content);
                
                // Use subject for SMS sender ID if configured
                if (request.getSubject() != null && !request.getSubject().isEmpty()) {
                    notification.setSubject(request.getSubject());
                }
                
                // Add attributes
                Map<String, String> attributes = new HashMap<>();
                attributes.put("RecipientPhoneNumber", request.getRecipientAddress());
                if (request.getPriority() != null) {
                    attributes.put("Priority", request.getPriority().toString());
                }
                notification.setMessageAttributes(attributes);
                
                logger.debug("Publishing SMS notification to topic: {}", smsTopicArn);
                snsService.publishNotification(notification);
            }
            
            logger.info("Successfully sent SMS notification to: {}", request.getRecipientAddress());
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to send SMS notification to {}: {}", 
                    request.getRecipientAddress(), e.getMessage(), e);
            throw new NotificationDeliveryException("Failed to send SMS notification: " + e.getMessage(), e);
        }
    }

    /**
     * Validate phone number format using E.164 standard.
     *
     * @param phoneNumber The phone number to validate
     * @return true if the phone number is valid, false otherwise
     */
    @Override
    public boolean validateRecipient(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }
        
        // E.164 format validation
        return PHONE_NUMBER_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Get the supported notification channel (SMS).
     *
     * @return The SMS notification channel
     */
    @Override
    public NotificationChannel getSupportedChannel() {
        return NotificationChannel.SMS;
    }

    /**
     * Check if SMS service is available.
     * This performs a basic check to see if the SNS service is accessible.
     *
     * @return true if the SMS service is available, false otherwise
     */
    @Override
    public boolean isChannelAvailable() {
        try {
            // Try to create a test topic with a random name to verify SNS service availability
            // In a production environment, this might be replaced with a more efficient check
            String testTopicName = "sms-test-" + System.currentTimeMillis();
            String topicArn = snsService.createTopic(testTopicName);
            
            // Cleanup - delete the test topic
            if (topicArn != null && !topicArn.isEmpty()) {
                snsService.deleteTopic(topicArn);
            }
            
            return true;
        } catch (Exception e) {
            logger.warn("SMS channel is not available: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Create message attributes for direct SMS sending.
     * 
     * @param request The notification request
     * @return Map of message attributes
     */
    private Map<String, MessageAttributeValue> createMessageAttributes(NotificationRequest request) {
        Map<String, MessageAttributeValue> attributes = new HashMap<>();
        
        // Set SMS message type
        MessageAttributeValue messageType = new MessageAttributeValue()
                .withDataType("String")
                .withStringValue("Transactional"); // Default to transactional SMS
                
        attributes.put("AWS.SNS.SMS.MessageType", messageType);
        
        // Set sender ID if subject is provided
        if (request.getSubject() != null && !request.getSubject().isEmpty()) {
            MessageAttributeValue senderId = new MessageAttributeValue()
                    .withDataType("String")
                    .withStringValue(request.getSubject());
            attributes.put("AWS.SNS.SMS.SenderID", senderId);
        }
        
        // Set max price if needed
        // FIXME: Make max price configurable through application properties
        MessageAttributeValue maxPrice = new MessageAttributeValue()
                .withDataType("Number")
                .withStringValue("0.50"); // Max price per message in USD
        attributes.put("AWS.SNS.SMS.MaxPrice", maxPrice);
        
        return attributes;
    }
    
    // TODO: Add method to handle delivery status callbacks from SNS
    
    // TODO: Implement message batching for bulk SMS sending
}
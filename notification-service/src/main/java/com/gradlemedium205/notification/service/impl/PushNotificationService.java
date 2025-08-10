package com.gradlemedium205.notification.service.impl;

import com.amazonaws.services.sns.model.MessageAttributeValue;
import com.gradlemedium205.awsintegration.service.SnsService;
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
 * Service implementation for push notification delivery using AWS SNS.
 * This service handles sending push notifications to mobile devices through AWS SNS
 * platform application endpoints.
 *
 * @author gradlemedium205
 */
@Service
public class PushNotificationService implements NotificationChannelService {

    private static final Logger logger = LoggerFactory.getLogger(PushNotificationService.class);
    
    /**
     * Pattern for validating device token format.
     * This is a basic validation that checks for alphanumeric characters and specific lengths.
     * Actual validation may vary by platform (iOS, Android, etc.)
     */
    private static final Pattern DEVICE_TOKEN_PATTERN = Pattern.compile("^[a-zA-Z0-9\\-_]{32,256}$");
    
    /**
     * AWS SNS service for push notifications
     */
    private final SnsService snsService;
    
    /**
     * The SNS platform application ARN for iOS devices
     */
    @Value("${aws.sns.push.ios-app-arn:}")
    private String iosAppArn;
    
    /**
     * The SNS platform application ARN for Android devices
     */
    @Value("${aws.sns.push.android-app-arn:}")
    private String androidAppArn;
    
    /**
     * Constructor with dependency injection.
     *
     * @param snsService AWS SNS service for push notifications
     */
    @Autowired
    public PushNotificationService(SnsService snsService) {
        this.snsService = snsService;
    }

    /**
     * Send push notification using AWS SNS.
     *
     * @param request The notification request containing recipient, content, and delivery preferences
     * @return true if notification was successfully sent, false otherwise
     * @throws NotificationDeliveryException if delivery fails
     */
    @Override
    public boolean sendNotification(NotificationRequest request) {
        if (request == null || !validateRecipient(request.getRecipientAddress())) {
            logger.error("Invalid push notification request or device token: {}", 
                    request != null ? request.getRecipientAddress() : "null");
            return false;
        }
        
        try {
            // Check if the content exceeds push notification character limit
            String content = request.getContent();
            if (content != null && content.length() > NotificationChannel.PUSH.getCharacterLimit()) {
                // Truncate content if it exceeds the limit
                logger.warn("Push notification content exceeds character limit ({}). Content will be truncated.", 
                        NotificationChannel.PUSH.getCharacterLimit());
                content = content.substring(0, NotificationChannel.PUSH.getCharacterLimit() - 3) + "...";
            }
            
            // Determine if this is an iOS or Android device token
            // This could be based on metadata in the request or token format analysis
            // For this implementation, we'll assume the platform is specified in the template variables
            String platformEndpointArn;
            
            if (request.getTemplateVariables() != null && 
                request.getTemplateVariables().containsKey("platform")) {
                
                String platform = String.valueOf(request.getTemplateVariables().get("platform")).toLowerCase();
                
                // Create an endpoint for this device if it doesn't exist already
                if ("ios".equals(platform)) {
                    platformEndpointArn = snsService.createPlatformEndpoint(
                            iosAppArn, 
                            request.getRecipientAddress(),
                            request.getRecipientId()
                    );
                } else if ("android".equals(platform)) {
                    platformEndpointArn = snsService.createPlatformEndpoint(
                            androidAppArn, 
                            request.getRecipientAddress(),
                            request.getRecipientId()
                    );
                } else {
                    logger.error("Unsupported platform: {}", platform);
                    return false;
                }
            } else {
                // If platform is not specified, try Android first, then iOS
                logger.debug("Platform not specified, attempting to determine platform from token format");
                
                try {
                    platformEndpointArn = snsService.createPlatformEndpoint(
                            androidAppArn, 
                            request.getRecipientAddress(),
                            request.getRecipientId()
                    );
                } catch (Exception e) {
                    logger.debug("Failed to create Android endpoint, trying iOS", e);
                    platformEndpointArn = snsService.createPlatformEndpoint(
                            iosAppArn, 
                            request.getRecipientAddress(),
                            request.getRecipientId()
                    );
                }
            }
            
            // Create the push notification message
            Map<String, Object> pushMessage = new HashMap<>();
            
            // Add standard APNS and FCM message structure
            Map<String, Object> aps = new HashMap<>();
            aps.put("alert", request.getSubject() != null ? request.getSubject() : content);
            aps.put("sound", "default");
            
            if (request.getPriority() != null && request.getPriority() > 3) {
                aps.put("content-available", 1);
            }
            
            // Add the full message content and any additional data
            Map<String, Object> data = new HashMap<>();
            data.put("message", content);
            
            if (request.getTemplateVariables() != null) {
                data.putAll(request.getTemplateVariables());
            }
            
            // Construct platform-specific message format
            Map<String, Object> apnsMessage = new HashMap<>();
            apnsMessage.put("aps", aps);
            apnsMessage.put("data", data);
            
            Map<String, Object> fcmMessage = new HashMap<>();
            fcmMessage.put("notification", aps);
            fcmMessage.put("data", data);
            
            // Combine into final message
            pushMessage.put("APNS", apnsMessage);
            pushMessage.put("APNS_SANDBOX", apnsMessage);
            pushMessage.put("GCM", fcmMessage);
            
            // Convert to JSON
            String messageJson = convertMessageToJson(pushMessage);
            
            // Send the push notification
            logger.debug("Sending push notification to endpoint: {}", platformEndpointArn);
            snsService.publishMessage(platformEndpointArn, messageJson);
            
            logger.info("Successfully sent push notification to device: {}", request.getRecipientAddress());
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to send push notification: {}", e.getMessage(), e);
            throw new NotificationDeliveryException("Failed to send push notification: " + e.getMessage(), e);
        }
    }

    /**
     * Validate device token format.
     *
     * @param deviceToken The device token to validate
     * @return true if the device token is valid, false otherwise
     */
    @Override
    public boolean validateRecipient(String deviceToken) {
        if (deviceToken == null || deviceToken.isEmpty()) {
            return false;
        }
        
        // Basic device token validation
        return DEVICE_TOKEN_PATTERN.matcher(deviceToken).matches();
    }

    /**
     * Get the supported notification channel (PUSH).
     *
     * @return The PUSH notification channel
     */
    @Override
    public NotificationChannel getSupportedChannel() {
        return NotificationChannel.PUSH;
    }

    /**
     * Check if push notification service is available.
     * This performs a check to see if the SNS service and platform applications are accessible.
     *
     * @return true if the push notification service is available, false otherwise
     */
    @Override
    public boolean isChannelAvailable() {
        try {
            // Check if at least one platform application ARN is configured
            if ((iosAppArn == null || iosAppArn.isEmpty()) && 
                (androidAppArn == null || androidAppArn.isEmpty())) {
                logger.warn("No platform application ARNs configured for push notifications");
                return false;
            }
            
            // Verify that we can access the SNS service
            boolean available = snsService.checkServiceAvailability();
            
            // Additionally, check that we have access to at least one platform application
            if (available && iosAppArn != null && !iosAppArn.isEmpty()) {
                available = snsService.checkPlatformApplicationExists(iosAppArn);
            } else if (available && androidAppArn != null && !androidAppArn.isEmpty()) {
                available = snsService.checkPlatformApplicationExists(androidAppArn);
            }
            
            return available;
        } catch (Exception e) {
            logger.warn("Push notification channel is not available: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Convert a message object to JSON format.
     * In a real implementation, this would use a proper JSON library.
     *
     * @param message The message object to convert
     * @return The JSON representation of the message
     */
    private String convertMessageToJson(Map<String, Object> message) {
        // TODO: Replace this with proper JSON serialization using Jackson or Gson
        StringBuilder json = new StringBuilder("{");
        
        for (Map.Entry<String, Object> entry : message.entrySet()) {
            json.append("\"").append(entry.getKey()).append("\":");
            
            Object value = entry.getValue();
            if (value instanceof Map<?, ?>) {
                @SuppressWarnings("unchecked")
                Map<String, Object> mapValue = (Map<String, Object>) value;
                json.append(convertMessageToJson(mapValue));
            } else if (value instanceof String) {
                json.append("\"").append(value).append("\"");
            } else {
                json.append(value);
            }
            
            json.append(",");
        }
        
        // Remove trailing comma and close the object
        if (json.charAt(json.length() - 1) == ',') {
            json.setLength(json.length() - 1);
        }
        json.append("}");
        
        return json.toString();
    }
    
    // TODO: Add method to handle delivery status callbacks from SNS
    
    // FIXME: Improve device token validation to be platform-specific
    
    // FIXME: Implement better error handling for token expiration and device unregistration
}
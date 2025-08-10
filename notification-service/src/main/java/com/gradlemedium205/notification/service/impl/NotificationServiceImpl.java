package com.gradlemedium205.notification.service.impl;

import com.gradlemedium205.notification.dto.NotificationRequest;
import com.gradlemedium205.notification.dto.NotificationResponse;
import com.gradlemedium205.notification.entity.NotificationEntity;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationStatus;
import com.gradlemedium205.notification.exception.NotificationDeliveryException;
import com.gradlemedium205.notification.repository.NotificationRepository;
import com.gradlemedium205.notification.service.NotificationChannelService;
import com.gradlemedium205.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of the NotificationService interface that provides the core business logic
 * for managing notifications across different channels (email, SMS, push notifications).
 * Handles notification creation, scheduling, status tracking, and delivery through appropriate channels.
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    
    private final NotificationRepository notificationRepository;
    private final EmailNotificationService emailNotificationService;
    private final SmsNotificationService smsNotificationService;
    private final PushNotificationService pushNotificationService;
    
    /**
     * Constructor for dependency injection
     */
    @Autowired
    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            EmailNotificationService emailNotificationService,
            SmsNotificationService smsNotificationService,
            PushNotificationService pushNotificationService) {
        this.notificationRepository = notificationRepository;
        this.emailNotificationService = emailNotificationService;
        this.smsNotificationService = smsNotificationService;
        this.pushNotificationService = pushNotificationService;
    }
    
    /**
     * Send a notification immediately through the appropriate channel
     * 
     * @param request The notification request containing recipient, content, and channel details
     * @return NotificationResponse with status and tracking information
     */
    @Override
    @Transactional
    public NotificationResponse sendNotification(NotificationRequest request) {
        logger.info("Processing immediate notification request for recipient: {}", request.getRecipientId());
        
        // Create and persist notification entity
        NotificationEntity notification = createNotificationEntity(request);
        notification.setStatus(NotificationStatus.PENDING);
        notification = notificationRepository.save(notification);
        
        try {
            // Process notification through appropriate channel
            processNotification(notification);
            
            // Create and return response
            return createNotificationResponse(notification);
        } catch (Exception e) {
            logger.error("Failed to send notification: {}", e.getMessage(), e);
            notification.setStatus(NotificationStatus.FAILED);
            notificationRepository.save(notification);
            
            NotificationResponse response = new NotificationResponse();
            response.setNotificationId(notification.getId());
            response.setStatus(NotificationStatus.FAILED);
            response.setMessage("Failed to send notification: " + e.getMessage());
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }
    
    /**
     * Schedule a notification for future delivery
     * 
     * @param request The notification request with scheduled delivery time
     * @return NotificationResponse with scheduling confirmation
     */
    @Override
    @Transactional
    public NotificationResponse scheduleNotification(NotificationRequest request) {
        logger.info("Scheduling notification for recipient: {} at time: {}", 
                request.getRecipientId(), request.getScheduledAt());
        
        // Validate scheduled time
        if (request.getScheduledAt() == null || request.getScheduledAt().isBefore(LocalDateTime.now())) {
            logger.warn("Invalid scheduled time: {}", request.getScheduledAt());
            throw new IllegalArgumentException("Scheduled time must be in the future");
        }
        
        // Create notification entity with PENDING status
        NotificationEntity notification = createNotificationEntity(request);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setScheduledAt(request.getScheduledAt());
        notification = notificationRepository.save(notification);
        
        // Create response for scheduled notification
        NotificationResponse response = new NotificationResponse();
        response.setNotificationId(notification.getId());
        response.setStatus(NotificationStatus.PENDING);
        response.setMessage("Notification scheduled for " + request.getScheduledAt());
        response.setTimestamp(LocalDateTime.now());
        
        return response;
    }
    
    /**
     * Get the status of a previously sent or scheduled notification
     * 
     * @param notificationId The ID of the notification to check
     * @return NotificationResponse with current status information
     */
    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getNotificationStatus(String notificationId) {
        logger.info("Getting status for notification: {}", notificationId);
        
        Optional<NotificationEntity> notificationOpt = notificationRepository.findById(notificationId);
        
        if (!notificationOpt.isPresent()) {
            logger.warn("Notification not found with ID: {}", notificationId);
            NotificationResponse response = new NotificationResponse();
            response.setNotificationId(notificationId);
            response.setStatus(null);
            response.setMessage("Notification not found");
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
        
        return createNotificationResponse(notificationOpt.get());
    }
    
    /**
     * Cancel a scheduled notification that hasn't been sent yet
     * 
     * @param notificationId The ID of the notification to cancel
     * @return true if successfully canceled, false otherwise
     */
    @Override
    @Transactional
    public boolean cancelNotification(String notificationId) {
        logger.info("Attempting to cancel notification: {}", notificationId);
        
        Optional<NotificationEntity> notificationOpt = notificationRepository.findById(notificationId);
        
        if (!notificationOpt.isPresent()) {
            logger.warn("Cannot cancel - notification not found with ID: {}", notificationId);
            return false;
        }
        
        NotificationEntity notification = notificationOpt.get();
        
        // Can only cancel notifications that are still pending
        if (notification.getStatus() != NotificationStatus.PENDING) {
            logger.warn("Cannot cancel notification with status: {}", notification.getStatus());
            return false;
        }
        
        // If scheduled in future and still pending, can cancel
        if (notification.getScheduledAt() != null && 
                notification.getScheduledAt().isAfter(LocalDateTime.now())) {
            notification.setStatus(NotificationStatus.FAILED);
            // Add audit information
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
            logger.info("Successfully canceled notification: {}", notificationId);
            return true;
        }
        
        logger.warn("Notification cannot be canceled - may already be in processing");
        return false;
    }
    
    /**
     * Get notification history for a specific recipient.
     * 
     * @param recipientId the unique identifier of the recipient
     * @return a list of notification responses representing the notification history
     * @throws IllegalArgumentException if the recipient ID is invalid
     */
    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationHistory(String recipientId) {
        logger.info("Getting notification history for recipient: {}", recipientId);
        
        if (recipientId == null || recipientId.trim().isEmpty()) {
            logger.warn("Invalid recipient ID provided");
            throw new IllegalArgumentException("Recipient ID cannot be null or empty");
        }
        
        List<NotificationEntity> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        List<NotificationResponse> responses = new ArrayList<>();
        
        for (NotificationEntity notification : notifications) {
            responses.add(createNotificationResponse(notification));
        }
        
        return responses;
    }
    
    /**
     * Process a notification by sending it through the appropriate channel service
     * 
     * @param notification The notification entity to process
     */
    @Async
    public void processNotification(NotificationEntity notification) {
        logger.info("Processing notification: {} via channel: {}", 
                notification.getId(), notification.getChannel());
        
        try {
            // Get the appropriate channel service
            NotificationChannelService channelService = getChannelService(notification.getChannel());
            
            if (channelService == null) {
                throw new NotificationDeliveryException("Unsupported notification channel: " + notification.getChannel());
            }
            
            // Check if channel is available
            if (!channelService.isChannelAvailable()) {
                throw new NotificationDeliveryException("Notification channel is currently unavailable: " + notification.getChannel());
            }
            
            // Validate recipient address
            if (!channelService.validateRecipient(notification.getRecipientAddress())) {
                throw new NotificationDeliveryException("Invalid recipient address for channel " + notification.getChannel() + ": " + notification.getRecipientAddress());
            }
            
            // Create notification request from entity
            NotificationRequest request = new NotificationRequest();
            request.setRecipientId(notification.getRecipientId());
            request.setRecipientAddress(notification.getRecipientAddress());
            request.setSubject(notification.getSubject());
            request.setContent(notification.getContent());
            request.setChannel(notification.getChannel());
            request.setType(notification.getType());
            
            // Send notification through channel service
            boolean success = channelService.sendNotification(request);
            
            // Update notification status
            notification.setStatus(success ? NotificationStatus.SENT : NotificationStatus.FAILED);
            notification.setSentAt(LocalDateTime.now());
            notificationRepository.save(notification);
            
            logger.info("Notification {} processed with status: {}", 
                    notification.getId(), notification.getStatus());
        } catch (Exception e) {
            logger.error("Failed to process notification: {}", e.getMessage(), e);
            notification.setStatus(NotificationStatus.FAILED);
            notificationRepository.save(notification);
            
            // Re-throw as runtime exception to be handled by caller
            throw new NotificationDeliveryException("Failed to deliver notification: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get the appropriate channel service for a notification channel
     * 
     * @param channel The notification channel
     * @return The corresponding channel service implementation
     */
    public NotificationChannelService getChannelService(NotificationChannel channel) {
        switch (channel) {
            case EMAIL:
                return emailNotificationService;
            case SMS:
                return smsNotificationService;
            case PUSH:
                return pushNotificationService;
            default:
                logger.warn("Unsupported notification channel: {}", channel);
                return null;
        }
    }
    
    /**
     * Helper method to create a notification entity from a request
     * 
     * @param request The notification request
     * @return A new notification entity
     */
    private NotificationEntity createNotificationEntity(NotificationRequest request) {
        NotificationEntity notification = new NotificationEntity();
        notification.setId(UUID.randomUUID().toString());
        notification.setRecipientId(request.getRecipientId());
        notification.setRecipientAddress(request.getRecipientAddress());
        notification.setChannel(request.getChannel());
        notification.setType(request.getType());
        notification.setSubject(request.getSubject());
        notification.setContent(request.getContent());
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());
        
        return notification;
    }
    
    /**
     * Helper method to create a notification response from an entity
     * 
     * @param notification The notification entity
     * @return A notification response with status information
     */
    private NotificationResponse createNotificationResponse(NotificationEntity notification) {
        NotificationResponse response = new NotificationResponse();
        response.setNotificationId(notification.getId());
        response.setStatus(notification.getStatus());
        
        switch (notification.getStatus()) {
            case PENDING:
                if (notification.getScheduledAt() != null && notification.getScheduledAt().isAfter(LocalDateTime.now())) {
                    response.setMessage("Notification scheduled for " + notification.getScheduledAt());
                } else {
                    response.setMessage("Notification pending delivery");
                }
                break;
            case SENT:
                response.setMessage("Notification sent successfully");
                break;
            case DELIVERED:
                response.setMessage("Notification delivered successfully");
                break;
            case FAILED:
                response.setMessage("Notification delivery failed");
                break;
            default:
                response.setMessage("Unknown notification status");
        }
        
        response.setTimestamp(notification.getUpdatedAt());
        
        // TODO: Add delivery metrics and tracking information
        
        return response;
    }
}
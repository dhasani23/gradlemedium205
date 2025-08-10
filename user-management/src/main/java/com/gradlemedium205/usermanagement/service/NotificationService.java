package com.gradlemedium205.usermanagement.service;

import com.gradlemedium205.awsintegration.service.SnsService;
import com.gradlemedium205.usermanagement.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Notification service for user-related notifications using AWS SNS integration.
 * This service handles sending different types of notifications to users through
 * AWS Simple Notification Service (SNS).
 */
@Service
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    private final SnsService snsService;
    private final String welcomeMessageTemplate;
    private final String passwordResetTemplate;
    
    /**
     * Topic ARN for user notifications.
     * TODO: Move this to a configuration property
     */
    private static final String USER_NOTIFICATION_TOPIC_ARN = "arn:aws:sns:region:account:user-notifications";
    
    /**
     * Topic ARN for security alerts.
     * TODO: Move this to a configuration property
     */
    private static final String SECURITY_ALERT_TOPIC_ARN = "arn:aws:sns:region:account:security-alerts";
    
    /**
     * Constructor for dependency injection.
     *
     * @param snsService AWS SNS service for sending notifications
     */
    @Autowired
    public NotificationService(SnsService snsService) {
        this.snsService = snsService;
        
        // Initialize templates
        // TODO: Move these templates to external configuration files for easier management
        this.welcomeMessageTemplate = "Welcome to our platform, %s! Thank you for registering. " +
                "We're excited to have you on board. If you have any questions, " +
                "please don't hesitate to contact our support team.";
        
        this.passwordResetTemplate = "Hello %s, we received a request to reset your password. " +
                "Please use the following token to reset your password: %s. " +
                "If you did not request a password reset, please ignore this message " +
                "and contact our support team immediately.";
    }
    
    /**
     * Sends a welcome notification to a newly registered user.
     *
     * @param user the user who just registered
     */
    public void sendWelcomeNotification(User user) {
        try {
            logger.info("Sending welcome notification to user: {}", user.getUsername());
            
            String subject = "Welcome to Our Platform";
            String message = String.format(welcomeMessageTemplate, user.getFullName());
            
            // Send notification via AWS SNS
            snsService.publish(USER_NOTIFICATION_TOPIC_ARN, message, subject, user.getEmail());
            
            logger.info("Welcome notification sent successfully to user: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Failed to send welcome notification to user: {}", user.getUsername(), e);
            // FIXME: Implement retry logic or queue mechanism for failed notifications
        }
    }
    
    /**
     * Sends a password reset notification with a reset token.
     *
     * @param user the user requesting password reset
     * @param resetToken the password reset token
     */
    public void sendPasswordResetNotification(User user, String resetToken) {
        try {
            logger.info("Sending password reset notification to user: {}", user.getUsername());
            
            String subject = "Password Reset Request";
            String message = String.format(passwordResetTemplate, user.getFullName(), resetToken);
            
            // Send notification via AWS SNS
            snsService.publish(USER_NOTIFICATION_TOPIC_ARN, message, subject, user.getEmail());
            
            logger.info("Password reset notification sent successfully to user: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Failed to send password reset notification to user: {}", user.getUsername(), e);
            // FIXME: Consider implementing a fallback notification method
        }
    }
    
    /**
     * Sends a notification when a user account is locked due to multiple failed login attempts.
     *
     * @param user the user whose account has been locked
     */
    public void sendAccountLockNotification(User user) {
        try {
            logger.info("Sending account lock notification to user: {}", user.getUsername());
            
            String subject = "Account Security Alert - Account Locked";
            String message = "Hello " + user.getFullName() + ", " +
                    "Your account has been locked due to multiple failed login attempts. " +
                    "If this was not you, please contact our support team immediately. " +
                    "Otherwise, you can reset your password using the 'Forgot Password' option.";
            
            // Send notification via AWS SNS with higher priority for security alerts
            snsService.publish(SECURITY_ALERT_TOPIC_ARN, message, subject, user.getEmail());
            
            logger.info("Account lock notification sent successfully to user: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Failed to send account lock notification to user: {}", user.getUsername(), e);
            // TODO: Implement a secondary notification channel for critical security alerts
        }
    }
    
    /**
     * Sends a notification when a user updates their profile information.
     *
     * @param user the user who updated their profile
     */
    public void sendProfileUpdateNotification(User user) {
        try {
            logger.info("Sending profile update notification to user: {}", user.getUsername());
            
            String subject = "Profile Update Confirmation";
            String message = "Hello " + user.getFullName() + ", " +
                    "Your profile information has been successfully updated. " +
                    "If you did not make these changes, please contact our support team immediately.";
            
            // Send notification via AWS SNS
            snsService.publish(USER_NOTIFICATION_TOPIC_ARN, message, subject, user.getEmail());
            
            logger.info("Profile update notification sent successfully to user: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Failed to send profile update notification to user: {}", user.getUsername(), e);
            // FIXME: Add monitoring for failed notifications
        }
    }
    
    /**
     * Sends a security alert notification for various security-related events.
     *
     * @param user the user to send the security alert to
     * @param alertMessage the specific security alert message
     */
    public void sendSecurityAlertNotification(User user, String alertMessage) {
        try {
            logger.info("Sending security alert notification to user: {}", user.getUsername());
            
            String subject = "Security Alert";
            String message = "Hello " + user.getFullName() + ", " +
                    "Security Alert: " + alertMessage + " " +
                    "If you did not perform this action, please contact our support team immediately " +
                    "or reset your password.";
            
            // Send notification via AWS SNS with high priority
            snsService.publish(SECURITY_ALERT_TOPIC_ARN, message, subject, user.getEmail());
            
            logger.info("Security alert notification sent successfully to user: {}", user.getUsername());
            
            // For critical security alerts, we might want to consider additional notification channels
            if (alertMessage.toLowerCase().contains("unauthorized") || 
                alertMessage.toLowerCase().contains("suspicious")) {
                
                // TODO: Implement SMS notification for critical security alerts
                logger.info("Critical security alert detected, should trigger additional notification channels");
            }
        } catch (Exception e) {
            logger.error("Failed to send security alert notification to user: {}", user.getUsername(), e);
            // FIXME: Implement emergency notification procedure for failed security alerts
        }
    }
}
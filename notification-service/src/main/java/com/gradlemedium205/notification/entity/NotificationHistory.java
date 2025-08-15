package com.gradlemedium205.notification.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import com.gradlemedium205.common.entity.BaseEntity;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationStatus;

/**
 * Entity for tracking notification delivery history and metrics.
 * This class captures the delivery attempts, statuses, and outcomes of notifications
 * sent through various channels to track reliability and performance metrics.
 */
@Entity
@Table(name = "notification_history")
public class NotificationHistory extends BaseEntity {

    @Column(name = "notification_id", nullable = false)
    private String notificationId;
    
    @Column(name = "recipient_id", nullable = false)
    private String recipientId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private NotificationChannel channel;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private NotificationStatus status;
    
    @Column(name = "attempts")
    private Integer attempts;
    
    @Column(name = "error_message", length = 500)
    private String errorMessage;
    
    @Column(name = "delivery_time")
    private LocalDateTime deliveryTime;
    
    @Column(name = "response_code", length = 50)
    private String responseCode;
    
    /**
     * Default constructor for JPA
     */
    public NotificationHistory() {
        // Initialize attempts to 0 for new notifications
        this.attempts = 0;
    }
    
    /**
     * Constructor with required fields
     * 
     * @param notificationId The ID of the related notification
     * @param recipientId The ID of the recipient
     * @param channel The notification channel used
     * @param status The initial status of the notification
     */
    public NotificationHistory(String notificationId, String recipientId, 
                              NotificationChannel channel, NotificationStatus status) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.channel = channel;
        this.status = status;
        this.attempts = 0;
    }
    
    /**
     * Gets the notification ID
     * 
     * @return The notification ID
     */
    public String getNotificationId() {
        return notificationId;
    }
    
    /**
     * Sets the notification ID
     * 
     * @param notificationId The notification ID to set
     */
    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }
    
    /**
     * Gets the recipient ID
     * 
     * @return The recipient ID
     */
    public String getRecipientId() {
        return recipientId;
    }
    
    /**
     * Sets the recipient ID
     * 
     * @param recipientId The recipient ID to set
     */
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }
    
    /**
     * Gets the notification channel
     * 
     * @return The notification channel used
     */
    public NotificationChannel getChannel() {
        return channel;
    }
    
    /**
     * Sets the notification channel
     * 
     * @param channel The notification channel to set
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }
    
    /**
     * Gets the notification status
     * 
     * @return The current notification status
     */
    public NotificationStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the notification status
     * 
     * @param status The notification status to set
     */
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }
    
    /**
     * Gets the number of delivery attempts
     * 
     * @return The number of attempts made to deliver the notification
     */
    public Integer getAttempts() {
        return attempts;
    }
    
    /**
     * Sets the number of delivery attempts
     * 
     * @param attempts The number of attempts to set
     */
    public void setAttempts(Integer attempts) {
        this.attempts = attempts;
    }
    
    /**
     * Increments the attempt counter by 1
     * This method is used when a new delivery attempt is made
     */
    public void incrementAttempts() {
        if (this.attempts == null) {
            this.attempts = 1;
        } else {
            this.attempts++;
        }
    }
    
    /**
     * Gets the error message if delivery failed
     * 
     * @return The error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * Sets the error message
     * 
     * @param errorMessage The error message to set
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    /**
     * Gets the delivery time
     * 
     * @return The time when delivery was completed or failed
     */
    public LocalDateTime getDeliveryTime() {
        return deliveryTime;
    }
    
    /**
     * Sets the delivery time
     * 
     * @param deliveryTime The delivery time to set
     */
    public void setDeliveryTime(LocalDateTime deliveryTime) {
        this.deliveryTime = deliveryTime;
    }
    
    /**
     * Gets the response code from delivery service
     * 
     * @return The response code
     */
    public String getResponseCode() {
        return responseCode;
    }
    
    /**
     * Sets the response code from delivery service
     * 
     * @param responseCode The response code to set
     */
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }
    
    /**
     * Marks the notification as failed with error details
     * 
     * @param errorMessage The error message describing the failure
     * @param responseCode The response code from the delivery service
     */
    public void markAsFailed(String errorMessage, String responseCode) {
        this.status = NotificationStatus.FAILED;
        this.errorMessage = errorMessage;
        this.responseCode = responseCode;
        this.deliveryTime = LocalDateTime.now();
    }
    
    /**
     * Marks the notification as delivered
     * 
     * @param responseCode The response code from the delivery service
     */
    public void markAsDelivered(String responseCode) {
        this.status = NotificationStatus.DELIVERED;
        this.responseCode = responseCode;
        this.deliveryTime = LocalDateTime.now();
    }
    
    /**
     * Marks the notification as sent but not yet confirmed as delivered
     */
    public void markAsSent() {
        this.status = NotificationStatus.SENT;
    }
    
    /**
     * Creates a string representation of the NotificationHistory object
     * 
     * @return String representation of this object
     */
    @Override
    public String toString() {
        return "NotificationHistory{" +
                "id=" + getId() +
                ", notificationId='" + notificationId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", channel=" + channel +
                ", status=" + status +
                ", attempts=" + attempts +
                ", deliveryTime=" + deliveryTime +
                '}';
    }
}
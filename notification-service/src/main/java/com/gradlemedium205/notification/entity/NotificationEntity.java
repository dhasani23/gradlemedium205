package com.gradlemedium205.notification.entity;

import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;
import com.gradlemedium205.notification.enums.NotificationStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Entity representing a notification record with delivery details.
 * This entity contains information about notifications sent to users
 * through various channels (email, SMS, push).
 */
@Entity
@Table(name = "notifications")
public class NotificationEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "recipient_id", nullable = false)
    private String recipientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private NotificationStatus status;

    @Column(name = "subject", length = 255)
    private String subject;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "recipient_address", nullable = false)
    private String recipientAddress;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Default constructor
     */
    public NotificationEntity() {
        // Default constructor for JPA
    }

    /**
     * Constructor with essential fields for creating a new notification
     *
     * @param recipientId ID of the notification recipient
     * @param channel Channel through which notification is sent
     * @param type Type of notification
     * @param recipientAddress Recipient address (email, phone, device token)
     * @param subject Subject line of the notification
     * @param content Content body of the notification
     */
    public NotificationEntity(String recipientId, NotificationChannel channel, NotificationType type,
                             String recipientAddress, String subject, String content) {
        this.recipientId = recipientId;
        this.channel = channel;
        this.type = type;
        this.recipientAddress = recipientAddress;
        this.subject = subject;
        this.content = content;
        this.status = NotificationStatus.PENDING;
    }

    /**
     * Sets default values when a notification is created
     */
    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = NotificationStatus.PENDING;
        }
        
        if (scheduledAt == null) {
            scheduledAt = LocalDateTime.now();
        }
        
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        
        updatedAt = LocalDateTime.now();
    }
    
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gets the recipient ID
     *
     * @return The ID of the notification recipient
     */
    public String getRecipientId() {
        return recipientId;
    }

    /**
     * Sets the recipient ID
     *
     * @param recipientId ID of the notification recipient
     */
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    /**
     * Gets the notification channel
     *
     * @return The channel through which notification is sent
     */
    public NotificationChannel getChannel() {
        return channel;
    }

    /**
     * Sets the notification channel
     *
     * @param channel Channel through which notification is sent
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    /**
     * Gets the notification type
     *
     * @return The type of notification
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Sets the notification type
     *
     * @param type Type of notification
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Gets the notification status
     *
     * @return The current status of notification
     */
    public NotificationStatus getStatus() {
        return status;
    }

    /**
     * Sets the notification status
     *
     * @param status Current status of notification
     */
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    /**
     * Gets the notification subject
     *
     * @return The subject line of the notification
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Sets the notification subject
     *
     * @param subject Subject line of the notification
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Gets the notification content
     *
     * @return The content body of the notification
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the notification content
     *
     * @param content Content body of the notification
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Gets the recipient address
     *
     * @return The recipient address (email, phone, device token)
     */
    public String getRecipientAddress() {
        return recipientAddress;
    }

    /**
     * Sets the recipient address
     *
     * @param recipientAddress Recipient address (email, phone, device token)
     */
    public void setRecipientAddress(String recipientAddress) {
        this.recipientAddress = recipientAddress;
    }

    /**
     * Gets the scheduled delivery timestamp
     *
     * @return The scheduled delivery timestamp
     */
    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    /**
     * Sets the scheduled delivery timestamp
     *
     * @param scheduledAt Scheduled delivery timestamp
     */
    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    /**
     * Gets the actual sent timestamp
     *
     * @return The actual sent timestamp
     */
    public LocalDateTime getSentAt() {
        return sentAt;
    }

    /**
     * Sets the actual sent timestamp
     *
     * @param sentAt Actual sent timestamp
     */
    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    /**
     * Gets the delivery confirmation timestamp
     *
     * @return The delivery confirmation timestamp
     */
    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    /**
     * Sets the delivery confirmation timestamp
     *
     * @param deliveredAt Delivery confirmation timestamp
     */
    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    /**
     * Gets the creation timestamp
     * 
     * @return The creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the creation timestamp
     * 
     * @param createdAt Creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Gets the update timestamp
     * 
     * @return The update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Sets the update timestamp
     * 
     * @param updatedAt Update timestamp
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Updates the status to SENT and records the sent timestamp
     */
    public void markAsSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = LocalDateTime.now();
    }

    /**
     * Updates the status to DELIVERED and records the delivery timestamp
     */
    public void markAsDelivered() {
        this.status = NotificationStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }

    /**
     * Updates the status to FAILED
     */
    public void markAsFailed() {
        this.status = NotificationStatus.FAILED;
    }

    /**
     * Checks if the notification has been scheduled for future delivery
     * 
     * @return true if scheduled for future, false otherwise
     */
    public boolean isScheduledForFuture() {
        return scheduledAt != null && scheduledAt.isAfter(LocalDateTime.now());
    }

    /**
     * Validates if the recipient address matches the channel type
     * 
     * @return true if the address format is valid for the channel
     */
    public boolean isValidRecipientAddress() {
        // TODO: Implement validation logic based on channel type
        // For example, validate email format for EMAIL channel
        return true;
    }

    @Override
    public String toString() {
        return "NotificationEntity{" +
                "id=" + id +
                ", recipientId='" + recipientId + '\'' +
                ", channel=" + channel +
                ", type=" + type +
                ", status=" + status +
                ", subject='" + subject + '\'' +
                ", recipientAddress='" + recipientAddress + '\'' +
                ", scheduledAt=" + scheduledAt +
                '}';
    }
}
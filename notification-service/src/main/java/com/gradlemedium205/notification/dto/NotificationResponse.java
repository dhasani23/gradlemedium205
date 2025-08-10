package com.gradlemedium205.notification.dto;

import com.gradlemedium205.notification.enums.NotificationStatus;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DTO for notification response containing delivery status and tracking information.
 * <p>
 * This class is used to provide information about the status of a notification
 * after it has been processed by the notification service. It includes details
 * such as the notification status, tracking information, and timestamps to
 * help clients track and verify notification delivery.
 * </p>
 *
 * @author gradlemedium205
 * @version 1.0
 */
public class NotificationResponse {

    /**
     * Unique identifier for the notification.
     * This ID can be used to track the notification throughout its lifecycle.
     */
    private String notificationId;
    
    /**
     * Current status of the notification (PENDING, SENT, DELIVERED, FAILED).
     * Indicates the progress of the notification through the delivery pipeline.
     */
    private NotificationStatus status;
    
    /**
     * Status message or error description.
     * Provides additional human-readable information about the notification's
     * current state or any issues encountered.
     */
    private String message;
    
    /**
     * External tracking ID from delivery service.
     * Used for correlation with external notification delivery systems.
     */
    private String trackingId;
    
    /**
     * Timestamp of the response.
     * Indicates when this notification status was last updated.
     */
    private LocalDateTime timestamp;

    /**
     * Default constructor.
     */
    public NotificationResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Parameterized constructor for creating notification responses.
     *
     * @param notificationId Unique identifier for the notification
     * @param status Current status of the notification
     * @param message Status message or error description
     * @param trackingId External tracking ID from delivery service
     */
    public NotificationResponse(String notificationId, NotificationStatus status, 
                               String message, String trackingId) {
        this.notificationId = notificationId;
        this.status = status;
        this.message = message;
        this.trackingId = trackingId;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Get notification ID.
     *
     * @return the notification ID
     */
    public String getNotificationId() {
        return notificationId;
    }

    /**
     * Set notification ID.
     *
     * @param notificationId the notification ID to set
     */
    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    /**
     * Get notification status.
     *
     * @return the current status of the notification
     */
    public NotificationStatus getStatus() {
        return status;
    }

    /**
     * Set notification status.
     *
     * @param status the status to set
     */
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    /**
     * Get status message or error description.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Set status message or error description.
     *
     * @param message the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Get external tracking ID.
     *
     * @return the tracking ID
     */
    public String getTrackingId() {
        return trackingId;
    }

    /**
     * Set external tracking ID.
     *
     * @param trackingId the tracking ID to set
     */
    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }

    /**
     * Get timestamp of the response.
     *
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Set timestamp of the response.
     *
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Creates a new notification response instance for successful delivery.
     *
     * @param notificationId the notification ID
     * @param trackingId the external tracking ID
     * @return a notification response with DELIVERED status
     */
    public static NotificationResponse delivered(String notificationId, String trackingId) {
        return new NotificationResponse(
            notificationId, 
            NotificationStatus.DELIVERED,
            "Notification successfully delivered",
            trackingId
        );
    }

    /**
     * Creates a new notification response instance for failed delivery.
     *
     * @param notificationId the notification ID
     * @param errorMessage the error message
     * @return a notification response with FAILED status
     */
    public static NotificationResponse failed(String notificationId, String errorMessage) {
        return new NotificationResponse(
            notificationId,
            NotificationStatus.FAILED,
            errorMessage,
            null
        );
    }

    /**
     * Creates a new notification response instance for pending delivery.
     *
     * @param notificationId the notification ID
     * @return a notification response with PENDING status
     */
    public static NotificationResponse pending(String notificationId) {
        return new NotificationResponse(
            notificationId,
            NotificationStatus.PENDING,
            "Notification is queued for delivery",
            null
        );
    }

    /**
     * Check if the notification was successfully delivered.
     * 
     * @return true if the notification status is DELIVERED, false otherwise
     */
    public boolean isDelivered() {
        return NotificationStatus.DELIVERED.equals(status);
    }

    /**
     * Check if the notification failed to deliver.
     * 
     * @return true if the notification status is FAILED, false otherwise
     */
    public boolean isFailed() {
        return NotificationStatus.FAILED.equals(status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        NotificationResponse that = (NotificationResponse) o;
        return Objects.equals(notificationId, that.notificationId) &&
               status == that.status &&
               Objects.equals(message, that.message) &&
               Objects.equals(trackingId, that.trackingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notificationId, status, message, trackingId);
    }

    @Override
    public String toString() {
        return "NotificationResponse{" +
                "notificationId='" + notificationId + '\'' +
                ", status=" + status +
                ", message='" + message + '\'' +
                ", trackingId='" + trackingId + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }

    // TODO: Consider adding metrics collection methods to track notification success/failure rates
    // FIXME: Timestamp might need timezone handling for global deployments
}
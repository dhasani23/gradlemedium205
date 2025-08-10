package com.gradlemedium205.notification.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gradlemedium205.notification.entity.NotificationHistory;
import com.gradlemedium205.notification.enums.NotificationStatus;

/**
 * Repository interface for notification history tracking.
 * <p>
 * This repository provides methods to query notification history records based on
 * various parameters such as notification ID, recipient ID, status, and delivery time range.
 * These methods are useful for tracking notification delivery, generating reports, and
 * troubleshooting delivery issues.
 * </p>
 * 
 * @author gradlemedium205
 * @version 1.0
 */
@Repository
public interface NotificationHistoryRepository extends JpaRepository<NotificationHistory, Long> {
    
    /**
     * Finds all notification history entries associated with a specific notification ID.
     * <p>
     * This method is useful for tracking the delivery status and attempts for a 
     * specific notification across multiple delivery attempts.
     * </p>
     * 
     * @param notificationId The unique identifier of the notification
     * @return List of notification history entries matching the notification ID
     */
    List<NotificationHistory> findByNotificationId(String notificationId);
    
    /**
     * Finds all notification history entries associated with a specific recipient.
     * <p>
     * This method is useful for retrieving the communication history for a particular user,
     * which can be used for analytics, troubleshooting, or providing the user with their
     * notification history.
     * </p>
     * 
     * @param recipientId The unique identifier of the recipient
     * @return List of notification history entries matching the recipient ID
     */
    List<NotificationHistory> findByRecipientId(String recipientId);
    
    /**
     * Finds all notification history entries with a specific delivery status.
     * <p>
     * This method is useful for monitoring the system, generating reports on delivery
     * performance, or identifying notifications that require follow-up actions.
     * </p>
     * 
     * @param status The notification status (PENDING, SENT, DELIVERED, FAILED)
     * @return List of notification history entries matching the specified status
     */
    List<NotificationHistory> findByStatus(NotificationStatus status);
    
    /**
     * Finds all notification history entries for a specific recipient within a time range.
     * <p>
     * This method is useful for generating time-based reports or analyzing notification
     * patterns for a specific user within a particular time period.
     * </p>
     * 
     * @param recipientId The unique identifier of the recipient
     * @param startTime The beginning of the time range (inclusive)
     * @param endTime The end of the time range (inclusive)
     * @return List of notification history entries matching the recipient ID and falling within the time range
     */
    List<NotificationHistory> findByRecipientIdAndDeliveryTimeBetween(
            String recipientId, 
            LocalDateTime startTime, 
            LocalDateTime endTime);
    
    /**
     * TODO: Add method to find notifications that failed after multiple attempts
     * This would help identify recurring delivery issues with certain recipients or channels
     */
    
    /**
     * TODO: Add method to find notifications delivered through a specific channel
     * This would help analyze performance metrics for different notification channels
     */
    
    /**
     * FIXME: Consider adding pagination support for large result sets
     * Current methods might return too many records for recipients with extensive history
     */
}
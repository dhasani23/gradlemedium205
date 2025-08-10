package com.gradlemedium205.notification.repository;

import com.gradlemedium205.notification.entity.NotificationEntity;
import com.gradlemedium205.notification.enums.NotificationStatus;
import com.gradlemedium205.notification.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for notification entity CRUD operations.
 * Provides methods for querying notifications based on recipient, status, and type.
 */
@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, String> {

    /**
     * Find all notifications for a specific recipient, ordered by creation date descending.
     *
     * @param recipientId The ID of the recipient
     * @return List of notifications for the specified recipient
     */
    List<NotificationEntity> findByRecipientIdOrderByCreatedAtDesc(String recipientId);

    /**
     * Find all notifications with a specific status.
     *
     * @param status The status of notifications to find
     * @return List of notifications with the specified status
     */
    List<NotificationEntity> findByStatus(NotificationStatus status);

    /**
     * Find all notifications for a recipient with a specific type.
     *
     * @param recipientId The ID of the recipient
     * @param type The type of notifications to find
     * @return List of notifications matching both recipient ID and type
     */
    List<NotificationEntity> findByRecipientIdAndType(String recipientId, NotificationType type);
    
    /**
     * Find all pending notifications that need processing.
     * 
     * @return List of notifications with PENDING status
     */
    @Query("SELECT n FROM NotificationEntity n WHERE n.status = com.gradlemedium205.notification.enums.NotificationStatus.PENDING ORDER BY n.scheduledAt")
    List<NotificationEntity> findPendingNotifications();
    
    // TODO: Add method to find notifications by date range
    
    /**
     * Find notifications by recipient ID and status.
     * 
     * @param recipientId The ID of the recipient
     * @param status The status to filter by
     * @return List of notifications matching both recipient ID and status
     */
    List<NotificationEntity> findByRecipientIdAndStatus(String recipientId, NotificationStatus status);
    
    /**
     * Find notifications scheduled for delivery.
     * 
     * @return List of notifications with scheduled delivery time before or equal to current time
     */
    @Query("SELECT n FROM NotificationEntity n WHERE n.status = com.gradlemedium205.notification.enums.NotificationStatus.PENDING AND n.scheduledAt <= CURRENT_TIMESTAMP")
    List<NotificationEntity> findScheduledNotifications();
    
    /**
     * FIXME: Performance issue with large result sets when querying all notifications
     * Consider adding pagination or limiting results in the service layer
     */
}
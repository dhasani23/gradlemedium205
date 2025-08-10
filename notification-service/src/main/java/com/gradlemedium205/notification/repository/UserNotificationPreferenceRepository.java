package com.gradlemedium205.notification.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gradlemedium205.notification.entity.UserNotificationPreference;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;

/**
 * Repository interface for user notification preferences.
 * 
 * This interface provides methods for retrieving and managing user notification
 * preferences, supporting various query patterns to facilitate notification delivery
 * based on user-defined settings.
 * 
 * @since 1.0
 */
@Repository
public interface UserNotificationPreferenceRepository extends JpaRepository<UserNotificationPreference, Long> {
    
    /**
     * Find all notification preferences for a specific user.
     * 
     * @param userId The user's unique identifier
     * @return List of preferences for the specified user
     */
    List<UserNotificationPreference> findByUserId(String userId);
    
    /**
     * Find all preferences for a specific user and notification type.
     * 
     * @param userId The user's unique identifier
     * @param type The notification type to filter by
     * @return List of preferences for the specified user and notification type
     */
    List<UserNotificationPreference> findByUserIdAndType(String userId, NotificationType type);
    
    /**
     * Find a specific preference by user ID, notification type, and channel.
     * 
     * @param userId The user's unique identifier
     * @param type The notification type
     * @param channel The notification channel
     * @return Optional containing the preference if found, empty otherwise
     */
    Optional<UserNotificationPreference> findByUserIdAndTypeAndChannel(String userId, NotificationType type, NotificationChannel channel);
    
    /**
     * Find all enabled notification preferences for a user.
     * 
     * @param userId The user's unique identifier
     * @return List of enabled preferences for the user
     */
    @Query("SELECT p FROM UserNotificationPreference p WHERE p.userId = :userId AND p.isEnabled = true")
    List<UserNotificationPreference> findEnabledPreferencesByUserId(@Param("userId") String userId);
    
    /**
     * Find all enabled preferences for a specific notification type across all users.
     * Useful for batch notification processing.
     * 
     * @param type The notification type
     * @return List of enabled preferences for the specified notification type
     */
    @Query("SELECT p FROM UserNotificationPreference p WHERE p.type = :type AND p.isEnabled = true")
    List<UserNotificationPreference> findEnabledPreferencesByType(@Param("type") NotificationType type);
    
    /**
     * Delete all preferences for a specific user.
     * 
     * @param userId The user's unique identifier
     * @return Number of records deleted
     * 
     * TODO: Add confirmation mechanism before bulk deletion
     */
    long deleteByUserId(String userId);
    
    /**
     * Check if a user has any preferences for a specific notification type.
     * 
     * @param userId The user's unique identifier
     * @param type The notification type
     * @return true if user has preferences for the type, false otherwise
     */
    boolean existsByUserIdAndType(String userId, NotificationType type);
    
    /**
     * Count how many users have preferences for a specific notification type and channel.
     * Useful for analytics and reporting.
     * 
     * @param type The notification type
     * @param channel The notification channel
     * @return Count of distinct users with the specified preference
     * 
     * FIXME: This query might not be optimized for very large datasets
     */
    @Query("SELECT COUNT(DISTINCT p.userId) FROM UserNotificationPreference p WHERE p.type = :type AND p.channel = :channel AND p.isEnabled = true")
    long countDistinctUsersByTypeAndChannel(@Param("type") NotificationType type, @Param("channel") NotificationChannel channel);
}
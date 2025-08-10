package com.gradlemedium205.notification.repository;

import com.gradlemedium205.notification.entity.NotificationTemplate;
import com.gradlemedium205.notification.enums.NotificationChannel;
import com.gradlemedium205.notification.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for notification template management.
 * 
 * This repository provides methods to access and manipulate notification templates
 * stored in the database. It extends JpaRepository to leverage Spring Data JPA's
 * built-in CRUD operations and adds custom query methods for template retrieval
 * based on various criteria.
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {
    
    /**
     * Find a notification template by its unique template ID.
     * 
     * @param templateId The unique identifier of the template
     * @return Optional containing the template if found, empty otherwise
     */
    Optional<NotificationTemplate> findByTemplateId(String templateId);
    
    /**
     * Find notification templates by notification type and channel.
     * This method can return multiple templates if there are different versions
     * or variations for the same type and channel.
     * 
     * @param type The notification type to search for
     * @param channel The notification channel to search for
     * @return A list of matching notification templates
     */
    List<NotificationTemplate> findByTypeAndChannel(NotificationType type, NotificationChannel channel);
    
    /**
     * Find all active notification templates.
     * Active templates are those that are currently in use and available for sending notifications.
     * 
     * @return A list of all active templates
     */
    List<NotificationTemplate> findByIsActiveTrue();
    
    /**
     * Find an active notification template by type and channel.
     * This method is useful when retrieving the current active template for sending 
     * a specific type of notification via a specific channel.
     * 
     * @param type The notification type to search for
     * @param channel The notification channel to search for
     * @return Optional containing the active template if found, empty otherwise
     * 
     * TODO: Consider adding version handling if multiple active templates are found
     */
    Optional<NotificationTemplate> findByTypeAndChannelAndIsActiveTrue(NotificationType type, NotificationChannel channel);
    
    /**
     * Find all templates for a specific notification type.
     * 
     * @param type The notification type to search for
     * @return A list of templates for the specified type
     */
    List<NotificationTemplate> findByType(NotificationType type);
    
    /**
     * Find all templates for a specific notification channel.
     * 
     * @param channel The notification channel to search for
     * @return A list of templates for the specified channel
     */
    List<NotificationTemplate> findByChannel(NotificationChannel channel);
    
    /**
     * Find the latest version of a template by its template ID.
     * 
     * @param templateId The unique identifier of the template
     * @return Optional containing the template with the highest version number if found, empty otherwise
     * 
     * FIXME: Currently relies on ordering which may not be reliable across all database implementations
     */
    Optional<NotificationTemplate> findTopByTemplateIdOrderByVersionDesc(String templateId);
}
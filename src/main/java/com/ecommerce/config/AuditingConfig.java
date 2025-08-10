package com.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Configuration for enabling JPA auditing capabilities across all entities.
 * 
 * This configuration class sets up Spring Data JPA auditing which automatically populates
 * auditing fields (like createdBy, createdDate, lastModifiedBy, lastModifiedDate) on entities
 * that are annotated with appropriate auditing annotations.
 * 
 * The auditing setup includes:
 * - Custom AuditorAware implementation to capture the current authenticated user
 * - Custom DateTimeProvider implementation to use OffsetDateTime for better timezone support
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider", dateTimeProviderRef = "dateTimeProvider")
public class AuditingConfig {

    /**
     * Provides the current authenticated user for JPA auditing.
     * 
     * This bean extracts the authenticated user's username from the Spring Security context
     * and returns it as the auditor for entity auditing.
     * 
     * @return AuditorAware implementation that provides the current authenticated username
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                // FIXME: Consider a better approach for handling unauthenticated requests
                return Optional.of("system");
            }
            
            // Extract username from authentication object
            return Optional.ofNullable(authentication.getName());
        };
    }
    
    /**
     * Provides the current date and time for JPA auditing.
     * 
     * This bean returns the current timestamp as an OffsetDateTime object,
     * which includes timezone information for more accurate auditing.
     * 
     * @return DateTimeProvider implementation that provides the current time with timezone
     */
    @Bean
    public DateTimeProvider dateTimeProvider() {
        return () -> Optional.of(OffsetDateTime.now());
    }
    
    // TODO: Add support for custom audit trail logging to track entity changes
    // TODO: Consider implementing entity versioning for change tracking
}
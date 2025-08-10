package com.gradlemedium205.usermanagement.service;

import com.gradlemedium205.usermanagement.model.User;
import com.gradlemedium205.usermanagement.model.UserSession;
import com.gradlemedium205.usermanagement.repository.UserSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Session management service for creating, validating, and managing user sessions.
 * This service provides functionality to create new sessions, validate existing sessions,
 * invalidate sessions, and perform session maintenance tasks such as cleaning up expired sessions.
 */
@Service
public class SessionService {
    
    private static final Logger logger = LoggerFactory.getLogger(SessionService.class);
    
    /**
     * Repository for session data access
     */
    private final UserSessionRepository sessionRepository;
    
    /**
     * Default session timeout in minutes
     */
    private final int defaultSessionTimeout;
    
    @Autowired
    public SessionService(
            UserSessionRepository sessionRepository,
            @Value("${user.session.timeout:30}") int defaultSessionTimeout) {
        this.sessionRepository = sessionRepository;
        this.defaultSessionTimeout = defaultSessionTimeout;
        logger.info("SessionService initialized with default timeout of {} minutes", defaultSessionTimeout);
    }
    
    /**
     * Creates a new user session.
     *
     * @param user      the user for whom to create the session
     * @param ipAddress the IP address from which the user is logging in
     * @param userAgent the user agent string of the client
     * @return the created user session
     */
    @Transactional
    public UserSession createSession(User user, String ipAddress, String userAgent) {
        // Generate a unique session token
        String sessionToken = generateSessionId();
        
        // Calculate expiration time
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(defaultSessionTimeout);
        
        // Create and persist the new session
        UserSession session = new UserSession();
        session.setSessionToken(sessionToken);
        session.setUser(user);
        session.setCreatedAt(now);
        session.setLastAccessedAt(now);
        session.setExpiresAt(expiresAt);
        session.setIpAddress(ipAddress);
        session.setUserAgent(userAgent);
        session.setActive(true);
        
        logger.debug("Creating new session for user {} from IP {}", user.getUsername(), ipAddress);
        return sessionRepository.save(session);
    }
    
    /**
     * Validates if a session is active and not expired.
     *
     * @param sessionToken the token of the session to validate
     * @return true if the session is valid, false otherwise
     */
    public boolean validateSession(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            logger.warn("Attempt to validate null or empty session token");
            return false;
        }
        
        Optional<UserSession> sessionOpt = sessionRepository.findBySessionTokenAndActiveTrue(sessionToken);
        
        if (!sessionOpt.isPresent()) {
            logger.debug("Session not found or not active: {}", sessionToken);
            return false;
        }
        
        UserSession session = sessionOpt.get();
        
        // Check if the session has expired
        if (session.isExpired()) {
            logger.debug("Session has expired: {}", sessionToken);
            invalidateSession(sessionToken);
            return false;
        }
        
        // Update the last accessed timestamp
        touchSession(sessionToken);
        
        return true;
    }
    
    /**
     * Invalidates a specific session.
     *
     * @param sessionToken the token of the session to invalidate
     */
    @Transactional
    public void invalidateSession(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            logger.warn("Attempt to invalidate null or empty session token");
            return;
        }
        
        logger.debug("Invalidating session: {}", sessionToken);
        sessionRepository.findBySessionToken(sessionToken).ifPresent(session -> {
            session.invalidate();
            sessionRepository.save(session);
        });
    }
    
    /**
     * Invalidates all sessions for a specific user.
     *
     * @param userId the ID of the user whose sessions should be invalidated
     */
    @Transactional
    public void invalidateAllUserSessions(Long userId) {
        if (userId == null) {
            logger.warn("Attempt to invalidate sessions for null user ID");
            return;
        }
        
        logger.debug("Invalidating all sessions for user ID: {}", userId);
        List<UserSession> activeSessions = sessionRepository.findByUserIdAndActiveTrue(userId);
        
        for (UserSession session : activeSessions) {
            session.invalidate();
            sessionRepository.save(session);
        }
        
        logger.info("Invalidated {} active sessions for user ID: {}", activeSessions.size(), userId);
    }
    
    /**
     * Updates the last accessed timestamp for a session.
     *
     * @param sessionToken the token of the session to update
     */
    @Transactional
    public void touchSession(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            return;
        }
        
        sessionRepository.findBySessionToken(sessionToken).ifPresent(session -> {
            session.touch();
            // Also extend the expiration time
            session.extendExpiration(defaultSessionTimeout);
            sessionRepository.save(session);
        });
    }
    
    /**
     * Removes expired sessions from the database.
     * This method is scheduled to run periodically.
     */
    @Scheduled(fixedDelayString = "${user.session.cleanup.interval:3600000}")
    @Transactional
    public void cleanupExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        List<UserSession> expiredSessions = sessionRepository.findByExpiresAtBefore(now);
        
        logger.debug("Found {} expired sessions to clean up", expiredSessions.size());
        
        for (UserSession session : expiredSessions) {
            if (session.isActive()) {
                session.invalidate();
                sessionRepository.save(session);
            }
        }
        
        logger.info("Cleaned up {} expired sessions", expiredSessions.size());
        
        // FIXME: Consider implementing a more efficient batch invalidation process
        // TODO: Add configurable option to delete old inactive sessions completely
    }
    
    /**
     * Generates a unique session ID.
     *
     * @return a unique session ID
     */
    private String generateSessionId() {
        return UUID.randomUUID().toString();
    }
}
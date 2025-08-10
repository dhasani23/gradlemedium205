package com.gradlemedium205.usermanagement.repository;

import com.gradlemedium205.usermanagement.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserSession entity managing user session data.
 * Provides methods to query and manage user session information.
 */
@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    /**
     * Finds all sessions associated with a specific user.
     * 
     * @param userId the ID of the user whose sessions to find
     * @return list of all user sessions for the specified user
     */
    List<UserSession> findByUserId(Long userId);

    /**
     * Finds all active sessions for a specific user.
     * 
     * @param userId the ID of the user whose active sessions to find
     * @return list of active user sessions for the specified user
     */
    List<UserSession> findByUserIdAndActiveTrue(Long userId);

    /**
     * Finds an active session by its session token.
     * 
     * @param sessionToken the unique token of the session
     * @return an Optional containing the active session if found, empty otherwise
     */
    Optional<UserSession> findBySessionTokenAndActiveTrue(String sessionToken);
    
    /**
     * Finds a session by its session token.
     * 
     * @param sessionToken the unique token of the session
     * @return an Optional containing the session if found, empty otherwise
     */
    Optional<UserSession> findBySessionToken(String sessionToken);

    /**
     * Finds all sessions that have expired before a given date and time.
     * Used for identifying expired sessions that need to be cleaned up.
     * 
     * @param dateTime the date and time threshold for expired sessions
     * @return list of sessions with expiration dates before the given time
     */
    List<UserSession> findByExpiresAtBefore(LocalDateTime dateTime);

    /**
     * Deletes all active sessions for a specific user.
     * Used during logout or when invalidating all user sessions.
     * 
     * @param userId the ID of the user whose active sessions should be deleted
     */
    void deleteByUserIdAndActiveTrue(Long userId);
    
    // TODO: Add method to find sessions by last accessed time for cleanup of idle sessions
    
    // FIXME: Consider adding batch delete for expired sessions to improve performance
}
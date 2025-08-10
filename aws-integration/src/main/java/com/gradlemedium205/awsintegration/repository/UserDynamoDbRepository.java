package com.gradlemedium205.awsintegration.repository;

import java.util.List;

/**
 * User-specific DynamoDB repository interface extending base repository with user-related query methods.
 * This interface provides specialized query operations for User entities stored in DynamoDB.
 */
public interface UserDynamoDbRepository extends DynamoDbRepository<Object> {
    
    /**
     * Finds a user by their email address.
     * 
     * @param email the email address to search for
     * @return the found user or null if no user exists with the given email
     * @throws IllegalArgumentException if email is null or empty
     */
    Object findByEmail(String email);
    
    /**
     * Finds a user by their username.
     * 
     * @param username the username to search for
     * @return the found user or null if no user exists with the given username
     * @throws IllegalArgumentException if username is null or empty
     */
    Object findByUsername(String username);
    
    /**
     * Finds all users with a specific status.
     * 
     * @param status the status to filter by (e.g., "ACTIVE", "SUSPENDED", "LOCKED")
     * @return a list of users with the specified status, or an empty list if none found
     * @throws IllegalArgumentException if status is null or empty
     */
    List<Object> findByStatus(String status);
    
    /**
     * Finds all users with active status.
     * This is a convenience method equivalent to findByStatus("ACTIVE").
     * 
     * @return a list of active users, or an empty list if none found
     */
    List<Object> findActiveUsers();
    
    /**
     * Checks if a user exists with the specified email address.
     * 
     * @param email the email address to check
     * @return true if a user with the given email exists, false otherwise
     * @throws IllegalArgumentException if email is null or empty
     */
    boolean existsByEmail(String email);
    
    /**
     * Checks if a user exists with the specified username.
     * 
     * @param username the username to check
     * @return true if a user with the given username exists, false otherwise
     * @throws IllegalArgumentException if username is null or empty
     */
    boolean existsByUsername(String username);
}
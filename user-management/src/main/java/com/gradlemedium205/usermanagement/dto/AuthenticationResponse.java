package com.gradlemedium205.usermanagement.dto;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for authentication responses containing tokens and user information.
 * This DTO is returned to clients after successful authentication and contains all necessary
 * information for the client to make authenticated requests to protected resources.
 */
public class AuthenticationResponse {
    
    // JWT access token for authenticated requests
    private String accessToken;
    
    // Refresh token for obtaining new access tokens when the current one expires
    private String refreshToken;
    
    // Type of token (usually "Bearer")
    private String tokenType;
    
    // Token expiration time in seconds
    private long expiresIn;
    
    // The expiration timestamp (calculated based on expiresIn)
    private long expirationTime;
    
    // ID of the authenticated user
    private Long userId;
    
    // Username of the authenticated user
    private String username;
    
    // Set of roles assigned to the user
    private Set<String> roles;

    /**
     * Default constructor.
     */
    public AuthenticationResponse() {
        this.roles = new HashSet<>();
    }

    /**
     * Constructor with all fields.
     * 
     * @param accessToken JWT access token
     * @param refreshToken Refresh token
     * @param tokenType Type of token
     * @param expiresIn Token expiration time in seconds
     * @param userId ID of the authenticated user
     * @param username Username of the authenticated user
     * @param roles Set of roles assigned to the user
     */
    public AuthenticationResponse(String accessToken, String refreshToken, String tokenType, 
            long expiresIn, Long userId, String username, Set<String> roles) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.username = username;
        this.roles = roles != null ? roles : new HashSet<>();
        
        // Calculate expiration timestamp based on current time + expires_in seconds
        this.expirationTime = Instant.now().getEpochSecond() + expiresIn;
    }
    
    /**
     * Checks if the token has expired by comparing the current time with the expiration time.
     * 
     * @return true if the token has expired, false otherwise
     */
    public boolean isExpired() {
        long currentTimeSeconds = Instant.now().getEpochSecond();
        return currentTimeSeconds > expirationTime;
    }

    /**
     * Returns the access token formatted with the token type.
     * For example, "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * 
     * @return formatted token with type
     */
    public String getFormattedAccessToken() {
        return tokenType + " " + accessToken;
    }

    // Getters and setters

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
        // Update expiration timestamp when expires_in changes
        this.expirationTime = Instant.now().getEpochSecond() + expiresIn;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles != null ? roles : new HashSet<>();
    }
    
    /**
     * Add a single role to the user's role set.
     * 
     * @param role the role to add
     */
    public void addRole(String role) {
        if (role != null && !role.isEmpty()) {
            if (this.roles == null) {
                this.roles = new HashSet<>();
            }
            this.roles.add(role);
        }
    }
    
    /**
     * @return the calculated expiration timestamp in epoch seconds
     */
    public long getExpirationTime() {
        return expirationTime;
    }
    
    /**
     * Sets the expiration timestamp directly.
     * Use with caution as this bypasses the normal calculation based on expiresIn.
     * 
     * @param expirationTime the expiration timestamp in epoch seconds
     */
    public void setExpirationTime(long expirationTime) {
        this.expirationTime = expirationTime;
    }
    
    /**
     * Calculate how many seconds are left until the token expires.
     * 
     * @return seconds remaining until expiration, or 0 if already expired
     */
    public long getSecondsUntilExpiration() {
        long currentTimeSeconds = Instant.now().getEpochSecond();
        long remaining = expirationTime - currentTimeSeconds;
        return remaining > 0 ? remaining : 0;
    }
    
    @Override
    public String toString() {
        return "AuthenticationResponse{" +
                "accessToken='" + (accessToken != null ? "[PROTECTED]" : null) + '\'' +
                ", refreshToken='" + (refreshToken != null ? "[PROTECTED]" : null) + '\'' +
                ", tokenType='" + tokenType + '\'' +
                ", expiresIn=" + expiresIn +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", roles=" + roles +
                '}';
    }
}
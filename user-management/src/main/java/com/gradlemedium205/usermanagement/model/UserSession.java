package com.gradlemedium205.usermanagement.model;

import com.gradlemedium205.common.entity.BaseEntity;

import java.time.LocalDateTime;

/**
 * Entity representing a user's active session.
 */
public class UserSession extends BaseEntity {
    
    private User user;
    private String sessionToken;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime lastActivity;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime expiryDate;
    private LocalDateTime expiresAt;
    private boolean active;
    
    public UserSession() {
        // Default constructor
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getSessionToken() {
        return sessionToken;
    }
    
    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    public LocalDateTime getLastActivity() {
        return lastActivity;
    }
    
    public void setLastActivity(LocalDateTime lastActivity) {
        this.lastActivity = lastActivity;
    }
    
    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }
    
    public void setLastAccessedAt(LocalDateTime lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }
    
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public boolean isExpired() {
        return expiryDate != null && LocalDateTime.now().isAfter(expiryDate);
    }
    
    public void invalidate() {
        this.active = false;
    }
    
    public void touch() {
        this.lastActivity = LocalDateTime.now();
        this.lastAccessedAt = LocalDateTime.now();
    }
    
    public void extendExpiration(int minutes) {
        if (this.expiryDate == null) {
            this.expiryDate = LocalDateTime.now().plusMinutes(minutes);
        } else {
            this.expiryDate = this.expiryDate.plusMinutes(minutes);
        }
        
        if (this.expiresAt == null) {
            this.expiresAt = this.expiryDate;
        } else {
            this.expiresAt = this.expiryDate;
        }
    }
    
    @Override
    public String toString() {
        return "UserSession{" +
                "user=" + (user != null ? user.getUsername() : null) +
                ", sessionToken='" + sessionToken + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", lastActivity=" + lastActivity +
                ", expiryDate=" + expiryDate +
                ", active=" + active +
                '}';
    }
}
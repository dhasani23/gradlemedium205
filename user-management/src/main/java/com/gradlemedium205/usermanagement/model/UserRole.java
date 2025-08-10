package com.gradlemedium205.usermanagement.model;

import com.gradlemedium205.common.entity.BaseEntity;

import java.time.LocalDateTime;

/**
 * Entity representing a user's assigned role in the system.
 */
public class UserRole extends BaseEntity {
    
    private User user;
    private Role role;
    private boolean active = true;
    private LocalDateTime assignedDate;
    private String assignedBy;
    private LocalDateTime expiryDate;
    private Long userId;
    private Long roleId;
    
    public UserRole() {
        // Default constructor
    }
    
    public UserRole(User user, Role role) {
        this.user = user;
        this.role = role;
        this.assignedDate = LocalDateTime.now();
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public LocalDateTime getAssignedDate() {
        return assignedDate;
    }
    
    public void setAssignedDate(LocalDateTime assignedDate) {
        this.assignedDate = assignedDate;
    }
    
    public String getAssignedBy() {
        return assignedBy;
    }
    
    public void setAssignedBy(String assignedBy) {
        this.assignedBy = assignedBy;
    }
    
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getRoleId() {
        return roleId;
    }
    
    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }
    
    public void deactivate() {
        this.active = false;
    }
    
    @Override
    public String toString() {
        return "UserRole{" +
                "user=" + (user != null ? user.getUsername() : null) +
                ", role=" + (role != null ? role.getName() : null) +
                ", active=" + active +
                ", assignedDate=" + assignedDate +
                '}';
    }
}
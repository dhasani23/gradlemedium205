package com.gradlemedium205.common.dto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data Transfer Object containing audit information including creation and modification timestamps and user information.
 * Used across the application to standardize tracking of entity changes.
 */
public class AuditInfo {
    
    /**
     * Username or ID of the user who created the record
     */
    private String createdBy;
    
    /**
     * Timestamp when the record was created
     */
    private LocalDateTime createdAt;
    
    /**
     * Username or ID of the user who last modified the record
     */
    private String modifiedBy;
    
    /**
     * Timestamp when the record was last modified
     */
    private LocalDateTime modifiedAt;
    
    /**
     * Default constructor
     */
    public AuditInfo() {
        // Default constructor for serialization frameworks
    }
    
    /**
     * Constructs a new AuditInfo with creation data.
     * Useful when creating new entities.
     * 
     * @param createdBy Username or ID of the creating user
     * @param createdAt Timestamp of creation
     */
    public AuditInfo(String createdBy, LocalDateTime createdAt) {
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.modifiedBy = createdBy;
        this.modifiedAt = createdAt;
    }
    
    /**
     * Full constructor with all audit fields
     * 
     * @param createdBy Username or ID of the creating user
     * @param createdAt Timestamp of creation
     * @param modifiedBy Username or ID of the modifying user
     * @param modifiedAt Timestamp of last modification
     */
    public AuditInfo(String createdBy, LocalDateTime createdAt, String modifiedBy, LocalDateTime modifiedAt) {
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.modifiedBy = modifiedBy;
        this.modifiedAt = modifiedAt;
    }

    /**
     * Gets the creator user information
     * 
     * @return Username or ID of the user who created the record
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * Sets the creator user information
     * 
     * @param createdBy Username or ID of the user who created the record
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * Gets the creation timestamp
     * 
     * @return Timestamp when the record was created
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp
     * 
     * @param createdAt Timestamp when the record was created
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the modifier user information
     * 
     * @return Username or ID of the user who last modified the record
     */
    public String getModifiedBy() {
        return modifiedBy;
    }

    /**
     * Sets the modifier user information
     * 
     * @param modifiedBy Username or ID of the user who last modified the record
     */
    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    /**
     * Gets the modification timestamp
     * 
     * @return Timestamp when the record was last modified
     */
    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    /**
     * Sets the modification timestamp
     * 
     * @param modifiedAt Timestamp when the record was last modified
     */
    public void setModifiedAt(LocalDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }
    
    /**
     * Updates the modification information.
     * Convenience method to update both modified timestamp and user at once.
     * 
     * @param modifiedBy Username or ID of the modifying user
     * @param modifiedAt Timestamp of modification
     */
    public void updateModificationInfo(String modifiedBy, LocalDateTime modifiedAt) {
        this.modifiedBy = modifiedBy;
        this.modifiedAt = modifiedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AuditInfo auditInfo = (AuditInfo) o;
        return Objects.equals(createdBy, auditInfo.createdBy) &&
               Objects.equals(createdAt, auditInfo.createdAt) &&
               Objects.equals(modifiedBy, auditInfo.modifiedBy) &&
               Objects.equals(modifiedAt, auditInfo.modifiedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(createdBy, createdAt, modifiedBy, modifiedAt);
    }

    @Override
    public String toString() {
        return "AuditInfo{" +
                "createdBy='" + createdBy + '\'' +
                ", createdAt=" + createdAt +
                ", modifiedBy='" + modifiedBy + '\'' +
                ", modifiedAt=" + modifiedAt +
                '}';
    }
    
    // TODO: Consider adding serialization/deserialization methods for different formats
    
    // FIXME: Consider timezone handling for the timestamps if the application is deployed across multiple timezones
}
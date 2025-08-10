package com.gradlemedium205.common.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Version;

/**
 * Abstract base entity class providing common fields and functionality
 * for all entities in the system. This class handles the following:
 * - Unique identifier for persistence
 * - Creation and update timestamps for auditing
 * - Version field for optimistic locking
 * - JPA lifecycle callbacks for automatic timestamp management
 *
 * All domain entities should extend this class to inherit this common functionality.
 */
@MappedSuperclass
public abstract class BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    /**
     * Returns the entity's unique identifier
     * 
     * @return the primary key identifier
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the entity's unique identifier
     * 
     * @param id the primary key identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets the timestamp when this entity was created
     * 
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the entity creation timestamp
     * 
     * @param createdAt the creation timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Gets the timestamp when this entity was last updated
     * 
     * @return the update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Sets the entity update timestamp
     * 
     * @param updatedAt the update timestamp to set
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Gets the version number used for optimistic locking
     * 
     * @return the current version number
     */
    public Long getVersion() {
        return version;
    }
    
    /**
     * Sets the entity version number for optimistic locking
     * 
     * @param version the version number to set
     */
    public void setVersion(Long version) {
        this.version = version;
    }
    
    /**
     * JPA callback method that is automatically called before an entity is persisted.
     * Sets the creation timestamp to the current time.
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        
        // FIXME: Consider adding timezone handling for distributed systems
    }
    
    /**
     * JPA callback method that is automatically called before an entity is updated.
     * Updates the modified timestamp to the current time.
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        
        // TODO: Add audit logging for entity updates
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        
        BaseEntity other = (BaseEntity) obj;
        
        // If we have an ID, use it for comparison
        if (id != null) {
            return id.equals(other.id);
        }
        
        // Fall back to reference equality when no ID is assigned yet
        return super.equals(obj);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }
}
package com.ecommerce.deployment.model;

import java.time.LocalDateTime;

/**
 * Represents a deployment record in the deployment history.
 * Contains information about a specific deployment or rollback operation.
 */
public class DeploymentRecord {
    
    /**
     * The version that was deployed or rolled back to
     */
    private String version;
    
    /**
     * The environment where the deployment occurred
     */
    private String environment;
    
    /**
     * Timestamp of when the deployment or rollback occurred
     */
    private LocalDateTime timestamp;
    
    /**
     * Type of operation (DEPLOY, ROLLBACK)
     */
    private String operationType;
    
    /**
     * Description or message about the deployment
     */
    private String message;
    
    /**
     * Default constructor
     */
    public DeploymentRecord() {
        // Default constructor
    }
    
    /**
     * Full constructor
     * 
     * @param version the version
     * @param environment the environment
     * @param timestamp the timestamp
     * @param operationType the operation type
     * @param message the message
     */
    public DeploymentRecord(String version, String environment, LocalDateTime timestamp, 
                           String operationType, String message) {
        this.version = version;
        this.environment = environment;
        this.timestamp = timestamp;
        this.operationType = operationType;
        this.message = message;
    }
    
    /**
     * Gets the version
     * 
     * @return the version
     */
    public String getVersion() {
        return version;
    }
    
    /**
     * Sets the version
     * 
     * @param version the version
     */
    public void setVersion(String version) {
        this.version = version;
    }
    
    /**
     * Gets the environment
     * 
     * @return the environment
     */
    public String getEnvironment() {
        return environment;
    }
    
    /**
     * Sets the environment
     * 
     * @param environment the environment
     */
    public void setEnvironment(String environment) {
        this.environment = environment;
    }
    
    /**
     * Gets the timestamp
     * 
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Sets the timestamp
     * 
     * @param timestamp the timestamp
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    /**
     * Gets the operation type
     * 
     * @return the operation type
     */
    public String getOperationType() {
        return operationType;
    }
    
    /**
     * Sets the operation type
     * 
     * @param operationType the operation type
     */
    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }
    
    /**
     * Gets the message
     * 
     * @return the message
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Sets the message
     * 
     * @param message the message
     */
    public void setMessage(String message) {
        this.message = message;
    }
    
    @Override
    public String toString() {
        return "DeploymentRecord{" +
                "version='" + version + '\'' +
                ", environment='" + environment + '\'' +
                ", timestamp=" + timestamp +
                ", operationType='" + operationType + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
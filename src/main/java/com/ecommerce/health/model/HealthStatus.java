package com.ecommerce.health.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Model class representing the health status of a component in the system.
 * Used to store health information including status (UP/DOWN), details, and metrics.
 */
public class HealthStatus {
    
    /**
     * Status constants for health indication
     */
    public static final String UP = "UP";
    public static final String DOWN = "DOWN";
    public static final String UNKNOWN = "UNKNOWN";
    
    private String status;
    private String componentName;
    private Map<String, Object> details;
    private long timestamp;

    /**
     * Default constructor initializes with UNKNOWN status and current timestamp
     */
    public HealthStatus() {
        this.status = UNKNOWN;
        this.details = new HashMap<>();
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Constructor with status and component name
     * 
     * @param status The health status (UP/DOWN/UNKNOWN)
     * @param componentName The name of the component
     */
    public HealthStatus(String status, String componentName) {
        this.status = status;
        this.componentName = componentName;
        this.details = new HashMap<>();
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * Add a detail to the health status
     * 
     * @param key The key for the detail
     * @param value The value of the detail
     * @return This HealthStatus instance for method chaining
     */
    public HealthStatus addDetail(String key, Object value) {
        this.details.put(key, value);
        return this;
    }
    
    /**
     * Convert the health status to a map representation
     * This is useful when returning health data via REST endpoints
     * 
     * @return Map representation of the health status
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        map.put("componentName", componentName);
        map.put("timestamp", timestamp);
        map.put("details", details);
        map.put("healthy", UP.equals(status));
        return map;
    }

    // Getters and setters
    
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    /**
     * Determine if the status is healthy (UP)
     * 
     * @return true if the status is UP, false otherwise
     */
    public boolean isHealthy() {
        return UP.equals(status);
    }
    
    /**
     * Factory method to create an UP status
     * 
     * @param componentName The name of the component
     * @return A new HealthStatus with UP status
     */
    public static HealthStatus up(String componentName) {
        return new HealthStatus(UP, componentName);
    }
    
    /**
     * Factory method to create a DOWN status
     * 
     * @param componentName The name of the component
     * @return A new HealthStatus with DOWN status
     */
    public static HealthStatus down(String componentName) {
        return new HealthStatus(DOWN, componentName);
    }
    
    /**
     * Factory method to create an UNKNOWN status
     * 
     * @param componentName The name of the component
     * @return A new HealthStatus with UNKNOWN status
     */
    public static HealthStatus unknown(String componentName) {
        return new HealthStatus(UNKNOWN, componentName);
    }
}
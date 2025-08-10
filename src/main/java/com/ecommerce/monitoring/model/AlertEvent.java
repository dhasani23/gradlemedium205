package com.ecommerce.monitoring.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Model class representing an alert event in the monitoring system.
 * Contains information about the alert type, message, severity, and timing.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertEvent {
    
    /**
     * Alert type identifier (e.g., "high-cpu", "memory-usage", "response-time")
     */
    private String alertType;
    
    /**
     * Detailed message describing the alert condition
     */
    private String message;
    
    /**
     * Severity level of the alert
     */
    private AlertSeverity severity;
    
    /**
     * Timestamp when the alert was triggered
     */
    private LocalDateTime timestamp;
    
    /**
     * The metric value that triggered the alert
     */
    private Double triggerValue;
    
    /**
     * The threshold value that was exceeded
     */
    private Double thresholdValue;
    
    /**
     * Enumeration of alert severity levels
     */
    public enum AlertSeverity {
        INFO,
        WARNING,
        CRITICAL
    }
}
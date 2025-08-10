package com.ecommerce.monitoring.service;

import com.ecommerce.monitoring.collector.PerformanceMetricsCollector;
import com.ecommerce.monitoring.model.AlertEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service responsible for triggering alerts based on metric thresholds and system conditions.
 * Monitors various performance metrics and generates alerts when thresholds are exceeded.
 */
@Service
public class AlertingService {
    
    private static final Logger logger = LoggerFactory.getLogger(AlertingService.class);
    
    /**
     * Performance metrics collector for threshold monitoring
     */
    private final PerformanceMetricsCollector performanceCollector;
    
    /**
     * Map of alert thresholds for different metrics
     */
    private final Map<String, Double> alertThresholds;
    
    /**
     * History of triggered alerts
     */
    private final List<AlertEvent> alertHistory;
    
    /**
     * Maximum size of the alert history list
     */
    private static final int MAX_ALERT_HISTORY_SIZE = 1000;
    
    /**
     * Constructor for AlertingService
     * 
     * @param performanceCollector The performance metrics collector to monitor
     */
    @Autowired
    public AlertingService(PerformanceMetricsCollector performanceCollector) {
        this.performanceCollector = performanceCollector;
        this.alertThresholds = new ConcurrentHashMap<>();
        this.alertHistory = Collections.synchronizedList(new ArrayList<>());
        
        // Initialize with default thresholds
        initializeDefaultThresholds();
    }
    
    /**
     * Sets up default threshold values for common metrics
     */
    @PostConstruct
    private void initializeDefaultThresholds() {
        // Response time thresholds (in milliseconds)
        alertThresholds.put("response.time.p95", 500.0);  // 95th percentile response time
        alertThresholds.put("response.time.p99", 1000.0); // 99th percentile response time
        
        // Error rate thresholds (in percentage)
        alertThresholds.put("error.rate.global", 5.0);    // Global error rate
        alertThresholds.put("error.rate.critical", 1.0);  // Critical endpoints error rate
        
        // Request volume thresholds
        alertThresholds.put("requests.per.minute", 10000.0);
        
        logger.info("Default alert thresholds initialized: {}", alertThresholds);
    }
    
    /**
     * Configures alert threshold for a specific metric
     * 
     * @param metricName The name of the metric
     * @param threshold The threshold value to set
     */
    public void configureThreshold(String metricName, Double threshold) {
        if (metricName == null || metricName.trim().isEmpty()) {
            throw new IllegalArgumentException("Metric name cannot be null or empty");
        }
        
        if (threshold == null) {
            throw new IllegalArgumentException("Threshold cannot be null");
        }
        
        logger.info("Setting alert threshold: {} = {}", metricName, threshold);
        alertThresholds.put(metricName, threshold);
    }
    
    /**
     * Scheduled method that checks all metrics against configured thresholds
     */
    @Scheduled(fixedDelay = 60000) // Run every minute
    public void checkThresholds() {
        logger.debug("Checking metrics against thresholds");
        
        try {
            Map<String, Object> performanceReport = performanceCollector.getPerformanceReport();
            
            // Check response time thresholds
            checkResponseTimeThresholds(performanceReport);
            
            // Check error rate thresholds
            checkErrorRateThresholds(performanceReport);
            
            // Check request volume thresholds
            checkRequestVolumeThresholds(performanceReport);
            
            // Additional checks can be added here
            
        } catch (Exception e) {
            logger.error("Error while checking metric thresholds", e);
            triggerAlert("system.error", "Failed to check metrics: " + e.getMessage());
        }
    }
    
    /**
     * Checks response time metrics against thresholds
     * 
     * @param report The performance metrics report
     */
    @SuppressWarnings("unchecked")
    private void checkResponseTimeThresholds(Map<String, Object> report) {
        try {
            if (report.containsKey("responseTime")) {
                Map<String, Object> timing = (Map<String, Object>) report.get("responseTime");
                
                // Check P95 response time
                if (timing.containsKey("p95")) {
                    double p95Value = ((Number) timing.get("p95")).doubleValue();
                    Double threshold = alertThresholds.get("response.time.p95");
                    
                    if (threshold != null && p95Value > threshold) {
                        triggerAlert(
                            "response.time.high.p95", 
                            String.format("P95 response time (%.2f ms) exceeds threshold (%.2f ms)", 
                                p95Value, threshold),
                            AlertEvent.AlertSeverity.WARNING,
                            p95Value,
                            threshold
                        );
                    }
                }
                
                // Check P99 response time
                if (timing.containsKey("p99")) {
                    double p99Value = ((Number) timing.get("p99")).doubleValue();
                    Double threshold = alertThresholds.get("response.time.p99");
                    
                    if (threshold != null && p99Value > threshold) {
                        triggerAlert(
                            "response.time.high.p99", 
                            String.format("P99 response time (%.2f ms) exceeds threshold (%.2f ms)", 
                                p99Value, threshold),
                            AlertEvent.AlertSeverity.CRITICAL,
                            p99Value,
                            threshold
                        );
                    }
                }
            }
        } catch (ClassCastException e) {
            logger.error("Error processing response time metrics", e);
        }
    }
    
    /**
     * Checks error rate metrics against thresholds
     * 
     * @param report The performance metrics report
     */
    @SuppressWarnings("unchecked")
    private void checkErrorRateThresholds(Map<String, Object> report) {
        try {
            // Calculate global error rate
            if (report.containsKey("endpoints")) {
                Map<String, Object> endpoints = (Map<String, Object>) report.get("endpoints");
                
                double totalRequests = 0;
                double totalErrors = 0;
                
                for (Object endpointData : endpoints.values()) {
                    Map<String, Object> data = (Map<String, Object>) endpointData;
                    totalRequests += ((Number) data.getOrDefault("requests", 0)).doubleValue();
                    totalErrors += ((Number) data.getOrDefault("errors", 0)).doubleValue();
                }
                
                if (totalRequests > 0) {
                    double globalErrorRate = (totalErrors / totalRequests) * 100.0;
                    Double threshold = alertThresholds.get("error.rate.global");
                    
                    if (threshold != null && globalErrorRate > threshold) {
                        triggerAlert(
                            "error.rate.high.global", 
                            String.format("Global error rate (%.2f%%) exceeds threshold (%.2f%%)", 
                                globalErrorRate, threshold),
                            AlertEvent.AlertSeverity.CRITICAL,
                            globalErrorRate,
                            threshold
                        );
                    }
                }
                
                // Check critical endpoints separately
                // FIXME: Add logic to identify critical endpoints dynamically
                Set<String> criticalEndpoints = new HashSet<>(Arrays.asList(
                    "/api/orders", "/api/payments", "/api/auth"
                ));
                
                for (Map.Entry<String, Object> entry : endpoints.entrySet()) {
                    String endpoint = entry.getKey();
                    
                    if (criticalEndpoints.contains(endpoint)) {
                        Map<String, Object> data = (Map<String, Object>) entry.getValue();
                        double errorRate = ((Number) data.getOrDefault("errorRate", 0)).doubleValue();
                        Double threshold = alertThresholds.get("error.rate.critical");
                        
                        if (threshold != null && errorRate > threshold) {
                            triggerAlert(
                                "error.rate.critical.endpoint", 
                                String.format("Error rate for critical endpoint %s (%.2f%%) exceeds threshold (%.2f%%)", 
                                    endpoint, errorRate, threshold),
                                AlertEvent.AlertSeverity.CRITICAL,
                                errorRate,
                                threshold
                            );
                        }
                    }
                }
            }
        } catch (ClassCastException | NullPointerException e) {
            logger.error("Error processing error rate metrics", e);
        }
    }
    
    /**
     * Checks request volume metrics against thresholds
     * 
     * @param report The performance metrics report
     */
    private void checkRequestVolumeThresholds(Map<String, Object> report) {
        try {
            if (report.containsKey("totalRequests")) {
                double totalRequests = ((Number) report.get("totalRequests")).doubleValue();
                
                // TODO: Calculate requests per minute based on time window
                // For now, assuming the report represents roughly a one-minute window
                Double threshold = alertThresholds.get("requests.per.minute");
                
                if (threshold != null && totalRequests > threshold) {
                    triggerAlert(
                        "high.request.volume", 
                        String.format("Request volume (%.0f per minute) exceeds threshold (%.0f)", 
                            totalRequests, threshold),
                        AlertEvent.AlertSeverity.WARNING,
                        totalRequests,
                        threshold
                    );
                }
            }
        } catch (ClassCastException e) {
            logger.error("Error processing request volume metrics", e);
        }
    }
    
    /**
     * Triggers a simple alert with specified type and message
     * 
     * @param alertType The type of alert
     * @param message The alert message
     */
    public void triggerAlert(String alertType, String message) {
        triggerAlert(alertType, message, AlertEvent.AlertSeverity.WARNING, null, null);
    }
    
    /**
     * Triggers an alert with detailed information
     * 
     * @param alertType The type of alert
     * @param message The alert message
     * @param severity The severity level of the alert
     * @param triggerValue The value that triggered the alert (optional)
     * @param thresholdValue The threshold value that was exceeded (optional)
     */
    public void triggerAlert(String alertType, String message, AlertEvent.AlertSeverity severity, 
                             Double triggerValue, Double thresholdValue) {
        
        AlertEvent event = AlertEvent.builder()
                .alertType(alertType)
                .message(message)
                .severity(severity)
                .timestamp(LocalDateTime.now())
                .triggerValue(triggerValue)
                .thresholdValue(thresholdValue)
                .build();
        
        // Add to history, maintaining maximum size
        synchronized (alertHistory) {
            alertHistory.add(event);
            if (alertHistory.size() > MAX_ALERT_HISTORY_SIZE) {
                alertHistory.remove(0);
            }
        }
        
        // Log the alert
        switch (severity) {
            case INFO:
                logger.info("ALERT [{}]: {}", alertType, message);
                break;
            case WARNING:
                logger.warn("ALERT [{}]: {}", alertType, message);
                break;
            case CRITICAL:
                logger.error("ALERT [{}]: {}", alertType, message);
                break;
        }
        
        // TODO: Implement notification dispatch to other systems
        // FIXME: Consider rate limiting alerts to prevent alert storms
    }
    
    /**
     * Gets a copy of the current alert history
     * 
     * @return List of alert events
     */
    public List<AlertEvent> getAlertHistory() {
        synchronized (alertHistory) {
            return new ArrayList<>(alertHistory);
        }
    }
    
    /**
     * Gets filtered alert history by alert type
     * 
     * @param alertType The type of alerts to filter
     * @return Filtered list of alert events
     */
    public List<AlertEvent> getAlertHistoryByType(String alertType) {
        synchronized (alertHistory) {
            return alertHistory.stream()
                    .filter(event -> event.getAlertType().equals(alertType))
                    .collect(Collectors.toList());
        }
    }
    
    /**
     * Gets filtered alert history by severity level
     * 
     * @param severity The severity level to filter
     * @return Filtered list of alert events
     */
    public List<AlertEvent> getAlertHistoryBySeverity(AlertEvent.AlertSeverity severity) {
        synchronized (alertHistory) {
            return alertHistory.stream()
                    .filter(event -> event.getSeverity() == severity)
                    .collect(Collectors.toList());
        }
    }
    
    /**
     * Gets the current alert thresholds
     * 
     * @return Map of metric names to threshold values
     */
    public Map<String, Double> getAlertThresholds() {
        return new HashMap<>(alertThresholds);
    }
}
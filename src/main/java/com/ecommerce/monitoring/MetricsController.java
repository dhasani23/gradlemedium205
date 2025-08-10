package com.ecommerce.monitoring;

import com.ecommerce.monitoring.service.MetricsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller providing application metrics and monitoring endpoints.
 * Exposes REST endpoints for accessing various metrics about the application's performance,
 * business operations, and system resources.
 */
@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final MetricsService metricsService;

    @Autowired
    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    /**
     * Returns performance metrics for the application including response times,
     * request counts, error rates, etc.
     *
     * @return ResponseEntity containing performance metrics
     */
    @GetMapping("/performance")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics() {
        try {
            Map<String, Object> metrics = metricsService.getPerformanceMetrics();
            
            // Add timestamp to response
            metrics.put("timestamp", System.currentTimeMillis());
            
            return new ResponseEntity<>(metrics, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve performance metrics");
            errorResponse.put("message", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns business metrics and KPIs including order counts, user registrations,
     * conversion rates, etc.
     *
     * @return ResponseEntity containing business metrics
     */
    @GetMapping("/business")
    public ResponseEntity<Map<String, Object>> getBusinessMetrics() {
        try {
            Map<String, Object> metrics = metricsService.getBusinessMetrics();
            
            // Add timestamp to response
            metrics.put("timestamp", System.currentTimeMillis());
            
            return new ResponseEntity<>(metrics, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve business metrics");
            errorResponse.put("message", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Returns system-level metrics like CPU, memory usage, JVM statistics, etc.
     *
     * @return ResponseEntity containing system metrics
     */
    @GetMapping("/system")
    public ResponseEntity<Map<String, Object>> getSystemMetrics() {
        try {
            Map<String, Object> metrics = metricsService.getSystemMetrics();
            
            // Add timestamp to response
            metrics.put("timestamp", System.currentTimeMillis());
            
            return new ResponseEntity<>(metrics, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve system metrics");
            errorResponse.put("message", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Resets collected metrics. This is an admin endpoint and requires
     * appropriate authorization.
     *
     * @return ResponseEntity containing the result of the operation
     */
    @PostMapping("/reset")
    @PreAuthorize("hasRole('ADMIN')")  // Only allow admins to reset metrics
    public ResponseEntity<String> resetMetrics() {
        try {
            String result = metricsService.resetMetrics();
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to reset metrics: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Returns all available metrics in a single request.
     * This is a convenience endpoint that aggregates performance, business,
     * and system metrics.
     *
     * @return ResponseEntity containing all metrics
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllMetrics() {
        try {
            Map<String, Object> allMetrics = new HashMap<>();
            
            // Get metrics from all categories
            Map<String, Object> performanceMetrics = metricsService.getPerformanceMetrics();
            Map<String, Object> businessMetrics = metricsService.getBusinessMetrics();
            Map<String, Object> systemMetrics = metricsService.getSystemMetrics();
            
            // Add them to response with category prefixes
            performanceMetrics.forEach((key, value) -> allMetrics.put("performance." + key, value));
            businessMetrics.forEach((key, value) -> allMetrics.put("business." + key, value));
            systemMetrics.forEach((key, value) -> allMetrics.put("system." + key, value));
            
            // Add timestamp to response
            allMetrics.put("timestamp", System.currentTimeMillis());
            
            return new ResponseEntity<>(allMetrics, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve metrics");
            errorResponse.put("message", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Health check endpoint that provides basic application health information.
     * This is a simplified endpoint for external monitoring systems.
     *
     * @return ResponseEntity containing health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealthMetrics() {
        Map<String, Object> healthMetrics = new HashMap<>();
        healthMetrics.put("status", "UP");
        healthMetrics.put("timestamp", System.currentTimeMillis());
        
        // Add JVM uptime from system metrics
        try {
            Map<String, Object> systemMetrics = metricsService.getSystemMetrics();
            healthMetrics.put("uptime", systemMetrics.get("jvm.uptime.formatted"));
        } catch (Exception e) {
            healthMetrics.put("uptime", "Unknown");
        }
        
        return new ResponseEntity<>(healthMetrics, HttpStatus.OK);
    }
}
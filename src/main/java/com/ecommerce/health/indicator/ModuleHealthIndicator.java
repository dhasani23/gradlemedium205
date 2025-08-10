package com.ecommerce.health.indicator;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Custom health indicator that checks the health status of individual modules.
 * This class implements the Spring HealthIndicator interface and provides methods
 * to check module connectivity and retrieve basic metrics.
 */
public class ModuleHealthIndicator implements HealthIndicator {

    private static final Logger logger = LoggerFactory.getLogger(ModuleHealthIndicator.class);
    
    private final String moduleName;
    private final String moduleEndpoint;
    private final RestTemplate restTemplate;
    
    /**
     * Timeout for connection attempts in milliseconds
     */
    private static final int CONNECTION_TIMEOUT = 5000;
    
    /**
     * Last status cache timeout (30 seconds)
     */
    private static final long STATUS_CACHE_TIMEOUT = TimeUnit.SECONDS.toMillis(30);
    
    /**
     * Cached health status
     */
    private Health cachedHealth;
    
    /**
     * Timestamp when the health status was last checked
     */
    private long lastCheckedTimestamp;

    /**
     * Constructor for ModuleHealthIndicator
     *
     * @param moduleName Name of the module being monitored
     * @param moduleEndpoint Health endpoint URL for the module
     */
    public ModuleHealthIndicator(String moduleName, String moduleEndpoint) {
        this.moduleName = moduleName;
        this.moduleEndpoint = moduleEndpoint;
        this.restTemplate = new RestTemplate();
        this.lastCheckedTimestamp = 0;
    }

    /**
     * Performs health check for the assigned module
     * 
     * @return Health object containing status and details
     */
    @Override
    public Health health() {
        // Check if we have a valid cached result to avoid excessive checks
        if (cachedHealth != null && 
            System.currentTimeMillis() - lastCheckedTimestamp < STATUS_CACHE_TIMEOUT) {
            logger.debug("Returning cached health status for module: {}", moduleName);
            return cachedHealth;
        }
        
        logger.debug("Checking health for module: {}", moduleName);
        
        try {
            // Check if module is reachable
            boolean isConnected = checkModuleConnectivity();
            
            Health.Builder builder = isConnected ? Health.up() : Health.down();
            builder.withDetail("module", moduleName);
            builder.withDetail("endpoint", moduleEndpoint);
            builder.withDetail("connected", isConnected);
            builder.withDetail("timestamp", System.currentTimeMillis());
            
            if (isConnected) {
                // Try to get additional metrics if the module is reachable
                try {
                    Map<String, Object> metrics = getModuleMetrics();
                    builder.withDetails(metrics);
                } catch (Exception e) {
                    logger.warn("Failed to retrieve metrics for module {}: {}", 
                                moduleName, e.getMessage());
                    builder.withDetail("metricsAvailable", false);
                    builder.withDetail("metricsError", e.getMessage());
                }
            } else {
                builder.withDetail("error", "Module is not reachable");
            }
            
            // Cache the result
            cachedHealth = builder.build();
            lastCheckedTimestamp = System.currentTimeMillis();
            
            return cachedHealth;
        } catch (Exception e) {
            logger.error("Error checking health for module {}", moduleName, e);
            
            // Create error health status
            Health.Builder builder = Health.down();
            builder.withDetail("module", moduleName);
            builder.withDetail("endpoint", moduleEndpoint);
            builder.withDetail("error", e.getMessage());
            builder.withDetail("errorType", e.getClass().getName());
            builder.withDetail("timestamp", System.currentTimeMillis());
            
            // Cache the error result
            cachedHealth = builder.build();
            lastCheckedTimestamp = System.currentTimeMillis();
            
            return cachedHealth;
        }
    }
    
    /**
     * Checks if the module is reachable and responding
     * 
     * @return true if the module is reachable, false otherwise
     */
    public boolean checkModuleConnectivity() {
        try {
            // First try using RestTemplate to get more detailed information
            try {
                logger.debug("Checking connectivity for module {} at endpoint {}", 
                            moduleName, moduleEndpoint);
                
                ResponseEntity<String> response = restTemplate.getForEntity(moduleEndpoint, String.class);
                boolean isSuccess = response.getStatusCode().is2xxSuccessful();
                
                if (isSuccess) {
                    logger.debug("Successfully connected to module {} with status code {}", 
                                moduleName, response.getStatusCodeValue());
                } else {
                    logger.warn("Received non-successful status code {} from module {}", 
                               response.getStatusCodeValue(), moduleName);
                }
                
                return isSuccess;
            } catch (RestClientException e) {
                logger.warn("RestTemplate error for module {}: {}", moduleName, e.getMessage());
                
                // Fall back to a simple HTTP connection check
                return performSimpleConnectivityCheck();
            }
        } catch (Exception e) {
            logger.error("Error checking connectivity for module {}", moduleName, e);
            return false;
        }
    }
    
    /**
     * Fallback method to check connectivity using basic HTTP connection
     * 
     * @return true if connection can be established, false otherwise
     */
    private boolean performSimpleConnectivityCheck() {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(moduleEndpoint);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(CONNECTION_TIMEOUT);
            connection.setReadTimeout(CONNECTION_TIMEOUT);
            connection.setRequestMethod("GET");
            
            int responseCode = connection.getResponseCode();
            boolean isSuccess = responseCode >= 200 && responseCode < 300;
            
            logger.debug("Simple connectivity check for module {} returned status code {}", 
                        moduleName, responseCode);
            
            return isSuccess;
        } catch (IOException e) {
            logger.warn("Failed to connect to module {}: {}", moduleName, e.getMessage());
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Retrieves basic metrics from the module
     * 
     * @return Map of metric name to value
     */
    public Map<String, Object> getModuleMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            // Try to get metrics from the actuator endpoint if available
            String metricsEndpoint = moduleEndpoint;
            
            // If the endpoint doesn't end with /metrics, adjust it
            if (!metricsEndpoint.endsWith("/metrics")) {
                // Remove /health if present
                if (metricsEndpoint.endsWith("/health")) {
                    metricsEndpoint = metricsEndpoint.substring(0, metricsEndpoint.length() - 7);
                }
                // Add /metrics
                if (!metricsEndpoint.endsWith("/")) {
                    metricsEndpoint += "/";
                }
                metricsEndpoint += "metrics";
            }
            
            logger.debug("Retrieving metrics for module {} from {}", moduleName, metricsEndpoint);
            
            // Try to get metrics - this might return different formats depending on the module
            ResponseEntity<Map> response = restTemplate.getForEntity(metricsEndpoint, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Add all metrics from the response
                metrics.putAll(response.getBody());
                
                // Add success indicator
                metrics.put("metricsAvailable", true);
                metrics.put("timestamp", System.currentTimeMillis());
            } else {
                // Metrics endpoint responded but didn't return valid data
                logger.warn("Metrics endpoint for module {} returned status code {}", 
                           moduleName, response.getStatusCodeValue());
                metrics.put("metricsAvailable", false);
                metrics.put("statusCode", response.getStatusCodeValue());
            }
        } catch (Exception e) {
            // Failed to get metrics
            logger.warn("Failed to retrieve metrics for module {}: {}", 
                       moduleName, e.getMessage());
            
            // Add basic information about the failure
            metrics.put("metricsAvailable", false);
            metrics.put("error", e.getMessage());
            metrics.put("errorType", e.getClass().getSimpleName());
        }
        
        // Add some basic metrics that we can calculate locally
        metrics.put("module", moduleName);
        metrics.put("checkTimestamp", System.currentTimeMillis());
        
        // Add connection latency measurement
        try {
            long startTime = System.currentTimeMillis();
            boolean connected = performSimpleConnectivityCheck();
            long endTime = System.currentTimeMillis();
            
            metrics.put("connectionLatencyMs", endTime - startTime);
            metrics.put("connected", connected);
        } catch (Exception e) {
            logger.warn("Error measuring connection latency for module {}", moduleName, e);
        }
        
        return metrics;
    }
    
    /**
     * Get the name of the module being monitored
     * 
     * @return Module name
     */
    public String getModuleName() {
        return moduleName;
    }
    
    /**
     * Get the health endpoint URL for the module
     * 
     * @return Module endpoint URL
     */
    public String getModuleEndpoint() {
        return moduleEndpoint;
    }
    
    /**
     * Reset cached health status to force a fresh check
     */
    public void resetCache() {
        this.cachedHealth = null;
        this.lastCheckedTimestamp = 0;
        logger.debug("Reset health cache for module {}", moduleName);
    }
}
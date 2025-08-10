package com.ecommerce.health.service;

import com.ecommerce.health.indicator.AwsHealthIndicator;
import com.ecommerce.health.indicator.DatabaseHealthIndicator;
import com.ecommerce.health.indicator.ModuleHealthIndicator;
import com.ecommerce.health.model.HealthStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service that performs comprehensive health checks across all modules and external dependencies.
 * This service aggregates health information from various components and provides a consolidated view.
 */
@Service
public class HealthCheckService {

    private static final Logger logger = LoggerFactory.getLogger(HealthCheckService.class);
    
    /**
     * Cache timeout in milliseconds (5 minutes)
     */
    private static final long CACHE_TIMEOUT = TimeUnit.MINUTES.toMillis(5);
    
    /**
     * Health status cache to avoid excessive health checks
     */
    private final Map<String, CachedHealthStatus> healthCache = new ConcurrentHashMap<>();
    
    private final List<ModuleHealthIndicator> moduleHealthIndicators;
    private final DatabaseHealthIndicator databaseHealthIndicator;
    private final AwsHealthIndicator awsHealthIndicator;

    /**
     * Constructor that injects the required dependencies
     * 
     * @param moduleHealthIndicators List of module health indicators
     * @param databaseHealthIndicator Database health indicator
     * @param awsHealthIndicator AWS services health indicator
     */
    @Autowired
    public HealthCheckService(
            List<ModuleHealthIndicator> moduleHealthIndicators,
            DatabaseHealthIndicator databaseHealthIndicator,
            AwsHealthIndicator awsHealthIndicator) {
        this.moduleHealthIndicators = moduleHealthIndicators;
        this.databaseHealthIndicator = databaseHealthIndicator;
        this.awsHealthIndicator = awsHealthIndicator;
    }
    
    /**
     * Performs a comprehensive health check across all components
     * 
     * @return Map containing health status information
     */
    public Map<String, Object> performOverallHealthCheck() {
        logger.debug("Performing overall health check");
        
        // Check if we have a valid cached result
        CachedHealthStatus cachedResult = healthCache.get("overall");
        if (cachedResult != null && !cachedResult.isExpired()) {
            logger.debug("Returning cached overall health status");
            return cachedResult.getHealthStatus().toMap();
        }
        
        try {
            HealthStatus overallStatus = new HealthStatus(HealthStatus.UP, "EcommerceApplication");
            overallStatus.addDetail("version", getApplicationVersion());
            overallStatus.addDetail("startTime", getApplicationStartTime());
            
            // Check module health
            Map<String, HealthStatus> moduleStatuses = checkAllModules();
            boolean allModulesHealthy = moduleStatuses.values().stream()
                    .allMatch(HealthStatus::isHealthy);
                    
            // Check database health
            HealthStatus dbStatus = checkDatabaseHealth();
            
            // Check AWS services health
            HealthStatus awsStatus = checkAwsHealth();
            
            // Determine overall health status
            boolean isHealthy = allModulesHealthy && 
                                dbStatus.isHealthy() && 
                                awsStatus.isHealthy();
            
            // Update overall status
            if (!isHealthy) {
                overallStatus.setStatus(HealthStatus.DOWN);
            }
            
            // Add module statuses
            overallStatus.addDetail("modules", moduleStatuses.values().stream()
                    .map(HealthStatus::toMap)
                    .collect(Collectors.toList()));
                    
            // Add database status
            overallStatus.addDetail("database", dbStatus.toMap());
            
            // Add AWS status
            overallStatus.addDetail("aws", awsStatus.toMap());
            
            // Cache the result
            healthCache.put("overall", new CachedHealthStatus(overallStatus));
            
            return overallStatus.toMap();
        } catch (Exception e) {
            logger.error("Error performing overall health check", e);
            
            HealthStatus errorStatus = HealthStatus.down("EcommerceApplication");
            errorStatus.addDetail("error", e.getMessage());
            errorStatus.addDetail("errorType", e.getClass().getName());
            
            return errorStatus.toMap();
        }
    }
    
    /**
     * Checks the health status of a specific module
     * 
     * @param moduleName The name of the module to check
     * @return Map containing module health status
     */
    public Map<String, Object> checkModuleHealth(String moduleName) {
        logger.debug("Checking health for module: {}", moduleName);
        
        // Check if we have a valid cached result
        String cacheKey = "module:" + moduleName;
        CachedHealthStatus cachedResult = healthCache.get(cacheKey);
        if (cachedResult != null && !cachedResult.isExpired()) {
            logger.debug("Returning cached health status for module: {}", moduleName);
            return cachedResult.getHealthStatus().toMap();
        }
        
        // Find the health indicator for the specified module
        ModuleHealthIndicator indicator = moduleHealthIndicators.stream()
                .filter(i -> moduleName.equalsIgnoreCase(i.getModuleName()))
                .findFirst()
                .orElse(null);
                
        if (indicator == null) {
            logger.warn("No health indicator found for module: {}", moduleName);
            HealthStatus notFoundStatus = HealthStatus.unknown(moduleName);
            notFoundStatus.addDetail("error", "Module not found or no health indicator available");
            return notFoundStatus.toMap();
        }
        
        try {
            // Get health status from the indicator
            Health health = indicator.health();
            
            // Create HealthStatus from the Health object
            HealthStatus status = new HealthStatus(
                health.getStatus().getCode(),
                moduleName
            );
            
            // Add details from the Health object
            status.getDetails().putAll(health.getDetails());
            
            // Add module metrics
            Map<String, Object> metrics = indicator.getModuleMetrics();
            if (metrics != null && !metrics.isEmpty()) {
                status.addDetail("metrics", metrics);
            }
            
            // Cache the result
            healthCache.put(cacheKey, new CachedHealthStatus(status));
            
            return status.toMap();
        } catch (Exception e) {
            logger.error("Error checking health for module: {}", moduleName, e);
            
            HealthStatus errorStatus = HealthStatus.down(moduleName);
            errorStatus.addDetail("error", e.getMessage());
            errorStatus.addDetail("errorType", e.getClass().getName());
            
            return errorStatus.toMap();
        }
    }
    
    /**
     * Checks health of external dependencies
     * 
     * @return Map of dependency name to health status
     */
    public Map<String, Map<String, Object>> checkExternalDependencies() {
        logger.debug("Checking external dependencies health");
        
        // Check if we have a valid cached result
        CachedHealthStatus cachedResult = healthCache.get("external");
        if (cachedResult != null && !cachedResult.isExpired()) {
            logger.debug("Returning cached external dependencies health status");
            
            @SuppressWarnings("unchecked")
            Map<String, Map<String, Object>> cachedMap = 
                (Map<String, Map<String, Object>>) cachedResult.getHealthStatus().getDetails().get("dependencies");
                
            return cachedMap != null ? cachedMap : new HashMap<>();
        }
        
        Map<String, Map<String, Object>> result = new HashMap<>();
        
        try {
            // Check database health
            HealthStatus dbStatus = checkDatabaseHealth();
            result.put("database", dbStatus.toMap());
            
            // Check AWS services health
            HealthStatus awsStatus = checkAwsHealth();
            result.put("aws", awsStatus.toMap());
            
            // Check individual AWS services
            if (awsStatus.isHealthy()) {
                // Check DynamoDB
                boolean dynamoDbHealthy = awsHealthIndicator.checkDynamoDbHealth();
                HealthStatus dynamoDbStatus = dynamoDbHealthy ? 
                    HealthStatus.up("DynamoDB") : HealthStatus.down("DynamoDB");
                result.put("dynamodb", dynamoDbStatus.toMap());
                
                // Check SNS
                boolean snsHealthy = awsHealthIndicator.checkSnsHealth();
                HealthStatus snsStatus = snsHealthy ? 
                    HealthStatus.up("SNS") : HealthStatus.down("SNS");
                result.put("sns", snsStatus.toMap());
                
                // Check SQS
                boolean sqsHealthy = awsHealthIndicator.checkSqsHealth();
                HealthStatus sqsStatus = sqsHealthy ? 
                    HealthStatus.up("SQS") : HealthStatus.down("SQS");
                result.put("sqs", sqsStatus.toMap());
            }
            
            // Cache the result
            HealthStatus externalStatus = new HealthStatus(HealthStatus.UP, "ExternalDependencies");
            externalStatus.addDetail("dependencies", result);
            healthCache.put("external", new CachedHealthStatus(externalStatus));
            
            return result;
        } catch (Exception e) {
            logger.error("Error checking external dependencies health", e);
            
            // Create error result
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("status", HealthStatus.DOWN);
            errorMap.put("error", e.getMessage());
            errorMap.put("timestamp", System.currentTimeMillis());
            
            result.put("error", errorMap);
            return result;
        }
    }
    
    /**
     * Reset all health status caches
     */
    public void resetCache() {
        logger.info("Resetting all health status caches");
        healthCache.clear();
    }
    
    /**
     * Check health of all modules
     * 
     * @return Map of module name to health status
     */
    private Map<String, HealthStatus> checkAllModules() {
        Map<String, HealthStatus> result = new HashMap<>();
        
        for (ModuleHealthIndicator indicator : moduleHealthIndicators) {
            String moduleName = indicator.getModuleName();
            try {
                Health health = indicator.health();
                
                HealthStatus status = new HealthStatus(
                    health.getStatus().getCode(),
                    moduleName
                );
                
                // Add details from Health object
                status.getDetails().putAll(health.getDetails());
                
                // Add module connectivity status
                boolean isConnected = indicator.checkModuleConnectivity();
                status.addDetail("connected", isConnected);
                
                // If not connected, mark as DOWN regardless of reported status
                if (!isConnected && HealthStatus.UP.equals(status.getStatus())) {
                    status.setStatus(HealthStatus.DOWN);
                }
                
                result.put(moduleName, status);
            } catch (Exception e) {
                logger.error("Error checking health for module: {}", moduleName, e);
                
                HealthStatus errorStatus = HealthStatus.down(moduleName);
                errorStatus.addDetail("error", e.getMessage());
                errorStatus.addDetail("errorType", e.getClass().getName());
                
                result.put(moduleName, errorStatus);
            }
        }
        
        return result;
    }
    
    /**
     * Check database health
     * 
     * @return Health status of database
     */
    private HealthStatus checkDatabaseHealth() {
        try {
            Health health = databaseHealthIndicator.health();
            
            HealthStatus status = new HealthStatus(
                health.getStatus().getCode(),
                "Database"
            );
            
            // Add details from Health object
            status.getDetails().putAll(health.getDetails());
            
            // Check connectivity
            boolean connected = databaseHealthIndicator.checkDatabaseConnectivity();
            status.addDetail("connected", connected);
            
            // Measure response time
            long responseTime = databaseHealthIndicator.measureResponseTime();
            status.addDetail("responseTimeMs", responseTime);
            
            // If response time is too high, add warning
            if (responseTime > 1000) {
                status.addDetail("warning", "Database response time is high");
            }
            
            return status;
        } catch (Exception e) {
            logger.error("Error checking database health", e);
            
            HealthStatus errorStatus = HealthStatus.down("Database");
            errorStatus.addDetail("error", e.getMessage());
            errorStatus.addDetail("errorType", e.getClass().getName());
            
            return errorStatus;
        }
    }
    
    /**
     * Check AWS services health
     * 
     * @return Health status of AWS services
     */
    private HealthStatus checkAwsHealth() {
        try {
            Health health = awsHealthIndicator.health();
            
            HealthStatus status = new HealthStatus(
                health.getStatus().getCode(),
                "AWS"
            );
            
            // Add details from Health object
            status.getDetails().putAll(health.getDetails());
            
            return status;
        } catch (Exception e) {
            logger.error("Error checking AWS services health", e);
            
            HealthStatus errorStatus = HealthStatus.down("AWS");
            errorStatus.addDetail("error", e.getMessage());
            errorStatus.addDetail("errorType", e.getClass().getName());
            
            return errorStatus;
        }
    }
    
    /**
     * Get application version
     * 
     * @return Application version string
     */
    private String getApplicationVersion() {
        // TODO: Implement version retrieval from build properties
        return "1.0.0";
    }
    
    /**
     * Get application start time
     * 
     * @return Application start time in milliseconds
     */
    private long getApplicationStartTime() {
        // FIXME: Return actual application start time
        return System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1);
    }
    
    /**
     * Inner class to handle health status caching
     */
    private static class CachedHealthStatus {
        private final HealthStatus healthStatus;
        private final long timestamp;
        
        public CachedHealthStatus(HealthStatus healthStatus) {
            this.healthStatus = healthStatus;
            this.timestamp = System.currentTimeMillis();
        }
        
        public HealthStatus getHealthStatus() {
            return healthStatus;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - timestamp > CACHE_TIMEOUT;
        }
    }
}
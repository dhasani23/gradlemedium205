package com.ecommerce.health;

import com.ecommerce.health.service.HealthCheckService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller providing health check endpoints for monitoring application and module status.
 * These endpoints are used by monitoring systems to check if the application is functioning properly.
 */
@RestController
@RequestMapping("/api/health")
public class HealthCheckController {

    private static final Logger logger = LoggerFactory.getLogger(HealthCheckController.class);
    
    private final HealthCheckService healthCheckService;

    /**
     * Constructor injection for dependencies.
     * 
     * @param healthCheckService Service for performing health checks
     */
    @Autowired
    public HealthCheckController(HealthCheckService healthCheckService) {
        this.healthCheckService = healthCheckService;
    }

    /**
     * Returns the overall health status of the application.
     * This includes a simple UP/DOWN indicator and basic metrics.
     *
     * @return ResponseEntity with overall health status
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getOverallHealth() {
        logger.debug("Processing request for overall health check");
        
        try {
            Map<String, Object> healthStatus = healthCheckService.performOverallHealthCheck();
            
            // Set appropriate HTTP status based on health status
            HttpStatus status = "UP".equals(healthStatus.get("status")) ? 
                HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
            
            return ResponseEntity.status(status).body(healthStatus);
        } catch (Exception e) {
            logger.error("Error while checking overall health", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "DOWN");
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Returns the health status of a specific module.
     * This provides detailed information about a single module's health.
     *
     * @param moduleName The name of the module to check
     * @return ResponseEntity with module-specific health information
     */
    @GetMapping("/{moduleName}")
    public ResponseEntity<Map<String, Object>> getModuleHealth(@PathVariable String moduleName) {
        logger.debug("Processing health check request for module: {}", moduleName);
        
        try {
            Map<String, Object> moduleHealth = healthCheckService.checkModuleHealth(moduleName);
            
            if (moduleHealth == null || moduleHealth.isEmpty()) {
                logger.warn("No health information available for module: {}", moduleName);
                return ResponseEntity.notFound().build();
            }
            
            // Set appropriate HTTP status based on module health status
            HttpStatus status = "UP".equals(moduleHealth.get("status")) ? 
                HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
                
            return ResponseEntity.status(status).body(moduleHealth);
        } catch (Exception e) {
            logger.error("Error checking health for module: {}", moduleName, e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "DOWN");
            errorResponse.put("module", moduleName);
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Returns detailed health information for all components in the system.
     * This includes modules, databases, external services, and dependencies.
     * 
     * @return ResponseEntity with detailed health information for all components
     */
    @GetMapping("/detailed")
    public ResponseEntity<Map<String, Object>> getDetailedHealth() {
        logger.debug("Processing request for detailed health information");
        
        try {
            Map<String, Object> detailedHealth = new HashMap<>();
            detailedHealth.put("timestamp", System.currentTimeMillis());
            
            // Get module health information
            Map<String, Object> moduleHealthData = healthCheckService.performOverallHealthCheck();
            detailedHealth.put("application", moduleHealthData);
            
            // Get external dependencies health status
            Map<String, Map<String, Object>> externalDependenciesHealth = 
                healthCheckService.checkExternalDependencies();
            detailedHealth.put("externalDependencies", externalDependenciesHealth);
            
            // Determine overall status
            boolean allHealthy = (boolean) moduleHealthData.getOrDefault("healthy", false) && 
                                externalDependenciesHealth.values().stream()
                                    .allMatch(dep -> "UP".equals(dep.get("status")));
            
            detailedHealth.put("status", allHealthy ? "UP" : "DOWN");
            
            HttpStatus status = allHealthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
            return ResponseEntity.status(status).body(detailedHealth);
            
        } catch (Exception e) {
            logger.error("Error collecting detailed health information", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("error", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Health check endpoint for load balancers and simple monitoring tools.
     * Returns a simple 200 OK if the application is running.
     *
     * @return Simple OK response for basic health checks
     */
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        // FIXME: Should include basic verification that critical services are available
        return ResponseEntity.ok("OK");
    }
    
    /**
     * Admin-only endpoint for resetting health status caches.
     * This forces a refresh of all cached health status information.
     *
     * @return Confirmation of cache reset
     */
    @PostMapping("/reset-cache")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, String> resetHealthStatusCache() {
        logger.info("Resetting health check caches");
        
        // TODO: Implement proper authorization check for admin-only access
        
        try {
            // Reset any cached health status information
            healthCheckService.resetCache();
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Health check caches have been reset");
            return response;
        } catch (Exception e) {
            logger.error("Error resetting health check caches", e);
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Failed to reset health check caches: " + e.getMessage());
            return response;
        }
    }
}
package com.ecommerce.deployment;

import com.ecommerce.deployment.service.DeploymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for managing deployment operations and configuration updates.
 * This controller provides REST endpoints for deploying applications,
 * rolling back deployments, and checking deployment status.
 */
@RestController
@RequestMapping("/api/deployment")
public class DeploymentController {

    private static final Logger LOGGER = Logger.getLogger(DeploymentController.class.getName());
    
    /**
     * Service for managing deployment operations
     */
    private final DeploymentService deploymentService;

    /**
     * Constructor for dependency injection
     *
     * @param deploymentService the deployment service
     */
    @Autowired
    public DeploymentController(DeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    /**
     * Initiates application deployment with provided configuration
     *
     * @param deploymentConfig the deployment configuration
     * @return ResponseEntity with deployment result message
     */
    @PostMapping("/deploy")
    public ResponseEntity<String> deployApplication(@RequestBody DeploymentConfig deploymentConfig) {
        try {
            LOGGER.log(Level.INFO, "Initiating deployment with config: {0}", deploymentConfig);
            
            // Validate the deployment configuration
            if (deploymentConfig == null || !deploymentConfig.isValid()) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Invalid deployment configuration");
            }
            
            // Execute the deployment process
            boolean success = deploymentService.deploy(deploymentConfig);
            
            if (success) {
                return ResponseEntity
                        .ok("Application deployed successfully to version: " + deploymentConfig.getVersion());
            } else {
                // FIXME: Improve error handling with specific error messages
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Deployment failed. Check logs for details.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during deployment", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Deployment failed: " + e.getMessage());
        }
    }

    /**
     * Rolls back deployment to specified version
     *
     * @param version the version to roll back to
     * @return ResponseEntity with rollback result message
     */
    @PostMapping("/rollback/{version}")
    public ResponseEntity<String> rollbackDeployment(@PathVariable String version) {
        try {
            LOGGER.log(Level.INFO, "Rolling back to version: {0}", version);
            
            // Validate the version parameter
            if (version == null || version.trim().isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Version parameter cannot be empty");
            }
            
            // Execute the rollback process
            boolean success = deploymentService.rollback(version);
            
            if (success) {
                return ResponseEntity.ok("Successfully rolled back to version: " + version);
            } else {
                // TODO: Add more specific error information from the service layer
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Rollback failed. Target version may not exist or is not valid.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during rollback", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Rollback failed: " + e.getMessage());
        }
    }

    /**
     * Returns current deployment status and information
     *
     * @return ResponseEntity with map containing deployment status info
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getDeploymentStatus() {
        try {
            LOGGER.log(Level.INFO, "Fetching deployment status");
            
            // Get deployment status from service
            Map<String, Object> statusInfo = deploymentService.getDeploymentStatus();
            
            // Add API level timestamp for monitoring purposes
            statusInfo.put("requestTimestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(statusInfo);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving deployment status", e);
            
            // Return minimal error information even when the status retrieval fails
            Map<String, Object> errorStatus = new HashMap<>();
            errorStatus.put("status", "ERROR");
            errorStatus.put("message", "Failed to retrieve deployment status: " + e.getMessage());
            errorStatus.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorStatus);
        }
    }
}
package com.ecommerce.testing;

import com.ecommerce.testing.service.IntegrationTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller providing endpoints for integration testing and system validation
 * 
 * This controller exposes API endpoints that allow for triggering integration tests,
 * retrieving test results, and monitoring test execution status.
 */
@RestController
@RequestMapping("/api/v1/tests")
public class IntegrationTestController {
    
    private static final Logger LOGGER = Logger.getLogger(IntegrationTestController.class.getName());
    
    /**
     * Service for orchestrating integration tests
     */
    private final IntegrationTestService integrationTestService;
    
    /**
     * Constructor injection for integrationTestService
     *
     * @param integrationTestService the service for orchestrating integration tests
     */
    @Autowired
    public IntegrationTestController(IntegrationTestService integrationTestService) {
        this.integrationTestService = integrationTestService;
    }
    
    /**
     * Runs all integration tests and returns results
     *
     * @return ResponseEntity containing a map with test execution results
     */
    @PostMapping("/run-all")
    public ResponseEntity<Map<String, Object>> runAllIntegrationTests() {
        LOGGER.info("Starting execution of all integration tests");
        
        try {
            Map<String, Object> testResults = integrationTestService.executeAllTests();
            
            // Add metadata about the test execution
            testResults.put("timestamp", System.currentTimeMillis());
            testResults.put("status", "completed");
            
            LOGGER.info("Successfully completed all integration tests");
            return ResponseEntity.ok(testResults);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to execute all integration tests", e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to execute integration tests");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("status", "failed");
            
            // TODO: Add more detailed error information for troubleshooting
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Runs integration tests for a specific module
     *
     * @param moduleName the name of the module to test
     * @return ResponseEntity containing a map with test execution results
     */
    @PostMapping("/modules/{moduleName}")
    public ResponseEntity<Map<String, Object>> runModuleTests(@PathVariable String moduleName) {
        LOGGER.info("Starting execution of integration tests for module: " + moduleName);
        
        try {
            // Validate module name
            if (moduleName == null || moduleName.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Invalid module name");
                errorResponse.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Map<String, Object> testResults = integrationTestService.executeModuleTests(moduleName);
            
            // Add metadata about the test execution
            testResults.put("module", moduleName);
            testResults.put("timestamp", System.currentTimeMillis());
            testResults.put("status", "completed");
            
            LOGGER.info("Successfully completed integration tests for module: " + moduleName);
            return ResponseEntity.ok(testResults);
        } catch (IllegalArgumentException e) {
            // Handle case where module doesn't exist
            LOGGER.warning("Invalid module name: " + moduleName);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid module name");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to execute integration tests for module: " + moduleName, e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to execute module integration tests");
            errorResponse.put("module", moduleName);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("status", "failed");
            
            // FIXME: Sometimes errors in module tests are suppressed incorrectly, making troubleshooting difficult
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Retrieves results for a specific test execution
     *
     * @param testId the ID of the test execution to retrieve
     * @return ResponseEntity containing a map with test results
     */
    @GetMapping("/results/{testId}")
    public ResponseEntity<Map<String, Object>> getTestResults(@PathVariable String testId) {
        LOGGER.info("Retrieving test results for test ID: " + testId);
        
        try {
            // Validate test ID
            if (testId == null || testId.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Invalid test ID");
                errorResponse.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            Map<String, Object> testResults = integrationTestService.getTestResultsById(testId);
            
            if (testResults.isEmpty()) {
                LOGGER.warning("No test results found for test ID: " + testId);
                return ResponseEntity.notFound().build();
            }
            
            // Add metadata about the retrieval
            testResults.put("retrievedAt", System.currentTimeMillis());
            
            LOGGER.info("Successfully retrieved test results for test ID: " + testId);
            return ResponseEntity.ok(testResults);
        } catch (IllegalArgumentException e) {
            // Handle case where test ID format is invalid
            LOGGER.warning("Invalid test ID format: " + testId);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid test ID format");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve test results for test ID: " + testId, e);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to retrieve test results");
            errorResponse.put("testId", testId);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            // TODO: Implement caching for frequently accessed test results to improve performance
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
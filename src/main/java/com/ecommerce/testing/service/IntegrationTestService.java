package com.ecommerce.testing.service;

import com.ecommerce.testing.data.TestDataManager;
import com.ecommerce.testing.runner.ModuleTestRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Service that orchestrates comprehensive integration tests across all modules
 *
 * This service manages the execution of integration tests across different modules,
 * collects test results, and provides reporting capabilities. It coordinates between
 * various module-specific test runners and manages test data lifecycle.
 */
@Service
public class IntegrationTestService {
    
    private static final Logger LOGGER = Logger.getLogger(IntegrationTestService.class.getName());
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * List of test runners for each module
     */
    private final List<ModuleTestRunner> moduleTestRunners;
    
    /**
     * Manager for test data setup and cleanup
     */
    private final TestDataManager testDataManager;
    
    /**
     * Storage for test execution results
     * Key: Test ID (UUID), Value: Test results
     */
    private final Map<String, Object> testResults;
    
    /**
     * Constructor with dependency injection
     *
     * @param moduleTestRunners list of module test runners
     * @param testDataManager manager for test data
     */
    @Autowired
    public IntegrationTestService(List<ModuleTestRunner> moduleTestRunners, TestDataManager testDataManager) {
        this.moduleTestRunners = moduleTestRunners;
        this.testDataManager = testDataManager;
        this.testResults = new ConcurrentHashMap<>();
    }
    
    /**
     * Executes all integration tests across modules
     *
     * This method coordinates the execution of integration tests across all modules.
     * It sets up test data, executes tests in parallel where possible, collects results,
     * and performs cleanup operations.
     *
     * @return Map containing test results with metrics and status information
     */
    public Map<String, Object> executeAllTests() {
        LOGGER.info("Starting execution of all integration tests at " + LocalDateTime.now().format(DATE_FORMAT));
        
        String testId = generateTestId();
        Map<String, Object> results = new HashMap<>();
        results.put("testId", testId);
        results.put("startTime", LocalDateTime.now().format(DATE_FORMAT));
        
        try {
            // Setup test data for all modules
            LOGGER.info("Setting up test data for all modules");
            testDataManager.setupTestData();
            
            // Execute tests for all modules in parallel
            LOGGER.info("Executing tests for all modules");
            List<CompletableFuture<Map<String, Object>>> futures = new ArrayList<>();
            
            for (ModuleTestRunner runner : moduleTestRunners) {
                // Create a CompletableFuture for each module's tests
                CompletableFuture<Map<String, Object>> future = CompletableFuture.supplyAsync(() -> {
                    try {
                        LOGGER.info("Running tests for module: " + runner.getModuleName());
                        return runner.runTests();
                    } catch (Exception e) {
                        LOGGER.log(Level.SEVERE, "Error executing tests for module: " + runner.getModuleName(), e);
                        Map<String, Object> errorResult = new HashMap<>();
                        errorResult.put("module", runner.getModuleName());
                        errorResult.put("status", "failed");
                        errorResult.put("error", e.getMessage());
                        return errorResult;
                    }
                });
                futures.add(future);
            }
            
            // Wait for all test executions to complete
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );
            
            // Collect results from all modules
            Map<String, Object> moduleResults = new HashMap<>();
            try {
                allFutures.get(); // Wait for all futures to complete
                
                // Collect results from each module
                for (int i = 0; i < moduleTestRunners.size(); i++) {
                    String moduleName = moduleTestRunners.get(i).getModuleName();
                    Map<String, Object> moduleResult = futures.get(i).get();
                    moduleResults.put(moduleName, moduleResult);
                }
                
            } catch (InterruptedException | ExecutionException e) {
                LOGGER.log(Level.SEVERE, "Error waiting for test execution completion", e);
                results.put("status", "error");
                results.put("errorMessage", "Failed to complete all tests: " + e.getMessage());
                
                // Collect any results that were completed successfully
                for (int i = 0; i < futures.size(); i++) {
                    CompletableFuture<Map<String, Object>> future = futures.get(i);
                    if (future.isDone() && !future.isCompletedExceptionally()) {
                        try {
                            String moduleName = moduleTestRunners.get(i).getModuleName();
                            moduleResults.put(moduleName, future.get());
                        } catch (Exception ex) {
                            // Ignore exceptions for tests that didn't complete
                        }
                    }
                }
            }
            
            // Calculate overall statistics
            int totalTests = 0;
            int passedTests = 0;
            int failedTests = 0;
            int skippedTests = 0;
            
            for (Object resultObj : moduleResults.values()) {
                if (resultObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> result = (Map<String, Object>) resultObj;
                    
                    // Extract statistics if available
                    totalTests += ((Number) result.getOrDefault("totalTests", 0)).intValue();
                    passedTests += ((Number) result.getOrDefault("passedTests", 0)).intValue();
                    failedTests += ((Number) result.getOrDefault("failedTests", 0)).intValue();
                    skippedTests += ((Number) result.getOrDefault("skippedTests", 0)).intValue();
                }
            }
            
            // Build the final results
            results.put("moduleResults", moduleResults);
            results.put("statistics", Map.of(
                    "totalTests", totalTests,
                    "passedTests", passedTests,
                    "failedTests", failedTests,
                    "skippedTests", skippedTests,
                    "successRate", totalTests > 0 ? (double) passedTests / totalTests * 100.0 : 0.0
            ));
            
            // Overall test status
            results.put("status", failedTests == 0 ? "passed" : "failed");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during test execution", e);
            results.put("status", "error");
            results.put("errorMessage", e.getMessage());
            
            // FIXME: Need to handle partial test failures better to provide more detailed diagnostics
            
        } finally {
            // Clean up test data
            try {
                LOGGER.info("Cleaning up test data");
                testDataManager.cleanupTestData();
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Error during test data cleanup", e);
                results.put("cleanupStatus", "failed");
                results.put("cleanupError", e.getMessage());
            }
            
            // Record end time
            results.put("endTime", LocalDateTime.now().format(DATE_FORMAT));
            
            // Store test results for future reference
            testResults.put(testId, results);
        }
        
        LOGGER.info("Completed execution of all integration tests with status: " + results.get("status"));
        return results;
    }
    
    /**
     * Executes integration tests for a specific module
     *
     * This method runs tests only for the specified module, allowing for targeted testing.
     *
     * @param moduleName name of the module to test
     * @return Map containing test results with metrics and status information
     * @throws IllegalArgumentException if module name is invalid or module not found
     */
    public Map<String, Object> executeModuleTests(String moduleName) {
        LOGGER.info("Starting execution of integration tests for module: " + moduleName);
        
        // Validate module name
        if (moduleName == null || moduleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Module name cannot be empty");
        }
        
        // Find the appropriate module test runner
        ModuleTestRunner targetRunner = moduleTestRunners.stream()
                .filter(runner -> runner.getModuleName().equalsIgnoreCase(moduleName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Module not found: " + moduleName));
        
        String testId = generateTestId();
        Map<String, Object> results = new HashMap<>();
        results.put("testId", testId);
        results.put("module", moduleName);
        results.put("startTime", LocalDateTime.now().format(DATE_FORMAT));
        
        try {
            // Setup test data for the specific module
            LOGGER.info("Setting up test data for module: " + moduleName);
            testDataManager.setupTestDataForModule(moduleName);
            
            // Execute tests for the module
            LOGGER.info("Executing tests for module: " + moduleName);
            Map<String, Object> moduleResults = targetRunner.runTests();
            
            // Extract test statistics
            int totalTests = ((Number) moduleResults.getOrDefault("totalTests", 0)).intValue();
            int passedTests = ((Number) moduleResults.getOrDefault("passedTests", 0)).intValue();
            int failedTests = ((Number) moduleResults.getOrDefault("failedTests", 0)).intValue();
            int skippedTests = ((Number) moduleResults.getOrDefault("skippedTests", 0)).intValue();
            
            // Build the final results
            results.put("moduleResults", moduleResults);
            results.put("statistics", Map.of(
                    "totalTests", totalTests,
                    "passedTests", passedTests,
                    "failedTests", failedTests,
                    "skippedTests", skippedTests,
                    "successRate", totalTests > 0 ? (double) passedTests / totalTests * 100.0 : 0.0
            ));
            
            // Overall test status
            results.put("status", failedTests == 0 ? "passed" : "failed");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during test execution for module: " + moduleName, e);
            results.put("status", "error");
            results.put("errorMessage", e.getMessage());
            
            // TODO: Implement retry mechanism for transient test failures
            
        } finally {
            // Clean up test data
            try {
                LOGGER.info("Cleaning up test data for module: " + moduleName);
                testDataManager.cleanupTestDataForModule(moduleName);
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Error during test data cleanup for module: " + moduleName, e);
                results.put("cleanupStatus", "failed");
                results.put("cleanupError", e.getMessage());
            }
            
            // Record end time
            results.put("endTime", LocalDateTime.now().format(DATE_FORMAT));
            
            // Store test results for future reference
            testResults.put(testId, results);
        }
        
        LOGGER.info("Completed execution of integration tests for module: " + moduleName + " with status: " + results.get("status"));
        return results;
    }
    
    /**
     * Generates comprehensive test execution report
     *
     * This method creates a detailed report of all test executions with statistical analysis
     * and performance metrics. The report can be used for documentation or continuous integration.
     *
     * @return String containing formatted test execution report
     */
    public String generateTestReport() {
        LOGGER.info("Generating comprehensive test execution report");
        
        StringBuilder report = new StringBuilder();
        report.append("# Integration Test Execution Report\n");
        report.append("Generated at: ").append(LocalDateTime.now().format(DATE_FORMAT)).append("\n\n");
        
        if (testResults.isEmpty()) {
            report.append("No test executions recorded.\n");
            return report.toString();
        }
        
        // Summary section
        report.append("## Summary\n");
        report.append("Total test executions: ").append(testResults.size()).append("\n");
        
        // Count test executions by status
        long passedExecutions = testResults.values().stream()
                .filter(result -> "passed".equals(((Map<?, ?>) result).get("status")))
                .count();
        long failedExecutions = testResults.values().stream()
                .filter(result -> "failed".equals(((Map<?, ?>) result).get("status")))
                .count();
        long errorExecutions = testResults.values().stream()
                .filter(result -> "error".equals(((Map<?, ?>) result).get("status")))
                .count();
        
        report.append("Passed executions: ").append(passedExecutions).append("\n");
        report.append("Failed executions: ").append(failedExecutions).append("\n");
        report.append("Error executions: ").append(errorExecutions).append("\n\n");
        
        // Detailed results section
        report.append("## Detailed Results\n\n");
        
        // Sort by execution time (latest first)
        List<Map.Entry<String, Object>> sortedResults = testResults.entrySet().stream()
                .sorted((e1, e2) -> {
                    String time1 = (String) ((Map<?, ?>) e1.getValue()).getOrDefault("startTime", "");
                    String time2 = (String) ((Map<?, ?>) e2.getValue()).getOrDefault("startTime", "");
                    return time2.compareTo(time1); // Reverse order (latest first)
                })
                .collect(Collectors.toList());
        
        for (Map.Entry<String, Object> entry : sortedResults) {
            String testId = entry.getKey();
            @SuppressWarnings("unchecked")
            Map<String, Object> testExecution = (Map<String, Object>) entry.getValue();
            
            report.append("### Test Execution ID: ").append(testId).append("\n");
            report.append("- Start Time: ").append(testExecution.getOrDefault("startTime", "N/A")).append("\n");
            report.append("- End Time: ").append(testExecution.getOrDefault("endTime", "N/A")).append("\n");
            report.append("- Status: ").append(testExecution.getOrDefault("status", "N/A")).append("\n");
            
            // Module-specific information
            if (testExecution.containsKey("module")) {
                report.append("- Module: ").append(testExecution.get("module")).append("\n");
            }
            
            // Statistics
            if (testExecution.containsKey("statistics")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> stats = (Map<String, Object>) testExecution.get("statistics");
                report.append("- Statistics:\n");
                report.append("  - Total Tests: ").append(stats.getOrDefault("totalTests", 0)).append("\n");
                report.append("  - Passed Tests: ").append(stats.getOrDefault("passedTests", 0)).append("\n");
                report.append("  - Failed Tests: ").append(stats.getOrDefault("failedTests", 0)).append("\n");
                report.append("  - Skipped Tests: ").append(stats.getOrDefault("skippedTests", 0)).append("\n");
                report.append("  - Success Rate: ").append(stats.getOrDefault("successRate", "0.0")).append("%\n");
            }
            
            // Error information if applicable
            if (testExecution.containsKey("errorMessage")) {
                report.append("- Error: ").append(testExecution.get("errorMessage")).append("\n");
            }
            
            report.append("\n");
        }
        
        // Module-specific statistics section
        report.append("## Module Statistics\n\n");
        
        // Calculate statistics by module
        Map<String, Map<String, Integer>> moduleStats = new HashMap<>();
        
        for (Object resultObj : testResults.values()) {
            @SuppressWarnings("unchecked")
            Map<String, Object> testExecution = (Map<String, Object>) resultObj;
            
            // Handle single module test executions
            if (testExecution.containsKey("module") && testExecution.containsKey("moduleResults")) {
                String moduleName = (String) testExecution.get("module");
                @SuppressWarnings("unchecked")
                Map<String, Object> moduleResult = (Map<String, Object>) testExecution.get("moduleResults");
                
                moduleStats.putIfAbsent(moduleName, new HashMap<>());
                Map<String, Integer> stats = moduleStats.get(moduleName);
                
                stats.put("executions", stats.getOrDefault("executions", 0) + 1);
                stats.put("passed", stats.getOrDefault("passed", 0) + 
                        ("passed".equals(testExecution.get("status")) ? 1 : 0));
            }
            
            // Handle all-modules test executions
            if (testExecution.containsKey("moduleResults") && !testExecution.containsKey("module")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> allModuleResults = (Map<String, Object>) testExecution.get("moduleResults");
                
                for (Map.Entry<String, Object> moduleEntry : allModuleResults.entrySet()) {
                    String moduleName = moduleEntry.getKey();
                    @SuppressWarnings("unchecked")
                    Map<String, Object> moduleResult = (Map<String, Object>) moduleEntry.getValue();
                    
                    moduleStats.putIfAbsent(moduleName, new HashMap<>());
                    Map<String, Integer> stats = moduleStats.get(moduleName);
                    
                    stats.put("executions", stats.getOrDefault("executions", 0) + 1);
                    stats.put("passed", stats.getOrDefault("passed", 0) + 
                            ("passed".equals(moduleResult.get("status")) ? 1 : 0));
                }
            }
        }
        
        // Output module statistics
        for (Map.Entry<String, Map<String, Integer>> entry : moduleStats.entrySet()) {
            String moduleName = entry.getKey();
            Map<String, Integer> stats = entry.getValue();
            
            int executions = stats.getOrDefault("executions", 0);
            int passed = stats.getOrDefault("passed", 0);
            double successRate = executions > 0 ? (double) passed / executions * 100.0 : 0.0;
            
            report.append("### Module: ").append(moduleName).append("\n");
            report.append("- Total Executions: ").append(executions).append("\n");
            report.append("- Successful Executions: ").append(passed).append("\n");
            report.append("- Failed Executions: ").append(executions - passed).append("\n");
            report.append("- Success Rate: ").append(String.format("%.2f", successRate)).append("%\n\n");
        }
        
        LOGGER.info("Test report generation completed");
        return report.toString();
    }
    
    /**
     * Retrieves test results by ID
     *
     * @param testId ID of the test execution
     * @return Map containing test results or empty map if not found
     * @throws IllegalArgumentException if testId is invalid
     */
    public Map<String, Object> getTestResultsById(String testId) {
        if (testId == null || testId.trim().isEmpty()) {
            throw new IllegalArgumentException("Test ID cannot be empty");
        }
        
        @SuppressWarnings("unchecked")
        Map<String, Object> results = (Map<String, Object>) testResults.getOrDefault(testId, new HashMap<>());
        return results;
    }
    
    /**
     * Generates a unique test ID
     *
     * @return String containing UUID for the test execution
     */
    private String generateTestId() {
        return UUID.randomUUID().toString();
    }
}
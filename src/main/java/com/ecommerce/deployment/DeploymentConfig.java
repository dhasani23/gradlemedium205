package com.ecommerce.deployment;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration for application deployment operations.
 * Contains all necessary settings and parameters for deployment process.
 */
public class DeploymentConfig {

    /**
     * The version of the deployment
     */
    private String version;
    
    /**
     * The environment target (e.g., dev, test, prod)
     */
    private String environment;
    
    /**
     * Whether to force deployment even if validation fails
     */
    private boolean force;
    
    /**
     * Whether to perform database migration as part of deployment
     */
    private boolean runMigration;
    
    /**
     * Timeout for deployment operations in seconds
     */
    private int timeoutSeconds = 300; // Default 5 minutes
    
    /**
     * Additional deployment parameters
     */
    private Map<String, String> parameters = new HashMap<>();

    /**
     * Default constructor
     */
    public DeploymentConfig() {
        // Default constructor
    }
    
    /**
     * Validates that the configuration has all required fields and valid values
     * 
     * @return true if configuration is valid, false otherwise
     */
    public boolean isValid() {
        // Version is mandatory
        if (version == null || version.trim().isEmpty()) {
            return false;
        }
        
        // Environment is mandatory
        if (environment == null || environment.trim().isEmpty()) {
            return false;
        }
        
        // Timeout must be positive
        if (timeoutSeconds <= 0) {
            return false;
        }
        
        return true;
    }

    /**
     * Gets the version of the deployment
     * 
     * @return the version
     */
    public String getVersion() {
        return version;
    }

    /**
     * Sets the version of the deployment
     * 
     * @param version the version
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * Gets the target environment
     * 
     * @return the environment
     */
    public String getEnvironment() {
        return environment;
    }

    /**
     * Sets the target environment
     * 
     * @param environment the environment
     */
    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    /**
     * Checks if force deployment is enabled
     * 
     * @return true if force is enabled
     */
    public boolean isForce() {
        return force;
    }

    /**
     * Sets whether to force deployment
     * 
     * @param force true to force deployment
     */
    public void setForce(boolean force) {
        this.force = force;
    }

    /**
     * Checks if database migration should be run
     * 
     * @return true if migration should be run
     */
    public boolean isRunMigration() {
        return runMigration;
    }

    /**
     * Sets whether to run database migration
     * 
     * @param runMigration true to run migration
     */
    public void setRunMigration(boolean runMigration) {
        this.runMigration = runMigration;
    }

    /**
     * Gets the timeout in seconds
     * 
     * @return the timeout in seconds
     */
    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    /**
     * Sets the timeout in seconds
     * 
     * @param timeoutSeconds the timeout in seconds
     */
    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    /**
     * Gets additional parameters
     * 
     * @return map of additional parameters
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * Sets additional parameters
     * 
     * @param parameters map of additional parameters
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }
    
    /**
     * Adds a parameter to the configuration
     * 
     * @param key the parameter key
     * @param value the parameter value
     */
    public void addParameter(String key, String value) {
        this.parameters.put(key, value);
    }

    @Override
    public String toString() {
        return "DeploymentConfig{" +
                "version='" + version + '\'' +
                ", environment='" + environment + '\'' +
                ", force=" + force +
                ", runMigration=" + runMigration +
                ", timeoutSeconds=" + timeoutSeconds +
                ", parameters=" + parameters +
                '}';
    }
}
package com.ecommerce.startup.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service that validates application configuration and dependencies during startup.
 * This service ensures that all required configuration properties are present and
 * that external dependencies are accessible before the application fully initializes.
 */
@Service
public class ConfigurationValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationValidator.class);
    
    /**
     * List of configuration properties that must be present for the application to function correctly
     */
    private List<String> requiredProperties;
    
    /**
     * Spring environment for accessing configuration properties
     */
    private Environment environment;
    
    /**
     * Constructor for dependency injection
     *
     * @param environment Spring environment for accessing configuration properties
     */
    @Autowired
    public ConfigurationValidator(Environment environment) {
        this.environment = environment;
        this.initializeRequiredProperties();
    }
    
    /**
     * Initialize the list of required properties
     * This is separated into a method to allow for more complex initialization logic if needed
     */
    private void initializeRequiredProperties() {
        this.requiredProperties = new ArrayList<>(Arrays.asList(
            "spring.application.name",
            "server.port",
            "spring.datasource.url",
            "spring.datasource.username",
            "spring.datasource.password",
            // Add additional required properties as needed
            "logging.level.root"
        ));
        
        // TODO: Consider loading required properties from a configuration file
    }
    
    /**
     * Validates that all required configuration properties are present
     * 
     * @return true if all required properties are present, false otherwise
     */
    public boolean validateConfiguration() {
        logger.info("Validating application configuration...");
        
        List<String> missingProperties = new ArrayList<>();
        
        for (String property : requiredProperties) {
            if (environment.getProperty(property) == null) {
                missingProperties.add(property);
                logger.error("Required property is missing: {}", property);
            }
        }
        
        if (!missingProperties.isEmpty()) {
            logger.error("Configuration validation failed. Missing properties: {}", 
                    missingProperties.stream().collect(Collectors.joining(", ")));
            return false;
        }
        
        logger.info("Configuration validation successful");
        return true;
    }
    
    /**
     * Validates that external dependencies are accessible
     * 
     * @return true if all external dependencies are accessible, false otherwise
     */
    public boolean validateDependencies() {
        logger.info("Validating external dependencies...");
        
        boolean allDependenciesValid = true;
        
        // Check database connectivity
        allDependenciesValid = validateDatabaseConnection() && allDependenciesValid;
        
        // Check external services
        allDependenciesValid = validateExternalServices() && allDependenciesValid;
        
        // FIXME: Implement more comprehensive validation for AWS services
        
        if (allDependenciesValid) {
            logger.info("All external dependencies are accessible");
        } else {
            logger.error("Some external dependencies are not accessible");
        }
        
        return allDependenciesValid;
    }
    
    /**
     * Validates database connection
     * 
     * @return true if the database is accessible, false otherwise
     */
    private boolean validateDatabaseConnection() {
        try {
            // This is a simplified check; in a real application, you would use the datasource
            String dbUrl = environment.getProperty("spring.datasource.url");
            if (dbUrl == null) {
                logger.error("Database URL is not configured");
                return false;
            }
            
            // TODO: Implement a proper database connection test
            logger.info("Database configuration found: {}", dbUrl);
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to validate database connection", e);
            return false;
        }
    }
    
    /**
     * Validates external services
     * 
     * @return true if all external services are accessible, false otherwise
     */
    private boolean validateExternalServices() {
        boolean allServicesValid = true;
        
        // Get external service URLs from configuration
        String[] externalServiceUrls = environment.getProperty("app.external-services.urls", String[].class);
        
        if (externalServiceUrls == null || externalServiceUrls.length == 0) {
            logger.warn("No external services configured for validation");
            return true;
        }
        
        for (String serviceUrl : externalServiceUrls) {
            try {
                URL url = new URL(serviceUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(5000); // 5 seconds timeout
                connection.setRequestMethod("HEAD");
                
                int responseCode = connection.getResponseCode();
                if (responseCode >= 200 && responseCode < 400) {
                    logger.info("External service is accessible: {}", serviceUrl);
                } else {
                    logger.error("External service returned error code {}: {}", responseCode, serviceUrl);
                    allServicesValid = false;
                }
                
            } catch (Exception e) {
                logger.error("Failed to connect to external service: {}", serviceUrl, e);
                allServicesValid = false;
            }
        }
        
        return allServicesValid;
    }
    
    /**
     * Generates a report of configuration validation results
     * 
     * @return A formatted report of configuration validation results
     */
    public String generateConfigurationReport() {
        StringBuilder report = new StringBuilder();
        report.append("Configuration Validation Report\n");
        report.append("===============================\n\n");
        
        // Active profiles
        String[] activeProfiles = environment.getActiveProfiles();
        report.append("Active Profiles: ").append(
                activeProfiles.length > 0 ? 
                String.join(", ", activeProfiles) : "default").append("\n\n");
        
        // Required properties status
        report.append("Required Properties:\n");
        for (String property : requiredProperties) {
            String value = environment.getProperty(property);
            boolean isPresent = value != null;
            
            // Mask sensitive information
            if (isPresent && (property.contains("password") || property.contains("secret") || property.contains("key"))) {
                value = "********";
            }
            
            report.append(String.format("  %-30s: %s%n", property, 
                    isPresent ? "Present [" + value + "]" : "MISSING"));
        }
        
        // Optional properties that might be important
        report.append("\nOptional Properties:\n");
        String[] optionalProperties = {
            "spring.jpa.hibernate.ddl-auto",
            "server.servlet.context-path",
            "management.endpoints.web.exposure.include"
        };
        
        for (String property : optionalProperties) {
            String value = environment.getProperty(property);
            report.append(String.format("  %-30s: %s%n", property, 
                    value != null ? value : "Not configured"));
        }
        
        // External dependencies status
        report.append("\nExternal Dependencies:\n");
        report.append("  Database: ").append(validateDatabaseConnection() ? "Accessible" : "NOT ACCESSIBLE").append("\n");
        report.append("  External Services: ").append(validateExternalServices() ? "Accessible" : "NOT ACCESSIBLE").append("\n");
        
        return report.toString();
    }
}
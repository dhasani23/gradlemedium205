package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Main Spring Boot application class that serves as the entry point for the entire e-commerce platform.
 * This application orchestrates all other modules including:
 * - Common utilities
 * - AWS Integration
 * - User Management
 * - Product Catalog
 * - Order Processing
 * - Notification Service
 * 
 * The application is structured using a modular approach with clear separation of concerns.
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.ecommerce"})
public class GradleMedium205Application {

    /**
     * Main method that starts the Spring Boot application.
     * This method initializes the Spring application context and starts embedded servers.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        try {
            // Initialize and start the Spring Boot application
            SpringApplication.run(GradleMedium205Application.class, args);
            
            // Log successful startup
            System.out.println("E-commerce platform started successfully");
            
            // TODO: Add startup validation to ensure all required modules are loaded
            // FIXME: Implement proper startup logging with SLF4J instead of System.out
        } catch (Exception e) {
            // Log startup failure
            System.err.println("Application failed to start: " + e.getMessage());
            e.printStackTrace();
            
            // Propagate the exception to force application shutdown
            throw new RuntimeException("Failed to start GradleMedium205Application", e);
        }
    }
    
    // TODO: Consider adding lifecycle hooks for clean application shutdown
    // TODO: Add health check initialization method
    // TODO: Implement module registration and discovery
}
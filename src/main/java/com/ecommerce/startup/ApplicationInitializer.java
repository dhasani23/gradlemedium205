package com.ecommerce.startup;

import com.ecommerce.startup.service.ModuleRegistrationService;
import com.ecommerce.startup.service.ConfigurationValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.core.env.Environment;

/**
 * Service responsible for initializing application components and performing startup validations.
 * This class runs immediately after the Spring context has been fully initialized.
 * It handles module registration, configuration validation, and ensures the system is
 * properly set up before it starts accepting requests.
 */
@Service
public class ApplicationInitializer implements ApplicationRunner {

    private final ModuleRegistrationService moduleRegistrationService;
    private final ConfigurationValidator configurationValidator;
    private final Logger logger;
    private final Environment environment;

    /**
     * Constructor for ApplicationInitializer with required dependencies.
     *
     * @param moduleRegistrationService Service for registering modules during startup
     * @param configurationValidator Service for validating configuration during startup
     * @param environment Spring environment for accessing configuration properties
     */
    @Autowired
    public ApplicationInitializer(ModuleRegistrationService moduleRegistrationService,
                                 ConfigurationValidator configurationValidator,
                                 Environment environment) {
        this.moduleRegistrationService = moduleRegistrationService;
        this.configurationValidator = configurationValidator;
        this.environment = environment;
        this.logger = LoggerFactory.getLogger(ApplicationInitializer.class);
    }

    /**
     * Main entry point that runs immediately after application startup.
     * Orchestrates the initialization sequence and logs the results.
     *
     * @param args Application arguments passed from command line
     */
    @Override
    public void run(ApplicationArguments args) {
        logger.info("Starting application initialization...");
        
        try {
            // Validate all configuration and environment settings
            if (!validateStartupConditions()) {
                logger.error("Startup validation failed. Check logs for details.");
                // FIXME: Determine if application should shut down on validation failure
                // System.exit(1);
                return;
            }
            
            // Initialize all application modules
            initializeModules();
            
            // Log active profile information
            String[] activeProfiles = environment.getActiveProfiles();
            if (activeProfiles.length > 0) {
                logger.info("Application initialized with active profiles: {}", 
                        String.join(", ", activeProfiles));
            } else {
                logger.info("Application initialized with default profile");
            }
            
            logger.info("Application initialization completed successfully");
        } catch (Exception e) {
            logger.error("Error during application initialization", e);
            // TODO: Implement more sophisticated error handling for startup failures
        }
    }

    /**
     * Initializes all application modules in the correct order.
     * Modules are registered and their initialization hooks are called.
     */
    protected void initializeModules() {
        logger.info("Initializing application modules...");
        
        try {
            // Start module registration and initialization process
            moduleRegistrationService.registerModules();
            
            // TODO: Add module initialization hooks for specific modules that need custom initialization
            
            logger.info("Module initialization completed");
        } catch (Exception e) {
            logger.error("Failed to initialize modules", e);
            throw new RuntimeException("Module initialization failed", e);
        }
    }

    /**
     * Validates that all startup conditions are met including
     * configuration validity, required services availability,
     * and environment setup.
     *
     * @return true if all conditions are met, false otherwise
     */
    protected boolean validateStartupConditions() {
        logger.info("Validating startup conditions...");
        
        try {
            // Validate core configuration
            boolean configValid = configurationValidator.validateCoreConfiguration();
            if (!configValid) {
                logger.error("Core configuration validation failed");
                return false;
            }
            
            // Validate external dependencies
            boolean dependenciesValid = configurationValidator.validateExternalDependencies();
            if (!dependenciesValid) {
                logger.error("External dependencies validation failed");
                return false;
            }
            
            // Validate database connectivity
            boolean databaseValid = configurationValidator.validateDatabaseConnectivity();
            if (!databaseValid) {
                logger.error("Database connectivity validation failed");
                // FIXME: In some cases, we might want to continue even if DB validation fails
                // Consider adding a configuration flag for this behavior
                return false;
            }
            
            // Additional environment-specific validations based on active profile
            if (environment.getActiveProfiles().length > 0) {
                String activeProfile = environment.getActiveProfiles()[0];
                if ("production".equals(activeProfile)) {
                    // Perform additional production-specific validations
                    boolean productionValid = configurationValidator.validateProductionSettings();
                    if (!productionValid) {
                        logger.error("Production-specific validation failed");
                        return false;
                    }
                }
            }
            
            logger.info("All startup conditions validated successfully");
            return true;
        } catch (Exception e) {
            logger.error("Exception during startup validation", e);
            return false;
        }
    }
}
package com.ecommerce.startup.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service that registers and validates all modules during application startup.
 * This service maintains a registry of all modules that have been successfully
 * registered and provides health check functionality to validate module status.
 */
public class ModuleRegistrationService {
    
    private static final Logger LOGGER = Logger.getLogger(ModuleRegistrationService.class.getName());
    
    /**
     * Set of successfully registered modules
     */
    private final Set<String> registeredModules;
    
    /**
     * Map of module health check functions
     */
    private final Map<String, Runnable> moduleHealthChecks;
    
    /**
     * Constructs a new ModuleRegistrationService with empty collections.
     */
    public ModuleRegistrationService() {
        this.registeredModules = new HashSet<>();
        this.moduleHealthChecks = new HashMap<>();
        
        LOGGER.info("Module registration service initialized");
    }
    
    /**
     * Registers a module and validates its health. If a health check function
     * has already been registered for this module, it will be executed.
     * 
     * @param moduleName the name of the module to register
     * @return true if the module was successfully registered, false otherwise
     */
    public boolean registerModule(String moduleName) {
        if (moduleName == null || moduleName.trim().isEmpty()) {
            LOGGER.warning("Attempted to register a module with null or empty name");
            return false;
        }
        
        // Check if module is already registered
        if (registeredModules.contains(moduleName)) {
            LOGGER.warning("Module '" + moduleName + "' is already registered");
            return false;
        }
        
        try {
            // Run health check if available
            if (moduleHealthChecks.containsKey(moduleName)) {
                LOGGER.info("Running health check for module: " + moduleName);
                moduleHealthChecks.get(moduleName).run();
            } else {
                // TODO: Consider implementing a default health check mechanism
                LOGGER.info("No health check defined for module: " + moduleName);
            }
            
            // Register the module
            registeredModules.add(moduleName);
            LOGGER.info("Module '" + moduleName + "' successfully registered");
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to register module '" + moduleName + "'", e);
            return false;
        }
    }
    
    /**
     * Validates all registered modules are functioning correctly by running
     * their health check functions.
     * 
     * @return true if all modules are functioning correctly, false otherwise
     */
    public boolean validateAllModules() {
        if (registeredModules.isEmpty()) {
            LOGGER.warning("No modules are registered yet");
            return false;
        }
        
        boolean allValid = true;
        
        for (String moduleName : registeredModules) {
            try {
                if (moduleHealthChecks.containsKey(moduleName)) {
                    moduleHealthChecks.get(moduleName).run();
                    LOGGER.info("Module '" + moduleName + "' health check passed");
                } else {
                    // FIXME: This approach assumes a module without a health check is valid,
                    // which may not be appropriate for all scenarios
                    LOGGER.warning("No health check available for module '" + moduleName + "', assuming valid");
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Health check failed for module '" + moduleName + "'", e);
                allValid = false;
            }
        }
        
        if (allValid) {
            LOGGER.info("All modules validated successfully");
        } else {
            LOGGER.warning("Some modules failed validation");
        }
        
        return allValid;
    }
    
    /**
     * Returns an unmodifiable set of all registered modules.
     * 
     * @return set of all registered modules
     */
    public Set<String> getRegisteredModules() {
        return Collections.unmodifiableSet(registeredModules);
    }
    
    /**
     * Registers a health check function for a specific module.
     * 
     * @param moduleName the name of the module
     * @param healthCheck the health check function to register
     * @return true if the health check was successfully registered, false otherwise
     */
    public boolean registerHealthCheck(String moduleName, Runnable healthCheck) {
        if (moduleName == null || moduleName.trim().isEmpty() || healthCheck == null) {
            LOGGER.warning("Invalid module name or health check function");
            return false;
        }
        
        moduleHealthChecks.put(moduleName, healthCheck);
        LOGGER.info("Health check registered for module '" + moduleName + "'");
        return true;
    }
    
    /**
     * Checks if a specific module is registered.
     * 
     * @param moduleName the name of the module to check
     * @return true if the module is registered, false otherwise
     */
    public boolean isModuleRegistered(String moduleName) {
        return registeredModules.contains(moduleName);
    }
    
    /**
     * Removes a module from the registry.
     * This might be useful during shutdown or when modules are being dynamically
     * loaded and unloaded.
     * 
     * @param moduleName the name of the module to unregister
     * @return true if the module was successfully unregistered, false otherwise
     */
    public boolean unregisterModule(String moduleName) {
        if (!registeredModules.contains(moduleName)) {
            LOGGER.warning("Module '" + moduleName + "' is not registered");
            return false;
        }
        
        registeredModules.remove(moduleName);
        moduleHealthChecks.remove(moduleName);
        LOGGER.info("Module '" + moduleName + "' successfully unregistered");
        return true;
    }
}
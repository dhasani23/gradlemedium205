package com.ecommerce.deployment.interfaces;

/**
 * Interface for configuration sources that can be dynamically reloaded
 * during runtime without requiring application restart.
 */
public interface ConfigurationSource {
    
    /**
     * Gets the unique name of this configuration source.
     * 
     * @return String identifier for this configuration source
     */
    String getName();
    
    /**
     * Reloads the configuration from its source.
     * 
     * @return true if reload was successful, false otherwise
     */
    boolean reload();
    
    /**
     * Checks if this configuration source is currently valid and accessible.
     * 
     * @return true if the source is valid and available, false otherwise
     */
    boolean isValid();
}
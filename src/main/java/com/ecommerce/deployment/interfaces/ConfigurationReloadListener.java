package com.ecommerce.deployment.interfaces;

/**
 * Interface for listeners that need to be notified when configuration
 * is reloaded dynamically at runtime.
 */
public interface ConfigurationReloadListener {
    
    /**
     * Called when a configuration source has been successfully reloaded.
     * 
     * @param sourceName the name of the configuration source that was reloaded
     */
    void onConfigurationReloaded(String sourceName);
    
    /**
     * Called when a configuration reload attempt failed.
     * 
     * @param sourceName the name of the configuration source that failed to reload
     * @param error the exception or error message describing the failure
     */
    void onConfigurationReloadFailure(String sourceName, Exception error);
}
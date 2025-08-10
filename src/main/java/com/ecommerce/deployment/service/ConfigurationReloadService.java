package com.ecommerce.deployment.service;

import com.ecommerce.deployment.interfaces.ConfigurationReloadListener;
import com.ecommerce.deployment.interfaces.ConfigurationSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Service responsible for dynamically reloading configuration without requiring
 * application restart. Supports multiple configuration sources and notifies
 * registered listeners when configuration changes occur.
 */
@Service
public class ConfigurationReloadService {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationReloadService.class);
    
    // List of configuration sources to monitor and reload
    private final List<ConfigurationSource> configurationSources;
    
    // Listeners notified when configuration is reloaded
    private final List<ConfigurationReloadListener> reloadListeners;
    
    // Lock to ensure thread safety when modifying the collections
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    
    /**
     * Constructor initializes empty lists for configuration sources and listeners
     */
    public ConfigurationReloadService() {
        this.configurationSources = new ArrayList<>();
        this.reloadListeners = new ArrayList<>();
    }
    
    /**
     * Initialize the service when the application starts
     */
    @PostConstruct
    public void init() {
        logger.info("Initializing ConfigurationReloadService");
        // Any initialization logic can be added here
    }
    
    /**
     * Registers a new configuration source to be managed by this service
     * 
     * @param source the configuration source to register
     */
    public void registerConfigurationSource(ConfigurationSource source) {
        if (source == null) {
            logger.warn("Attempted to register a null configuration source");
            return;
        }
        
        lock.writeLock().lock();
        try {
            // Check if a source with the same name already exists
            if (configurationSources.stream().anyMatch(s -> s.getName().equals(source.getName()))) {
                logger.warn("Configuration source with name '{}' already exists. Skipping registration.", 
                           source.getName());
                return;
            }
            
            configurationSources.add(source);
            logger.info("Registered configuration source: {}", source.getName());
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Reloads all configuration sources
     * 
     * @return true if all sources were reloaded successfully, false if any failed
     */
    public boolean reloadConfiguration() {
        logger.info("Reloading all configuration sources...");
        
        lock.readLock().lock();
        try {
            if (configurationSources.isEmpty()) {
                logger.warn("No configuration sources registered");
                return true;
            }
            
            boolean allSuccessful = true;
            
            // Try to reload each source and track success
            for (ConfigurationSource source : configurationSources) {
                logger.debug("Reloading configuration source: {}", source.getName());
                try {
                    boolean success = source.reload();
                    allSuccessful = allSuccessful && success;
                    
                    if (success) {
                        notifyListenersOfSuccess(source.getName());
                    } else {
                        notifyListenersOfFailure(source.getName(), 
                            new Exception("Configuration source reported reload failure"));
                    }
                } catch (Exception e) {
                    logger.error("Error reloading configuration source {}: {}", source.getName(), e.getMessage(), e);
                    allSuccessful = false;
                    notifyListenersOfFailure(source.getName(), e);
                }
            }
            
            logger.info("Configuration reload completed. Overall success: {}", allSuccessful);
            return allSuccessful;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Reloads a specific configuration source by name
     * 
     * @param configName the name of the configuration source to reload
     * @return true if reload was successful, false otherwise
     */
    public boolean reloadSpecificConfiguration(String configName) {
        if (configName == null || configName.trim().isEmpty()) {
            logger.warn("Cannot reload configuration with null or empty name");
            return false;
        }
        
        logger.info("Reloading specific configuration source: {}", configName);
        
        lock.readLock().lock();
        try {
            Optional<ConfigurationSource> sourceOpt = configurationSources.stream()
                .filter(source -> configName.equals(source.getName()))
                .findFirst();
                
            if (!sourceOpt.isPresent()) {
                logger.warn("No configuration source found with name: {}", configName);
                return false;
            }
            
            ConfigurationSource source = sourceOpt.get();
            try {
                boolean success = source.reload();
                
                if (success) {
                    notifyListenersOfSuccess(configName);
                    logger.info("Successfully reloaded configuration source: {}", configName);
                } else {
                    notifyListenersOfFailure(configName, 
                        new Exception("Configuration source reported reload failure"));
                    logger.warn("Configuration source reported reload failure: {}", configName);
                }
                
                return success;
            } catch (Exception e) {
                logger.error("Error reloading configuration source {}: {}", configName, e.getMessage(), e);
                notifyListenersOfFailure(configName, e);
                return false;
            }
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Adds a listener for configuration reload events
     * 
     * @param listener the listener to add
     */
    public void addReloadListener(ConfigurationReloadListener listener) {
        if (listener == null) {
            logger.warn("Attempted to register a null configuration reload listener");
            return;
        }
        
        lock.writeLock().lock();
        try {
            // Avoid duplicate listeners
            if (!reloadListeners.contains(listener)) {
                reloadListeners.add(listener);
                logger.debug("Added configuration reload listener: {}", listener.getClass().getSimpleName());
            } else {
                logger.debug("Listener already registered: {}", listener.getClass().getSimpleName());
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Removes a listener so it no longer receives configuration reload events
     * 
     * @param listener the listener to remove
     * @return true if the listener was removed, false if it wasn't registered
     */
    public boolean removeReloadListener(ConfigurationReloadListener listener) {
        if (listener == null) {
            return false;
        }
        
        lock.writeLock().lock();
        try {
            boolean removed = reloadListeners.remove(listener);
            if (removed) {
                logger.debug("Removed configuration reload listener: {}", listener.getClass().getSimpleName());
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * Returns an unmodifiable view of the currently registered configuration sources
     * 
     * @return list of configuration sources
     */
    public List<ConfigurationSource> getConfigurationSources() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(configurationSources));
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Helper methods for notifying listeners
    
    private void notifyListenersOfSuccess(String sourceName) {
        lock.readLock().lock();
        try {
            for (ConfigurationReloadListener listener : reloadListeners) {
                try {
                    listener.onConfigurationReloaded(sourceName);
                } catch (Exception e) {
                    // Prevent listener exceptions from affecting other listeners
                    logger.error("Error in configuration reload listener: {}", e.getMessage(), e);
                }
            }
        } finally {
            lock.readLock().unlock();
        }
    }
    
    private void notifyListenersOfFailure(String sourceName, Exception error) {
        lock.readLock().lock();
        try {
            for (ConfigurationReloadListener listener : reloadListeners) {
                try {
                    listener.onConfigurationReloadFailure(sourceName, error);
                } catch (Exception e) {
                    // Prevent listener exceptions from affecting other listeners
                    logger.error("Error in configuration reload failure listener: {}", e.getMessage(), e);
                }
            }
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Validates if all configuration sources are currently valid.
     * 
     * @return true if all sources are valid, false if any source is invalid
     */
    public boolean validateAllSources() {
        // FIXME: This method should check more robust validation logic
        lock.readLock().lock();
        try {
            for (ConfigurationSource source : configurationSources) {
                if (!source.isValid()) {
                    logger.warn("Configuration source validation failed: {}", source.getName());
                    return false;
                }
            }
            return true;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // TODO: Add support for automatic reloading on a schedule
    // TODO: Add metrics collection for reload operations
    // TODO: Implement configuration dependency ordering
}
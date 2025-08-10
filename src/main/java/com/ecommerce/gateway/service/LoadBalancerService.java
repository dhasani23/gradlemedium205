package com.ecommerce.gateway.service;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;

/**
 * Load balancing service that distributes requests across multiple instances for high availability.
 * This service provides round-robin load balancing for microservices in the e-commerce platform.
 * It maintains a registry of service instances and handles basic health checking.
 */
@Service
public class LoadBalancerService {
    
    private static final Logger LOGGER = Logger.getLogger(LoadBalancerService.class.getName());
    private static final int HEALTH_CHECK_TIMEOUT_MS = 2000; // 2 seconds timeout for health checks
    
    // Map of service instances for load balancing
    private final Map<String, List<String>> serviceInstances;
    
    // Round robin counters for each service
    private final Map<String, AtomicInteger> roundRobinCounters;
    
    /**
     * Constructor initializes the service instances and round robin counters maps.
     */
    public LoadBalancerService() {
        this.serviceInstances = Collections.synchronizedMap(new HashMap<>());
        this.roundRobinCounters = Collections.synchronizedMap(new HashMap<>());
    }
    
    /**
     * Selects an instance using round-robin algorithm.
     * 
     * @param serviceName the name of the service to select an instance for
     * @return the selected instance URL or null if no instances are available
     */
    public String selectInstance(String serviceName) {
        List<String> instances = serviceInstances.get(serviceName);
        
        if (instances == null || instances.isEmpty()) {
            LOGGER.log(Level.WARNING, "No instances available for service: {0}", serviceName);
            return null;
        }
        
        // If there's only one instance, no need for round-robin
        if (instances.size() == 1) {
            return instances.get(0);
        }
        
        // Get or create counter for this service
        AtomicInteger counter = roundRobinCounters.computeIfAbsent(serviceName, 
            k -> new AtomicInteger(0));
        
        // Calculate the index using modulo to wrap around
        int instanceCount = instances.size();
        int currentIndex = counter.getAndIncrement() % instanceCount;
        
        // Reset counter if it gets too large to avoid potential overflow
        if (counter.get() > 10000) {
            counter.set(0);
        }
        
        String selectedInstance = instances.get(currentIndex);
        
        // Perform health check on the selected instance
        if (!checkInstanceHealth(selectedInstance)) {
            LOGGER.log(Level.WARNING, "Selected instance is unhealthy: {0}", selectedInstance);
            
            // Try to find a healthy instance
            for (int i = 0; i < instanceCount; i++) {
                currentIndex = (currentIndex + 1) % instanceCount;
                selectedInstance = instances.get(currentIndex);
                
                if (checkInstanceHealth(selectedInstance)) {
                    return selectedInstance;
                }
            }
            
            // If all instances are unhealthy, return null
            LOGGER.log(Level.SEVERE, "All instances for service {0} are unhealthy", serviceName);
            return null;
        }
        
        return selectedInstance;
    }
    
    /**
     * Registers a service instance for load balancing.
     * 
     * @param serviceName the name of the service
     * @param instanceUrl the URL of the instance to register
     */
    public void registerInstance(String serviceName, String instanceUrl) {
        if (serviceName == null || serviceName.trim().isEmpty() || 
            instanceUrl == null || instanceUrl.trim().isEmpty()) {
            LOGGER.log(Level.WARNING, "Cannot register instance with null or empty service name or URL");
            return;
        }
        
        // Initialize the list if it doesn't exist
        serviceInstances.computeIfAbsent(serviceName, k -> Collections.synchronizedList(new ArrayList<>()));
        
        // Add the instance if it's not already registered and is healthy
        List<String> instances = serviceInstances.get(serviceName);
        if (!instances.contains(instanceUrl)) {
            // Check health before adding
            if (checkInstanceHealth(instanceUrl)) {
                instances.add(instanceUrl);
                LOGGER.log(Level.INFO, "Registered new instance {0} for service {1}", 
                    new Object[]{instanceUrl, serviceName});
            } else {
                LOGGER.log(Level.WARNING, "Instance {0} is unhealthy, not registering", instanceUrl);
            }
        } else {
            LOGGER.log(Level.FINE, "Instance {0} is already registered for service {1}", 
                new Object[]{instanceUrl, serviceName});
        }
    }
    
    /**
     * Checks the health of a service instance.
     * 
     * @param instanceUrl the URL of the instance to check
     * @return true if the instance is healthy, false otherwise
     */
    public boolean checkInstanceHealth(String instanceUrl) {
        try {
            // Append health endpoint if not already included
            String healthCheckUrl = instanceUrl;
            if (!healthCheckUrl.endsWith("/health") && !healthCheckUrl.endsWith("/actuator/health")) {
                healthCheckUrl = healthCheckUrl.endsWith("/") ? 
                    healthCheckUrl + "actuator/health" : 
                    healthCheckUrl + "/actuator/health";
            }
            
            URL url = new URL(healthCheckUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(HEALTH_CHECK_TIMEOUT_MS);
            connection.setReadTimeout(HEALTH_CHECK_TIMEOUT_MS);
            connection.setRequestMethod("GET");
            
            int responseCode = connection.getResponseCode();
            connection.disconnect();
            
            // Consider 2xx response codes as healthy
            boolean isHealthy = responseCode >= 200 && responseCode < 300;
            
            if (!isHealthy) {
                LOGGER.log(Level.WARNING, "Health check failed for {0} with response code {1}", 
                    new Object[]{instanceUrl, responseCode});
            }
            
            return isHealthy;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Health check failed for " + instanceUrl, e);
            return false;
        }
    }
    
    /**
     * Removes an instance from the service registry.
     * 
     * @param serviceName the name of the service
     * @param instanceUrl the URL of the instance to remove
     * @return true if the instance was removed, false otherwise
     */
    public boolean removeInstance(String serviceName, String instanceUrl) {
        List<String> instances = serviceInstances.get(serviceName);
        if (instances != null) {
            boolean removed = instances.remove(instanceUrl);
            if (removed) {
                LOGGER.log(Level.INFO, "Removed instance {0} from service {1}", 
                    new Object[]{instanceUrl, serviceName});
            }
            return removed;
        }
        return false;
    }
    
    /**
     * Gets all registered instances for a service.
     * 
     * @param serviceName the name of the service
     * @return an unmodifiable list of instance URLs
     */
    public List<String> getInstances(String serviceName) {
        List<String> instances = serviceInstances.get(serviceName);
        if (instances == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(instances));
    }
    
    /**
     * Gets the count of registered instances for a service.
     * 
     * @param serviceName the name of the service
     * @return the number of registered instances
     */
    public int getInstanceCount(String serviceName) {
        List<String> instances = serviceInstances.get(serviceName);
        return instances != null ? instances.size() : 0;
    }
    
    /**
     * Performs health checks on all registered instances.
     * Removes instances that fail health checks.
     */
    // TODO: Consider running this method periodically using a scheduled task
    public void performHealthChecks() {
        for (Map.Entry<String, List<String>> entry : serviceInstances.entrySet()) {
            String serviceName = entry.getKey();
            List<String> instances = new ArrayList<>(entry.getValue()); // Create a copy to avoid concurrent modification
            
            for (String instanceUrl : instances) {
                if (!checkInstanceHealth(instanceUrl)) {
                    removeInstance(serviceName, instanceUrl);
                    // FIXME: Add notification mechanism to alert about unhealthy instances
                }
            }
        }
    }
}
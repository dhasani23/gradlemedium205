package com.ecommerce.gateway.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URI;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service responsible for intelligent routing of requests to appropriate modules
 * based on request patterns. It works with the LoadBalancerService to distribute
 * requests across multiple service instances.
 */
@Service
public class RoutingService {

    private static final Logger logger = LoggerFactory.getLogger(RoutingService.class);
    
    private final LoadBalancerService loadBalancer;
    private final RestTemplate restTemplate;
    
    // Map of routing rules for different request patterns
    private Map<String, String> routingRules;
    
    // Simple cache for GET responses
    private Map<String, CacheEntry> responseCache;
    
    @Autowired
    public RoutingService(LoadBalancerService loadBalancer) {
        this.loadBalancer = loadBalancer;
        this.restTemplate = new RestTemplate();
        this.routingRules = new HashMap<>();
        this.responseCache = new ConcurrentHashMap<>();
    }
    
    /**
     * Initialize the routing rules
     */
    @PostConstruct
    public void init() {
        // Initialize basic routing rules
        routingRules.put("^/api/users/.*", "USER_SERVICE");
        routingRules.put("^/api/products/.*", "PRODUCT_SERVICE");
        routingRules.put("^/api/orders/.*", "ORDER_SERVICE");
        routingRules.put("^/api/auth/.*", "USER_SERVICE");
        routingRules.put("^/api/catalog/.*", "PRODUCT_SERVICE");
        routingRules.put("^/api/checkout/.*", "ORDER_SERVICE");
        routingRules.put("^/api/search/.*", "PRODUCT_SERVICE");
        
        logger.info("Routing service initialized with {} routing rules", routingRules.size());
    }
    
    /**
     * Determines the target service based on the request path
     * 
     * @param requestPath The path of the incoming request
     * @return The name of the target service
     */
    public String determineTargetService(String requestPath) {
        for (Map.Entry<String, String> rule : routingRules.entrySet()) {
            if (Pattern.matches(rule.getKey(), requestPath)) {
                logger.debug("Request path {} matches rule {} -> {}", requestPath, rule.getKey(), rule.getValue());
                return rule.getValue();
            }
        }
        
        // Default to product service if no rule matches
        logger.warn("No routing rule found for path: {}, defaulting to PRODUCT_SERVICE", requestPath);
        return "PRODUCT_SERVICE";
    }
    
    /**
     * Validates incoming request before routing
     * 
     * @param request The incoming request
     * @return True if the request is valid, false otherwise
     */
    public boolean validateRequest(HttpServletRequest request) {
        // Validate request method
        String method = request.getMethod();
        if (method == null) {
            logger.warn("Request has no method");
            return false;
        }
        
        // Validate request path
        String path = request.getRequestURI();
        if (path == null || path.trim().isEmpty()) {
            logger.warn("Request has no path");
            return false;
        }
        
        // Ensure path starts with /api
        if (!path.startsWith("/api")) {
            logger.warn("Request path does not start with /api: {}", path);
            return false;
        }
        
        // Additional validation could be added here
        
        return true;
    }
    
    /**
     * Forwards request to the determined target service
     * 
     * @param request The incoming request
     * @param targetService The target service name
     * @return ResponseEntity containing the response from the target service
     */
    public ResponseEntity<?> forwardRequest(HttpServletRequest request, String targetService) {
        try {
            String method = request.getMethod();
            String path = request.getRequestURI();
            
            // Get service instance URL from load balancer
            String serviceUrl = getServiceUrl(targetService);
            if (serviceUrl == null) {
                logger.error("No service URL available for target service: {}", targetService);
                return ResponseEntity.status(503).body("Service unavailable");
            }
            
            // Build target URL
            String fullUrl = buildTargetUrl(serviceUrl, path, request.getParameterMap());
            
            // Copy headers from the original request
            HttpHeaders headers = copyHeaders(request);
            
            // Create the request entity
            HttpEntity<?> requestEntity;
            if (hasBody(method)) {
                // Extract the body from the request
                String body = extractRequestBody(request);
                requestEntity = new HttpEntity<>(body, headers);
            } else {
                requestEntity = new HttpEntity<>(headers);
            }
            
            logger.debug("Forwarding request to: {} {}", method, fullUrl);
            
            // Execute the request
            ResponseEntity<String> response = restTemplate.exchange(
                    URI.create(fullUrl),
                    HttpMethod.valueOf(method),
                    requestEntity,
                    String.class
            );
            
            logger.debug("Received response with status: {}", response.getStatusCode());
            return response;
            
        } catch (Exception e) {
            logger.error("Error forwarding request to {}: {}", targetService, e.getMessage(), e);
            return ResponseEntity.status(500).body("Error forwarding request: " + e.getMessage());
        }
    }
    
    /**
     * Route request to User Management service
     */
    public ResponseEntity<?> routeToUserService(String path, String method, Map<String, String[]> parameters, HttpServletRequest request) {
        if (!validateRequest(request)) {
            return ResponseEntity.badRequest().body("Invalid request");
        }
        
        return forwardRequest(request, "USER_SERVICE");
    }
    
    /**
     * Route request to Product Catalog service
     */
    public ResponseEntity<?> routeToProductService(String path, String method, Map<String, String[]> parameters, HttpServletRequest request) {
        if (!validateRequest(request)) {
            return ResponseEntity.badRequest().body("Invalid request");
        }
        
        return forwardRequest(request, "PRODUCT_SERVICE");
    }
    
    /**
     * Route request to Order Processing service
     */
    public ResponseEntity<?> routeToOrderService(String path, String method, Map<String, String[]> parameters, HttpServletRequest request) {
        if (!validateRequest(request)) {
            return ResponseEntity.badRequest().body("Invalid request");
        }
        
        return forwardRequest(request, "ORDER_SERVICE");
    }
    
    /**
     * Get response from cache if available
     */
    public ResponseEntity<?> getFromCache(String path, Map<String, String[]> parameters) {
        String cacheKey = generateCacheKey(path, parameters);
        CacheEntry entry = responseCache.get(cacheKey);
        
        if (entry != null && !entry.isExpired()) {
            logger.debug("Cache hit for {}", cacheKey);
            return entry.getResponse();
        }
        
        logger.debug("Cache miss for {}", cacheKey);
        return null;
    }
    
    /**
     * Cache a response
     */
    public void cacheResponse(String path, Map<String, String[]> parameters, ResponseEntity<?> response) {
        // Only cache successful responses
        if (!response.getStatusCode().is2xxSuccessful()) {
            return;
        }
        
        String cacheKey = generateCacheKey(path, parameters);
        // Default TTL: 5 minutes
        long ttlMs = 5 * 60 * 1000;
        
        responseCache.put(cacheKey, new CacheEntry(response, ttlMs));
        logger.debug("Cached response for {} with TTL {}ms", cacheKey, ttlMs);
    }
    
    /**
     * Clear all cached responses
     */
    public void clearCache() {
        responseCache.clear();
        logger.info("Response cache cleared");
    }
    
    /**
     * Add a new routing rule
     * 
     * @param pathPattern The regex pattern to match against request paths
     * @param targetService The service to route matching requests to
     */
    public void addRoutingRule(String pathPattern, String targetService) {
        routingRules.put(pathPattern, targetService);
        logger.info("Added routing rule: {} -> {}", pathPattern, targetService);
    }
    
    /**
     * Remove a routing rule
     * 
     * @param pathPattern The pattern to remove
     * @return True if the rule was removed, false if it didn't exist
     */
    public boolean removeRoutingRule(String pathPattern) {
        String removed = routingRules.remove(pathPattern);
        if (removed != null) {
            logger.info("Removed routing rule: {}", pathPattern);
            return true;
        }
        return false;
    }
    
    /**
     * Get service URL from load balancer based on service name
     */
    private String getServiceUrl(String serviceName) {
        switch (serviceName) {
            case "USER_SERVICE":
                return loadBalancer.getNextUserServiceInstance();
            case "PRODUCT_SERVICE":
                return loadBalancer.getNextProductServiceInstance();
            case "ORDER_SERVICE":
                return loadBalancer.getNextOrderServiceInstance();
            default:
                logger.error("Unknown service name: {}", serviceName);
                return null;
        }
    }
    
    /**
     * Build the target URL including query parameters
     */
    private String buildTargetUrl(String serviceUrl, String path, Map<String, String[]> parameters) {
        // Extract the API part of the path (after /api)
        String apiPath = path.substring(path.indexOf("/api") + 4);
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(serviceUrl + apiPath);
        
        // Add query parameters
        parameters.forEach((key, values) -> {
            for (String value : values) {
                builder.queryParam(key, value);
            }
        });
        
        return builder.build().toUriString();
    }
    
    /**
     * Copy HTTP headers from servlet request to Spring's HttpHeaders
     */
    private HttpHeaders copyHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        
        if (headerNames != null) {
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                headers.set(headerName, request.getHeader(headerName));
            }
        }
        
        // Remove some headers that should be managed by the client
        headers.remove("host");
        headers.remove("content-length");
        
        return headers;
    }
    
    /**
     * Check if the HTTP method typically has a body
     */
    private boolean hasBody(String method) {
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method);
    }
    
    /**
     * Extract body from HTTP request
     */
    private String extractRequestBody(HttpServletRequest request) throws IOException {
        return request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
    }
    
    /**
     * Generate a cache key from path and parameters
     */
    private String generateCacheKey(String path, Map<String, String[]> parameters) {
        StringBuilder sb = new StringBuilder(path);
        
        if (parameters != null && !parameters.isEmpty()) {
            sb.append('?');
            parameters.forEach((key, values) -> {
                for (String value : values) {
                    sb.append(key).append('=').append(value).append('&');
                }
            });
            // Remove trailing &
            sb.setLength(sb.length() - 1);
        }
        
        return sb.toString();
    }
    
    /**
     * Inner class representing a cached response entry
     */
    private static class CacheEntry {
        private final ResponseEntity<?> response;
        private final long expirationTime;
        
        CacheEntry(ResponseEntity<?> response, long ttlMs) {
            this.response = response;
            this.expirationTime = System.currentTimeMillis() + ttlMs;
        }
        
        boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }
        
        ResponseEntity<?> getResponse() {
            return response;
        }
    }
}
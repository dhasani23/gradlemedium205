package com.ecommerce.gateway;

import com.ecommerce.gateway.service.RoutingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * ApiGatewayController serves as the entry point for all API calls to the e-commerce platform.
 * It routes incoming requests to the appropriate microservices based on the request path and type.
 * This controller implements cross-cutting concerns such as request logging, basic validation,
 * and error handling before passing the request to the specific service.
 */
@RestController
@RequestMapping("/api")
public class ApiGatewayController {

    private final RoutingService routingService;
    private final Logger logger;

    /**
     * Constructor for dependency injection
     * 
     * @param routingService Service for handling request routing logic
     */
    @Autowired
    public ApiGatewayController(RoutingService routingService) {
        this.routingService = routingService;
        this.logger = LoggerFactory.getLogger(ApiGatewayController.class);
    }

    /**
     * Routes user management related requests (authentication, registration, profile management)
     * to the appropriate User Management microservice endpoints.
     *
     * @param request The incoming HTTP request
     * @return ResponseEntity containing the response from the User Management service
     */
    @RequestMapping("/users/**")
    public ResponseEntity<?> routeUserRequests(HttpServletRequest request) {
        logger.info("Routing user request: {} {}", request.getMethod(), request.getRequestURI());
        
        try {
            // Extract relevant information from request
            String path = request.getRequestURI();
            String method = request.getMethod();
            Map<String, String[]> parameters = request.getParameterMap();
            
            // Check if this is a high-priority request
            boolean isHighPriority = isHighPriorityRequest(request);
            
            // Additional processing for user requests (e.g., token validation)
            validateUserToken(request);
            
            // Route the request to user management service
            ResponseEntity<?> response = routingService.routeToUserService(path, method, parameters, request);
            
            logger.debug("User service responded with status code: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Error routing user request", e);
            return handleRoutingError(e);
        }
    }

    /**
     * Routes product catalog related requests (browsing products, categories, search)
     * to the appropriate Product Catalog microservice endpoints.
     *
     * @param request The incoming HTTP request
     * @return ResponseEntity containing the response from the Product Catalog service
     */
    @RequestMapping("/products/**")
    public ResponseEntity<?> routeProductRequests(HttpServletRequest request) {
        logger.info("Routing product request: {} {}", request.getMethod(), request.getRequestURI());
        
        try {
            // Extract relevant information from request
            String path = request.getRequestURI();
            String method = request.getMethod();
            Map<String, String[]> parameters = request.getParameterMap();
            
            // Apply caching for GET requests to product catalog
            if ("GET".equalsIgnoreCase(method)) {
                ResponseEntity<?> cachedResponse = routingService.getFromCache(path, parameters);
                if (cachedResponse != null) {
                    logger.debug("Serving cached response for: {}", path);
                    return cachedResponse;
                }
            }
            
            // Route the request to product catalog service
            ResponseEntity<?> response = routingService.routeToProductService(path, method, parameters, request);
            
            // Cache GET responses
            if ("GET".equalsIgnoreCase(method)) {
                routingService.cacheResponse(path, parameters, response);
            }
            
            logger.debug("Product service responded with status code: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Error routing product request", e);
            return handleRoutingError(e);
        }
    }

    /**
     * Routes order processing related requests (checkout, payment, order status)
     * to the appropriate Order Processing microservice endpoints.
     *
     * @param request The incoming HTTP request
     * @return ResponseEntity containing the response from the Order Processing service
     */
    @RequestMapping("/orders/**")
    public ResponseEntity<?> routeOrderRequests(HttpServletRequest request) {
        logger.info("Routing order request: {} {}", request.getMethod(), request.getRequestURI());
        
        try {
            // Extract relevant information from request
            String path = request.getRequestURI();
            String method = request.getMethod();
            Map<String, String[]> parameters = request.getParameterMap();
            
            // For order requests, we need authentication
            if (!isAuthenticated(request)) {
                logger.warn("Unauthorized attempt to access orders API: {}", path);
                return ResponseEntity.status(401).body("Authentication required for order operations");
            }
            
            // Apply additional validation for order submission
            if (path.contains("/submit") && "POST".equalsIgnoreCase(method)) {
                validateOrderSubmission(request);
            }
            
            // Route the request to order processing service
            ResponseEntity<?> response = routingService.routeToOrderService(path, method, parameters, request);
            
            logger.debug("Order service responded with status code: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Error routing order request", e);
            return handleRoutingError(e);
        }
    }
    
    /**
     * Checks if the request is a high priority one (e.g., from premium customers)
     *
     * @param request The incoming HTTP request
     * @return boolean indicating if the request is high priority
     */
    private boolean isHighPriorityRequest(HttpServletRequest request) {
        // FIXME: Implement proper priority detection logic based on user tier
        String userTier = request.getHeader("X-User-Tier");
        return "premium".equalsIgnoreCase(userTier) || "vip".equalsIgnoreCase(userTier);
    }
    
    /**
     * Validates the user token from the authorization header
     *
     * @param request The incoming HTTP request
     * @throws SecurityException if token validation fails
     */
    private void validateUserToken(HttpServletRequest request) {
        // TODO: Implement proper token validation using JWT or OAuth
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.debug("No token provided or invalid token format");
            // For now, we're allowing requests without proper auth for development
        }
    }
    
    /**
     * Checks if the current request is authenticated
     *
     * @param request The incoming HTTP request
     * @return boolean indicating if the request is authenticated
     */
    private boolean isAuthenticated(HttpServletRequest request) {
        // TODO: Implement proper authentication check
        String authHeader = request.getHeader("Authorization");
        return authHeader != null && authHeader.startsWith("Bearer ");
    }
    
    /**
     * Validates an order submission request
     *
     * @param request The incoming order submission request
     * @throws IllegalArgumentException if validation fails
     */
    private void validateOrderSubmission(HttpServletRequest request) {
        // TODO: Implement comprehensive order validation
        logger.debug("Validating order submission");
        
        // This is a placeholder for actual validation logic
        // In a real implementation, we would validate order details, payment info, etc.
    }
    
    /**
     * Handles errors that occur during request routing
     *
     * @param e The exception that occurred
     * @return An appropriate error response
     */
    private ResponseEntity<?> handleRoutingError(Exception e) {
        // Different error handling based on exception type
        if (e instanceof SecurityException) {
            return ResponseEntity.status(403).body("Access denied: " + e.getMessage());
        } else if (e instanceof IllegalArgumentException) {
            return ResponseEntity.badRequest().body("Invalid request: " + e.getMessage());
        } else {
            // For unexpected errors, return a generic server error
            return ResponseEntity.status(500).body("Internal server error occurred");
        }
    }
}
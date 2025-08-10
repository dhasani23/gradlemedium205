package com.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;

/**
 * CORS configuration for enabling cross-origin requests from frontend applications.
 * This configuration allows controlled access from different origins to the API endpoints.
 * 
 * Cross-Origin Resource Sharing (CORS) is a mechanism that uses additional HTTP headers to tell browsers
 * to give a web application running at one origin access to selected resources from a different origin.
 */
@Configuration
public class CorsConfig {

    /**
     * Configures CORS settings for the application.
     * 
     * @return A CorsConfigurationSource with appropriate CORS settings
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allow requests from specified origins - these should be adjusted for production environments
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:3000",  // Local development frontend
            "http://localhost:4200",  // Angular development server
            "https://ecommerce-ui.example.com"  // Production frontend
            // TODO: Add additional production domains as needed
        ));
        
        // Allow common HTTP methods
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"
        ));
        
        // Allow sending and receiving cookies across domains
        configuration.setAllowCredentials(true);
        
        // Allow all headers
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization", 
            "Content-Type", 
            "X-Requested-With", 
            "Accept", 
            "Origin", 
            "Access-Control-Request-Method", 
            "Access-Control-Request-Headers"
        ));
        
        // Expose headers that JavaScript can access
        configuration.setExposedHeaders(Arrays.asList(
            "Access-Control-Allow-Origin",
            "Access-Control-Allow-Credentials",
            "Authorization"
        ));
        
        // Set how long the browser should cache preflight results (in seconds)
        configuration.setMaxAge(3600L);
        
        // Apply CORS configuration to all paths
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    /**
     * Creates a CORS filter bean for the application.
     * This filter applies the CORS configuration to HTTP requests.
     * 
     * @return A CorsFilter with the configured CorsConfigurationSource
     */
    @Bean
    public CorsFilter corsFilter() {
        // FIXME: If security requirements change, this might need adjustment
        // to work correctly with Spring Security's filter chain
        CorsFilter corsFilter = new CorsFilter(corsConfigurationSource());
        
        return corsFilter;
    }
}
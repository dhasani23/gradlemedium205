package com.gradlemedium205.usermanagement.security;

import com.gradlemedium205.usermanagement.service.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

// Import Jakarta Servlet Filter classes
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

// Import Spring Security's OncePerRequestFilter that's compatible with Jakarta Servlet API
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filter for JWT based authentication.
 * This filter intercepts incoming requests, extracts and validates JWT tokens,
 * and sets up Spring Security context if the token is valid.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    /**
     * Constructor for dependency injection.
     *
     * @param jwtService Service for JWT token operations
     * @param userDetailsService Service for loading user details
     */
    @Autowired
    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Main filter method that processes each HTTP request.
     * Extracts JWT token from the request, validates it, and sets up authentication context.
     *
     * @param request The HTTP request
     * @param response The HTTP response
     * @param filterChain Filter chain for request processing
     * @throws ServletException If servlet exception occurs
     * @throws IOException If I/O exception occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        try {
            // Extract JWT token from request
            String jwt = extractTokenFromRequest(request);
            
            // Process token if it exists and is valid
            if (StringUtils.hasText(jwt) && jwtService.validateToken(jwt)) {
                // Extract username from token
                String username = jwtService.getUsernameFromToken(jwt);
                
                // Set authentication context if username is valid
                if (StringUtils.hasText(username) && SecurityContextHolder.getContext().getAuthentication() == null) {
                    setAuthenticationContext(username, request);
                    logger.debug("JWT authentication successful for user: {}", username);
                }
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e.getMessage());
            // Allow request to proceed without authentication
            // Security configurations will determine if the request should be rejected
        }
        
        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }

    /**
     * Extracts JWT token from HTTP request header.
     * Looks for token in Authorization header with "Bearer " prefix.
     *
     * @param request The HTTP request
     * @return The extracted JWT token or null if not found
     */
    protected String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            // Remove "Bearer " prefix to get the actual token
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        
        // If no token found in Authorization header, check for token in request parameter
        // This is optional and depends on your application requirements
        String paramToken = request.getParameter("token");
        if (StringUtils.hasText(paramToken)) {
            logger.debug("JWT token found in request parameter");
            return paramToken;
        }
        
        return null;
    }

    /**
     * Sets authentication context for the current request.
     * Loads user details and creates authentication token.
     *
     * @param username The username from JWT token
     * @param request The HTTP request
     */
    protected void setAuthenticationContext(String username, HttpServletRequest request) {
        // Load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        
        // Create authentication token
        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        
        // Set request details in authentication token
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        
        // Set authentication in security context
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Log authentication success
        logger.debug("Authentication context set for user: {}", username);
    }
}
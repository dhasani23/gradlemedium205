package com.gradlemedium205.usermanagement.controller;

import com.gradlemedium205.usermanagement.dto.AuthenticationResponse;
import com.gradlemedium205.usermanagement.dto.LoginRequest;
import com.gradlemedium205.usermanagement.service.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * REST controller for authentication operations including login, logout, and token refresh.
 * This controller provides endpoints for user authentication, session management and token validation.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private static final Logger logger = Logger.getLogger(AuthenticationController.class.getName());
    
    private final AuthenticationService authenticationService;

    @Autowired
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Authenticates a user and returns an access token if credentials are valid.
     *
     * @param loginRequest The login credentials (username/email and password)
     * @return ResponseEntity containing authentication tokens and user information
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            logger.info("Login attempt for user: " + loginRequest.getUsername());
            
            // Input validation
            if (loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
                logger.warning("Login attempt with missing credentials");
                return ResponseEntity.badRequest().build();
            }
            
            // Process authentication request
            AuthenticationResponse response = authenticationService.authenticate(loginRequest);
            
            if (response != null) {
                logger.info("Login successful for user: " + loginRequest.getUsername());
                return ResponseEntity.ok(response);
            } else {
                // This should not happen if service is properly implemented
                // FIXME: Improve error handling to provide more specific error messages
                logger.warning("Authentication failed with null response");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        } catch (Exception e) {
            // Log the exception but don't expose details to client
            logger.log(Level.SEVERE, "Authentication error", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * Logs out the current user by invalidating their session and/or token.
     *
     * @param request The HTTP request containing authentication headers
     * @return ResponseEntity with no content on successful logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        try {
            // Extract token from Authorization header
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                
                // Perform logout using the authentication service
                authenticationService.logout(token);
                logger.info("User logged out successfully");
                return ResponseEntity.ok().build();
            }
            
            logger.warning("Logout attempt without proper authorization header");
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error during logout", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Refreshes an expired access token using a valid refresh token.
     *
     * @param refreshToken The refresh token to use for generating a new access token
     * @return ResponseEntity containing new authentication tokens
     */
    @PostMapping("/token/refresh")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestParam String refreshToken) {
        try {
            // Validate input
            if (refreshToken == null || refreshToken.trim().isEmpty()) {
                logger.warning("Token refresh attempt with empty refresh token");
                return ResponseEntity.badRequest().build();
            }
            
            // Process token refresh
            AuthenticationResponse response = authenticationService.refreshToken(refreshToken);
            
            if (response != null) {
                logger.info("Token refreshed successfully");
                return ResponseEntity.ok(response);
            } else {
                // This typically means the refresh token was invalid or expired
                logger.warning("Token refresh failed - invalid or expired token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error refreshing token", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Validates a JWT token and returns its validity status.
     *
     * @param token The JWT token to validate
     * @return ResponseEntity containing a boolean indicating token validity
     */
    @GetMapping("/token/validate")
    public ResponseEntity<Boolean> validateToken(@RequestParam String token) {
        try {
            // Validate input
            if (token == null || token.trim().isEmpty()) {
                logger.warning("Token validation attempt with empty token");
                return ResponseEntity.badRequest().build();
            }
            
            // Validate token
            boolean isValid = authenticationService.validateToken(token);
            
            // Return validation result
            logger.info("Token validation result: " + isValid);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error validating token", e);
            
            // TODO: Consider if returning false would be better than an error status
            // Since this is a validation endpoint, clients might expect a boolean response
            // even for malformed tokens
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
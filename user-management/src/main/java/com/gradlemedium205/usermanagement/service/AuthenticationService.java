package com.gradlemedium205.usermanagement.service;

import com.gradlemedium205.usermanagement.dto.AuthenticationResponse;
import com.gradlemedium205.usermanagement.dto.LoginRequest;
import com.gradlemedium205.usermanagement.exception.UserManagementException;
import com.gradlemedium205.usermanagement.model.User;
import com.gradlemedium205.usermanagement.model.UserSession;
import com.gradlemedium205.usermanagement.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Authentication service handling user login, logout, and token management.
 * This service provides functionality for authenticating users, managing user sessions,
 * handling JWT tokens, and performing user-related security operations.
 */
@Service
public class AuthenticationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    
    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final SessionService sessionService;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;

    /**
     * Constructor for AuthenticationService with dependency injection.
     * 
     * @param userRepository Repository for user data access
     * @param passwordService Service for password validation
     * @param sessionService Service for session management
     * @param jwtService Service for JWT token operations
     * @param userDetailsService Service for loading user details
     * @param authenticationManager Spring Security authentication manager
     */
    @Autowired
    public AuthenticationService(
            UserRepository userRepository,
            PasswordService passwordService,
            SessionService sessionService,
            JwtService jwtService,
            UserDetailsService userDetailsService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.sessionService = sessionService;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Authenticates user credentials and returns authentication response with tokens.
     * Updates the user's last login date and resets failed login attempts on successful authentication.
     *
     * @param loginRequest Contains login credentials (username/email and password)
     * @return AuthenticationResponse containing access token, refresh token and user details
     * @throws UserManagementException if authentication fails
     */
    public AuthenticationResponse authenticate(LoginRequest loginRequest) {
        try {
            // Attempt authentication with Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );
            
            // Set the authentication in the security context
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Get user details from authenticated principal
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            
            // Find the user entity
            User user = userRepository.findByUsernameOrEmail(
                    userDetails.getUsername(),
                    userDetails.getUsername())
                    .orElseThrow(() -> new UserManagementException(
                            "USER_NOT_FOUND", 
                            "User not found after authentication"));
            
            // Update login metrics
            user.resetFailedLoginAttempts();
            user.setLastLoginDate(java.time.LocalDateTime.now());
            userRepository.save(user);
            
            // Create a new session
            // FIXME: Implement logic to extract IP and user agent from HttpServletRequest
            UserSession session = sessionService.createSession(
                    user, "127.0.0.1", "Unknown");
            
            // Generate tokens
            String accessToken = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);
            
            // Extract roles from authorities
            Set<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toSet());
            
            // Build and return the authentication response
            return new AuthenticationResponse(
                    accessToken,
                    refreshToken,
                    "Bearer",
                    jwtService.getJwtExpiration() / 1000,  // Convert to seconds
                    user.getId(),
                    user.getUsername(),
                    roles
            );
            
        } catch (BadCredentialsException e) {
            logger.warn("Failed login attempt for user: {}", loginRequest.getUsernameOrEmail());
            
            // Increment failed login attempts for security monitoring
            userRepository.findByUsernameOrEmail(
                    loginRequest.getUsernameOrEmail(), 
                    loginRequest.getUsernameOrEmail())
                    .ifPresent(user -> {
                        user.incrementFailedLoginAttempts();
                        userRepository.save(user);
                    });
                    
            throw new UserManagementException(
                    "INVALID_CREDENTIALS",
                    "Invalid username/email or password");
        }
    }

    /**
     * Logs out a user by invalidating their session.
     *
     * @param sessionId The ID of the session to invalidate
     */
    public void logout(String sessionId) {
        logger.info("Logging out user with session ID: {}", sessionId);
        
        if (sessionId == null || sessionId.isEmpty()) {
            logger.warn("Attempted logout with null or empty session ID");
            return;
        }
        
        try {
            sessionService.invalidateSession(sessionId);
            logger.info("Successfully invalidated session: {}", sessionId);
        } catch (Exception e) {
            logger.error("Error during logout for session {}: {}", sessionId, e.getMessage());
            throw new UserManagementException("LOGOUT_FAILED", 
                "Failed to invalidate the session", e);
        }
    }

    /**
     * Refreshes an expired access token using a valid refresh token.
     *
     * @param refreshToken The refresh token to use for generating a new access token
     * @return New AuthenticationResponse with fresh tokens
     * @throws UserManagementException if the refresh token is invalid or expired
     */
    public AuthenticationResponse refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new UserManagementException("INVALID_TOKEN", "Refresh token is missing");
        }
        
        try {
            // Extract username from refresh token
            String username = jwtService.extractUsername(refreshToken);
            
            if (username == null) {
                throw new UserManagementException("INVALID_TOKEN", "Unable to extract username from token");
            }
            
            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // Validate the refresh token
            if (!jwtService.isTokenValid(refreshToken, userDetails)) {
                throw new UserManagementException("INVALID_TOKEN", "Refresh token is invalid or expired");
            }
            
            // Find the user
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UserManagementException("USER_NOT_FOUND", "User not found"));
            
            // Generate new tokens
            String accessToken = jwtService.generateToken(userDetails);
            String newRefreshToken = jwtService.generateRefreshToken(userDetails);
            
            // Extract roles from authorities
            Set<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toSet());
            
            // Build and return the authentication response
            return new AuthenticationResponse(
                    accessToken,
                    newRefreshToken,
                    "Bearer",
                    jwtService.getJwtExpiration() / 1000,
                    user.getId(),
                    user.getUsername(),
                    roles
            );
            
        } catch (UserManagementException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error refreshing token: {}", e.getMessage());
            throw new UserManagementException("TOKEN_REFRESH_FAILED", 
                "Failed to refresh token", e);
        }
    }

    /**
     * Validates a JWT token.
     *
     * @param token The token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        
        try {
            String username = jwtService.extractUsername(token);
            
            if (username == null) {
                return false;
            }
            
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            return jwtService.isTokenValid(token, userDetails);
            
        } catch (Exception e) {
            logger.debug("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extracts user information from a JWT token.
     *
     * @param token The JWT token to extract user information from
     * @return Optional containing the user if found and token is valid, empty otherwise
     */
    public Optional<User> getUserFromToken(String token) {
        if (token == null || token.isEmpty()) {
            return Optional.empty();
        }
        
        try {
            String username = jwtService.extractUsername(token);
            
            if (username == null) {
                return Optional.empty();
            }
            
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            if (!jwtService.isTokenValid(token, userDetails)) {
                return Optional.empty();
            }
            
            return userRepository.findByUsername(username);
            
        } catch (Exception e) {
            logger.error("Error extracting user from token: {}", e.getMessage());
            return Optional.empty();
        }
    }
    
    /**
     * Convenience method for use in controller advice and security filters.
     * Returns the current authenticated user if available.
     * 
     * @return Optional containing the authenticated user if available, empty otherwise
     */
    public Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() || 
                authentication.getPrincipal().equals("anonymousUser")) {
            return Optional.empty();
        }
        
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        return userRepository.findByUsername(username);
    }

    /**
     * Helper method to validate if current user has permission to access a specific user's data.
     * Used for authorization checks in controllers.
     * 
     * @param userId The user ID to check access for
     * @return true if access is allowed, false otherwise
     * @throws UserManagementException if validation fails
     */
    public boolean hasUserAccess(Long userId) {
        // TODO: Implement proper authorization check using roles and permissions
        Optional<User> currentUser = getCurrentUser();
        
        if (!currentUser.isPresent()) {
            return false;
        }
        
        // Admin role has access to all users
        // FIXME: Replace with proper role-based check
        if (hasAdminRole(currentUser.get())) {
            return true;
        }
        
        // Users can only access their own data
        return currentUser.get().getId().equals(userId);
    }
    
    /**
     * Temporary helper method to check for admin role.
     * This should be replaced with a proper role check implementation.
     */
    private boolean hasAdminRole(User user) {
        // TODO: Implement proper role checking
        return false;
    }
}
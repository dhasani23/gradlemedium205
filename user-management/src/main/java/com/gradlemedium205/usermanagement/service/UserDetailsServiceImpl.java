package com.gradlemedium205.usermanagement.service;

import com.gradlemedium205.usermanagement.exception.UserManagementException;
import com.gradlemedium205.usermanagement.model.Role;
import com.gradlemedium205.usermanagement.model.User;
import com.gradlemedium205.usermanagement.repository.UserRepository;
import com.gradlemedium205.usermanagement.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of Spring Security's UserDetailsService
 * This service loads user-specific data for authentication purposes.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    
    private final UserRepository userRepository;
    private final RoleService roleService;

    /**
     * Constructor for dependency injection
     * 
     * @param userRepository Repository for user data access
     * @param roleService Service for retrieving user roles
     */
    @Autowired
    public UserDetailsServiceImpl(UserRepository userRepository, RoleService roleService) {
        this.userRepository = userRepository;
        this.roleService = roleService;
    }

    /**
     * Loads user details for Spring Security authentication
     * This method is called by Spring Security when a user attempts to authenticate
     * 
     * @param usernameOrEmail Username or email of the user trying to authenticate
     * @return UserDetails implementation containing user information
     * @throws UsernameNotFoundException if user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        logger.debug("Loading user details for authentication: {}", usernameOrEmail);
        
        // Find user by username or email
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
            .orElseThrow(() -> {
                logger.error("User not found with username or email: {}", usernameOrEmail);
                return new UsernameNotFoundException("User not found with username or email: " + usernameOrEmail);
            });
        
        // Check if user account is enabled
        if (!user.getEnabled()) {
            logger.warn("User account is disabled: {}", usernameOrEmail);
            throw new UserManagementException("USER_DISABLED", "User account is disabled");
        }

        // Create UserPrincipal with user details and roles
        return createUserPrincipal(user);
    }

    /**
     * Creates UserPrincipal from User entity
     * Fetches roles from RoleService and builds a UserPrincipal
     * 
     * @param user User entity
     * @return UserPrincipal containing user information and authorities
     */
    public UserPrincipal createUserPrincipal(User user) {
        try {
            // Get user roles
            List<Role> roles = roleService.getUserRoles(user.getId());
            
            // Extract role names
            List<String> roleNames = roles.stream()
                .filter(Role::getActive)
                .map(Role::getName)
                .collect(Collectors.toList());
            
            logger.debug("Creating UserPrincipal for user: {} with roles: {}", user.getUsername(), roleNames);
            
            // Create and return UserPrincipal
            return UserPrincipal.create(user, roleNames);
        } catch (Exception e) {
            logger.error("Error creating UserPrincipal for user: {}", user.getUsername(), e);
            throw new UserManagementException("Failed to create user principal", e);
        }
    }
}
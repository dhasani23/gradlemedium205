package com.gradlemedium205.usermanagement.controller;

import com.gradlemedium205.usermanagement.dto.UserProfileResponse;
import com.gradlemedium205.usermanagement.dto.UserRegistrationRequest;
import com.gradlemedium205.usermanagement.dto.UserUpdateRequest;
import com.gradlemedium205.usermanagement.exception.UserManagementException;
import com.gradlemedium205.usermanagement.model.User;
import com.gradlemedium205.usermanagement.model.UserProfile;
import com.gradlemedium205.usermanagement.service.UserService;
import com.gradlemedium205.usermanagement.util.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Optional;

/**
 * REST controller for user-related operations including registration,
 * profile management, and user information retrieval.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    private final UserService userService;
    private final UserMapper userMapper;
    
    /**
     * Constructs a new UserController with required dependencies.
     * 
     * @param userService Service for user operations
     * @param userMapper Mapper for converting entities to DTOs
     */
    @Autowired
    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }
    
    /**
     * Registers a new user account.
     * 
     * @param registrationRequest User registration data
     * @return ResponseEntity containing the user profile data
     */
    @PostMapping("/register")
    public ResponseEntity<UserProfileResponse> registerUser(@Valid @RequestBody UserRegistrationRequest registrationRequest) {
        logger.info("Received user registration request");
        
        try {
            User newUser = userService.registerUser(registrationRequest);
            UserProfileResponse response = userMapper.toUserProfileResponse(newUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (UserManagementException e) {
            logger.warn("Registration failed: {}", e.getMessage());
            throw e; // Let the exception handler deal with it
        } catch (Exception e) {
            logger.error("Unexpected error during registration", e);
            throw new UserManagementException("USR_UNEXPECTED_ERROR", "Registration failed due to an unexpected error");
        }
    }
    
    /**
     * Retrieves user profile information.
     * 
     * @param userId ID of the user
     * @return ResponseEntity containing the user profile data
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable Long userId) {
        logger.info("Retrieving user profile for user ID: {}", userId);
        
        Optional<User> userOpt = userService.getUserById(userId);
        if (!userOpt.isPresent()) {
            logger.warn("User not found. User ID: {}", userId);
            throw new UserManagementException("USR_NOT_FOUND", "User not found");
        }
        
        UserProfileResponse response = userMapper.toUserProfileResponse(userOpt.get());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Updates user profile information.
     * 
     * @param userId ID of the user to update
     * @param updateRequest Updated profile data
     * @return ResponseEntity containing the updated user profile data
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> updateUserProfile(@PathVariable Long userId, 
                                                               @Valid @RequestBody UserUpdateRequest updateRequest) {
        logger.info("Updating user profile for user ID: {}", userId);
        
        try {
            UserProfile updatedProfile = userService.updateUserProfile(userId, updateRequest);
            UserProfileResponse response = userMapper.toUserProfileResponse(updatedProfile.getUser());
            return ResponseEntity.ok(response);
        } catch (UserManagementException e) {
            logger.warn("Profile update failed: {}", e.getMessage());
            throw e; // Let the exception handler deal with it
        } catch (Exception e) {
            logger.error("Unexpected error during profile update", e);
            throw new UserManagementException("USR_UNEXPECTED_ERROR", "Profile update failed due to an unexpected error");
        }
    }
    
    /**
     * Changes user password.
     * 
     * @param userId ID of the user
     * @param oldPassword Current password
     * @param newPassword New password
     * @return ResponseEntity with no content on success
     */
    @PostMapping("/{userId}/change-password")
    public ResponseEntity<Void> changePassword(@PathVariable Long userId,
                                             @RequestParam String oldPassword,
                                             @RequestParam String newPassword) {
        logger.info("Processing password change request for user ID: {}", userId);
        
        try {
            // FIXME: Consider using a DTO instead of request parameters for better security
            userService.changePassword(userId, oldPassword, newPassword);
            return ResponseEntity.noContent().build();
        } catch (UserManagementException e) {
            logger.warn("Password change failed: {}", e.getMessage());
            throw e; // Let the exception handler deal with it
        } catch (Exception e) {
            logger.error("Unexpected error during password change", e);
            throw new UserManagementException("USR_UNEXPECTED_ERROR", "Password change failed due to an unexpected error");
        }
    }
    
    /**
     * Enables a user account.
     * 
     * @param userId ID of the user to enable
     * @return ResponseEntity with no content on success
     */
    @PostMapping("/{userId}/enable")
    public ResponseEntity<Void> enableUser(@PathVariable Long userId) {
        logger.info("Enabling user account for user ID: {}", userId);
        
        try {
            userService.enableUser(userId);
            return ResponseEntity.noContent().build();
        } catch (UserManagementException e) {
            logger.warn("User enablement failed: {}", e.getMessage());
            throw e; // Let the exception handler deal with it
        } catch (Exception e) {
            logger.error("Unexpected error during user enablement", e);
            throw new UserManagementException("USR_UNEXPECTED_ERROR", "User enablement failed due to an unexpected error");
        }
    }
    
    /**
     * Disables a user account.
     * 
     * @param userId ID of the user to disable
     * @return ResponseEntity with no content on success
     */
    @PostMapping("/{userId}/disable")
    public ResponseEntity<Void> disableUser(@PathVariable Long userId) {
        logger.info("Disabling user account for user ID: {}", userId);
        
        try {
            userService.disableUser(userId);
            return ResponseEntity.noContent().build();
        } catch (UserManagementException e) {
            logger.warn("User disablement failed: {}", e.getMessage());
            throw e; // Let the exception handler deal with it
        } catch (Exception e) {
            logger.error("Unexpected error during user disablement", e);
            throw new UserManagementException("USR_UNEXPECTED_ERROR", "User disablement failed due to an unexpected error");
        }
    }
    
    // TODO: Add endpoint to handle account verification
    // TODO: Add endpoint for password reset functionality
    // TODO: Add endpoint for bulk user operations for admin purposes
}
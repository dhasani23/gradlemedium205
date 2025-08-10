package com.gradlemedium205.usermanagement.service;

import com.gradlemedium205.usermanagement.dto.UserRegistrationRequest;
import com.gradlemedium205.usermanagement.dto.UserUpdateRequest;
import com.gradlemedium205.usermanagement.exception.UserManagementException;
import com.gradlemedium205.usermanagement.model.User;
import com.gradlemedium205.usermanagement.model.UserProfile;
import com.gradlemedium205.usermanagement.repository.UserProfileRepository;
import com.gradlemedium205.usermanagement.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Main user service providing business logic for user operations including registration,
 * authentication, and profile management.
 */
@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordService passwordService;
    private final NotificationService notificationService;
    private final UserValidationService userValidationService;

    /**
     * Constructs a new UserService with required dependencies.
     *
     * @param userRepository Repository for user data access operations
     * @param userProfileRepository Repository for user profile data access operations
     * @param passwordService Service for password operations
     * @param notificationService Service for sending notifications
     * @param userValidationService Service for user data validation
     */
    @Autowired
    public UserService(UserRepository userRepository,
                      UserProfileRepository userProfileRepository,
                      PasswordService passwordService,
                      NotificationService notificationService,
                      UserValidationService userValidationService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordService = passwordService;
        this.notificationService = notificationService;
        this.userValidationService = userValidationService;
    }

    /**
     * Registers a new user with validation and notification.
     *
     * @param registrationRequest the user registration data
     * @return the newly created User entity
     * @throws UserManagementException if validation fails or user already exists
     */
    @Transactional
    public User registerUser(UserRegistrationRequest registrationRequest) {
        logger.info("Processing user registration request for username: {}", registrationRequest.getUsername());
        
        // Validate registration data
        List<String> validationErrors = userValidationService.validateRegistrationRequest(registrationRequest);
        if (!validationErrors.isEmpty()) {
            logger.warn("Registration validation failed for username: {}", registrationRequest.getUsername());
            throw new UserManagementException("USR_INVALID_DATA", "Invalid registration data")
                    .addDetail("errors", validationErrors);
        }
        
        // Check if username or email already exists
        if (userRepository.existsByUsername(registrationRequest.getUsername())) {
            logger.warn("Username already exists: {}", registrationRequest.getUsername());
            throw new UserManagementException("USR_DUPLICATE_USERNAME", "Username already exists");
        }
        
        if (userRepository.existsByEmail(registrationRequest.getEmail())) {
            logger.warn("Email already exists: {}", registrationRequest.getEmail());
            throw new UserManagementException("USR_DUPLICATE_EMAIL", "Email already exists");
        }
        
        // Create user entity
        User user = new User();
        user.setUsername(registrationRequest.getUsername());
        user.setEmail(registrationRequest.getEmail());
        user.setFirstName(registrationRequest.getFirstName());
        user.setLastName(registrationRequest.getLastName());
        user.setPasswordHash(passwordService.encryptPassword(registrationRequest.getPassword()));
        user.setEnabled(true);
        user.setEmailVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        // Save user
        User savedUser = userRepository.save(user);
        logger.debug("Saved new user with ID: {}", savedUser.getId());
        
        // Create and save user profile
        UserProfile profile = new UserProfile();
        profile.setUser(savedUser);
        profile.setPhoneNumber(registrationRequest.getPhoneNumber());
        profile.setDateOfBirth(registrationRequest.getDateOfBirth());
        
        userProfileRepository.save(profile);
        logger.debug("Saved user profile for user ID: {}", savedUser.getId());
        
        // Send welcome notification
        try {
            notificationService.sendWelcomeNotification(savedUser);
        } catch (Exception e) {
            // Log but don't fail the registration process
            logger.error("Failed to send welcome notification to user: {}", savedUser.getId(), e);
        }
        
        logger.info("User registration completed successfully for user ID: {}", savedUser.getId());
        return savedUser;
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param userId the user's ID
     * @return Optional containing the user if found, or empty if not found
     */
    public Optional<User> getUserById(Long userId) {
        logger.debug("Retrieving user by ID: {}", userId);
        return userRepository.findById(userId);
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username the username to search for
     * @return Optional containing the user if found, or empty if not found
     */
    public Optional<User> getUserByUsername(String username) {
        logger.debug("Retrieving user by username: {}", username);
        return userRepository.findByUsername(username);
    }

    /**
     * Updates user profile information.
     *
     * @param userId the ID of the user to update
     * @param updateRequest the update request containing new profile data
     * @return the updated UserProfile
     * @throws UserManagementException if user is not found or validation fails
     */
    @Transactional
    public UserProfile updateUserProfile(Long userId, UserUpdateRequest updateRequest) {
        logger.info("Processing profile update request for user ID: {}", userId);
        
        // Validate update request
        List<String> validationErrors = userValidationService.validateUpdateRequest(updateRequest);
        if (!validationErrors.isEmpty()) {
            logger.warn("Profile update validation failed for user ID: {}", userId);
            throw new UserManagementException("USR_INVALID_DATA", "Invalid profile data")
                    .addDetail("errors", validationErrors);
        }
        
        // Find user and profile
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found for profile update. User ID: {}", userId);
                    return new UserManagementException("USR_NOT_FOUND", "User not found");
                });
        
        Optional<UserProfile> existingProfileOpt = userProfileRepository.findByUser(user);
        
        UserProfile profile;
        if (existingProfileOpt.isPresent()) {
            profile = existingProfileOpt.get();
        } else {
            // Create new profile if one doesn't exist
            logger.info("Creating new profile for user ID: {}", userId);
            profile = new UserProfile();
            profile.setUser(user);
        }
        
        // Update user fields
        if (updateRequest.getFirstName() != null) {
            user.setFirstName(updateRequest.getFirstName());
        }
        
        if (updateRequest.getLastName() != null) {
            user.setLastName(updateRequest.getLastName());
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Update profile fields
        if (updateRequest.getPhoneNumber() != null) {
            profile.setPhoneNumber(updateRequest.getPhoneNumber());
        }
        
        if (updateRequest.getDateOfBirth() != null) {
            profile.setDateOfBirth(updateRequest.getDateOfBirth());
        }
        
        if (updateRequest.getAddress() != null) {
            profile.setAddress(updateRequest.getAddress());
        }
        
        if (updateRequest.getCity() != null) {
            profile.setCity(updateRequest.getCity());
        }
        
        if (updateRequest.getState() != null) {
            profile.setState(updateRequest.getState());
        }
        
        if (updateRequest.getZipCode() != null) {
            profile.setZipCode(updateRequest.getZipCode());
        }
        
        if (updateRequest.getCountry() != null) {
            profile.setCountry(updateRequest.getCountry());
        }
        
        // Save profile
        UserProfile updatedProfile = userProfileRepository.save(profile);
        
        // Send notification about profile update
        try {
            notificationService.sendProfileUpdateNotification(user);
        } catch (Exception e) {
            // Log but don't fail the update process
            logger.error("Failed to send profile update notification to user: {}", user.getId(), e);
        }
        
        logger.info("User profile updated successfully for user ID: {}", userId);
        return updatedProfile;
    }

    /**
     * Enables a user account.
     *
     * @param userId the ID of the user to enable
     * @throws UserManagementException if the user is not found
     */
    @Transactional
    public void enableUser(Long userId) {
        logger.info("Enabling user account with ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found for enabling account. User ID: {}", userId);
                    return new UserManagementException("USR_NOT_FOUND", "User not found");
                });
        
        if (user.isEnabled()) {
            logger.debug("User account already enabled. User ID: {}", userId);
            return;
        }
        
        user.setEnabled(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        logger.info("User account enabled successfully. User ID: {}", userId);
        
        // FIXME: Consider sending a notification to the user about account enablement
    }

    /**
     * Disables a user account.
     *
     * @param userId the ID of the user to disable
     * @throws UserManagementException if the user is not found
     */
    @Transactional
    public void disableUser(Long userId) {
        logger.info("Disabling user account with ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found for disabling account. User ID: {}", userId);
                    return new UserManagementException("USR_NOT_FOUND", "User not found");
                });
        
        if (!user.isEnabled()) {
            logger.debug("User account already disabled. User ID: {}", userId);
            return;
        }
        
        user.setEnabled(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        logger.info("User account disabled successfully. User ID: {}", userId);
        
        // TODO: Implement logic to invalidate all active sessions for this user
        // TODO: Send notification to user about account disablement
    }

    /**
     * Changes user password with validation.
     *
     * @param userId the ID of the user
     * @param oldPassword the current password for verification
     * @param newPassword the new password to set
     * @throws UserManagementException if the user is not found, current password is invalid,
     *         or new password fails validation
     */
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        logger.info("Processing password change request for user ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found for password change. User ID: {}", userId);
                    return new UserManagementException("USR_NOT_FOUND", "User not found");
                });
        
        // Verify current password
        if (!passwordService.validatePassword(oldPassword, user.getPasswordHash())) {
            logger.warn("Invalid current password provided for user ID: {}", userId);
            throw new UserManagementException("USR_INVALID_PASSWORD", "Current password is incorrect");
        }
        
        // Validate new password
        if (!passwordService.isPasswordValid(newPassword)) {
            logger.warn("New password fails validation requirements for user ID: {}", userId);
            throw new UserManagementException("USR_WEAK_PASSWORD", "New password does not meet security requirements");
        }
        
        // Update password
        user.setPasswordHash(passwordService.encryptPassword(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        logger.info("Password changed successfully for user ID: {}", userId);
        
        // Send security notification
        try {
            notificationService.sendSecurityAlertNotification(
                    user, "Your account password was changed successfully.");
        } catch (Exception e) {
            // Log but don't fail the password change process
            logger.error("Failed to send password change notification to user: {}", user.getId(), e);
        }
        
        // TODO: Consider invalidating other sessions when password is changed
    }
}
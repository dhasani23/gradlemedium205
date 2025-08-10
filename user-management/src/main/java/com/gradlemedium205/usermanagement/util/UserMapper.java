package com.gradlemedium205.usermanagement.util;

import com.gradlemedium205.usermanagement.dto.UserProfileResponse;
import com.gradlemedium205.usermanagement.dto.UserRegistrationRequest;
import com.gradlemedium205.usermanagement.dto.UserUpdateRequest;
import com.gradlemedium205.usermanagement.model.User;
import com.gradlemedium205.usermanagement.model.UserProfile;

import java.time.LocalDateTime;
import java.util.HashSet;

/**
 * Utility class for mapping between user entities and DTOs.
 * This class handles the conversion between different data representations
 * in the user management module.
 */
public class UserMapper {

    /**
     * Converts User and UserProfile entities to UserProfileResponse DTO.
     * This method combines data from both the User entity and the UserProfile entity
     * to create a comprehensive profile response object.
     *
     * @param user    The User entity containing basic user information
     * @param profile The UserProfile entity containing extended profile information
     * @return A UserProfileResponse containing combined user and profile information
     */
    public static UserProfileResponse toUserProfileResponse(User user, UserProfile profile) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        
        UserProfileResponse response = new UserProfileResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEnabled(user.isEnabled());
        
        // Set roles if available in the future
        response.setRoles(new HashSet<>());
        
        // Set profile information if available
        if (profile != null) {
            response.setPhoneNumber(profile.getPhoneNumber());
            response.setDateOfBirth(profile.getDateOfBirth());
            response.setAddress(profile.getAddress());
            response.setCity(profile.getCity());
            // TODO: Add more profile fields to response as needed
        }
        
        return response;
    }
    
    /**
     * Converts User entity to UserProfileResponse DTO.
     * This method uses the user's profile if available, otherwise creates a response with just user data.
     *
     * @param user The User entity containing user information
     * @return A UserProfileResponse containing user information
     */
    public static UserProfileResponse toUserProfileResponse(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        
        return toUserProfileResponse(user, user.getProfile());
    }

    /**
     * Converts UserRegistrationRequest DTO to User entity.
     * This method transforms the registration request data into a User entity
     * with default values for certain fields.
     *
     * @param request The UserRegistrationRequest containing user registration data
     * @return A User entity with data from the registration request
     */
    public static User toUser(UserRegistrationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Registration request cannot be null");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        // Note: Password should be encrypted before setting
        // FIXME: Password should not be set directly, use PasswordService instead
        user.setPasswordHash(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(true);  // Default to enabled
        user.setEmailVerified(false);  // Default to not verified
        user.setFailedLoginAttempts(0);
        
        // Set creation metadata
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        return user;
    }

    /**
     * Converts UserRegistrationRequest DTO to UserProfile entity.
     * This method creates a UserProfile entity from registration data and
     * associates it with the provided User entity.
     *
     * @param request The UserRegistrationRequest containing profile data
     * @param user    The User entity to associate with the profile
     * @return A UserProfile entity with data from the registration request
     */
    public static UserProfile toUserProfile(UserRegistrationRequest request, User user) {
        if (request == null || user == null) {
            throw new IllegalArgumentException("Registration request and user cannot be null");
        }
        
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setPhoneNumber(request.getPhoneNumber());
        profile.setDateOfBirth(request.getDateOfBirth());
        
        // These fields might not be in the registration request but are in the profile
        // They can be updated later through the update methods
        profile.setAddress(null);
        profile.setCity(null);
        profile.setState(null);
        profile.setZipCode(null);
        profile.setCountry(null);
        profile.setProfilePictureUrl(null);
        profile.setPreferences("{}");  // Default empty preferences JSON
        
        return profile;
    }

    /**
     * Updates User entity fields from UserUpdateRequest DTO.
     * This method applies changes from the update request to an existing User entity.
     *
     * @param user    The User entity to update
     * @param request The UserUpdateRequest containing updated data
     */
    public static void updateUserFromRequest(User user, UserUpdateRequest request) {
        if (user == null || request == null) {
            throw new IllegalArgumentException("User and update request cannot be null");
        }
        
        // Only update fields if they are not null in the request
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        
        // Update metadata
        user.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * Updates UserProfile entity fields from UserUpdateRequest DTO.
     * This method applies changes from the update request to an existing UserProfile entity.
     *
     * @param profile The UserProfile entity to update
     * @param request The UserUpdateRequest containing updated data
     */
    public static void updateProfileFromRequest(UserProfile profile, UserUpdateRequest request) {
        if (profile == null || request == null) {
            throw new IllegalArgumentException("Profile and update request cannot be null");
        }
        
        // Only update fields if they are not null in the request
        if (request.getPhoneNumber() != null) {
            profile.setPhoneNumber(request.getPhoneNumber());
        }
        
        if (request.getDateOfBirth() != null) {
            profile.setDateOfBirth(request.getDateOfBirth());
        }
        
        if (request.getAddress() != null) {
            profile.setAddress(request.getAddress());
        }
        
        if (request.getCity() != null) {
            profile.setCity(request.getCity());
        }
        
        if (request.getState() != null) {
            profile.setState(request.getState());
        }
        
        if (request.getZipCode() != null) {
            profile.setZipCode(request.getZipCode());
        }
        
        if (request.getCountry() != null) {
            profile.setCountry(request.getCountry());
        }
        
        // TODO: Implement preferences update logic when needed
    }
}
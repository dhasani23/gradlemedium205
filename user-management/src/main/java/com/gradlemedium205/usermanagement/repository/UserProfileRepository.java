package com.gradlemedium205.usermanagement.repository;

import com.gradlemedium205.usermanagement.model.User;
import com.gradlemedium205.usermanagement.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserProfile entity providing profile-specific data access methods.
 * This interface extends the JpaRepository to perform CRUD operations on UserProfile entities.
 * It provides methods for querying user profiles based on different criteria such as user ID,
 * user entity, phone number, and city.
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    /**
     * Finds a user profile by user ID.
     * 
     * @param userId The ID of the user to find the profile for
     * @return An Optional containing the user profile if found, or empty if not found
     */
    Optional<UserProfile> findByUserId(Long userId);
    
    /**
     * Finds a user profile by user entity.
     * This method is useful when you already have the User entity and want to retrieve the associated profile.
     * 
     * @param user The User entity to find the profile for
     * @return An Optional containing the user profile if found, or empty if not found
     */
    Optional<UserProfile> findByUser(User user);
    
    /**
     * Finds a user profile by phone number.
     * This can be used for verification or lookup purposes based on phone number.
     * 
     * @param phoneNumber The phone number to search for
     * @return An Optional containing the user profile if found, or empty if not found
     */
    Optional<UserProfile> findByPhoneNumber(String phoneNumber);
    
    /**
     * Finds all user profiles in a specific city.
     * This method can be used for location-based filtering or statistics.
     * 
     * @param city The city name to search for
     * @return A list of user profiles in the specified city
     */
    List<UserProfile> findByCity(String city);
    
    // TODO: Add method to find profiles by date of birth range for birthday notifications
    
    // TODO: Add method to search profiles by address keywords
    
    // FIXME: Consider adding case-insensitive search for city name to improve search results
}
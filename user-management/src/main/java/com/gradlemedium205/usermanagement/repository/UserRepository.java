package com.gradlemedium205.usermanagement.repository;

import com.gradlemedium205.usermanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity providing data access methods.
 * This interface extends JpaRepository to leverage Spring Data JPA functionality
 * for common database operations on the User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by username.
     *
     * @param username the username to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by email address.
     *
     * @param email the email address to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds a user by username or email.
     * This is useful for login functionality where users can identify themselves
     * using either username or email.
     *
     * @param username the username to search for
     * @param email the email to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    @Query("SELECT u FROM User u WHERE u.username = :username OR u.email = :email")
    Optional<User> findByUsernameOrEmail(@Param("username") String username, @Param("email") String email);

    /**
     * Checks if a username already exists in the database.
     *
     * @param username the username to check
     * @return true if the username exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Checks if an email already exists in the database.
     *
     * @param email the email to check
     * @return true if the email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds all enabled users.
     * This method returns only users whose enabled flag is set to true.
     *
     * @return a List of all enabled users
     */
    List<User> findByEnabledTrue();
    
    /**
     * Finds users who have verified their email address.
     * 
     * @return a List of users with verified email addresses
     */
    List<User> findByEmailVerifiedTrue();
    
    /**
     * Finds users with failed login attempts exceeding the specified threshold.
     * This can be used to identify potentially compromised accounts.
     *
     * @param attempts the threshold number of failed attempts
     * @return a List of users with failed login attempts greater than or equal to the threshold
     * 
     * TODO: Consider adding pagination support for large result sets
     */
    @Query("SELECT u FROM User u WHERE u.failedLoginAttempts >= :attempts")
    List<User> findByFailedLoginAttemptsGreaterThanEqual(@Param("attempts") int attempts);
}
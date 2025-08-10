package com.gradlemedium205.usermanagement.repository;

import com.gradlemedium205.usermanagement.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserRole entity managing user-role associations.
 * This interface extends JpaRepository to leverage Spring Data JPA functionality
 * for common database operations on the UserRole entity.
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    /**
     * Finds all role assignments for a specific user.
     *
     * @param userId the ID of the user
     * @return a List of UserRole entities associated with the given user ID
     */
    List<UserRole> findByUserId(Long userId);

    /**
     * Finds all user assignments for a specific role.
     *
     * @param roleId the ID of the role
     * @return a List of UserRole entities associated with the given role ID
     */
    List<UserRole> findByRoleId(Long roleId);

    /**
     * Finds a specific user-role assignment.
     *
     * @param userId the ID of the user
     * @param roleId the ID of the role
     * @return an Optional containing the UserRole if found, or empty if not found
     */
    @Query("SELECT ur FROM UserRole ur WHERE ur.user.id = :userId AND ur.role.id = :roleId")
    Optional<UserRole> findByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * Finds all active role assignments for a user.
     *
     * @param userId the ID of the user
     * @return a List of active UserRole entities for the given user ID
     */
    @Query("SELECT ur FROM UserRole ur WHERE ur.user.id = :userId AND ur.active = true")
    List<UserRole> findByUserIdAndActiveTrue(@Param("userId") Long userId);

    /**
     * Deletes a user-role assignment.
     *
     * @param userId the ID of the user
     * @param roleId the ID of the role
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM UserRole ur WHERE ur.user.id = :userId AND ur.role.id = :roleId")
    void deleteByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);
    
    /**
     * Finds all valid (active and not expired) role assignments for a user.
     * 
     * @param userId the ID of the user
     * @return a List of valid UserRole entities for the given user ID
     * 
     * TODO: Add support for checking expiry date to exclude expired roles
     */
    @Query("SELECT ur FROM UserRole ur WHERE ur.user.id = :userId AND ur.active = true AND (ur.expiryDate IS NULL OR ur.expiryDate > CURRENT_TIMESTAMP)")
    List<UserRole> findValidRolesByUserId(@Param("userId") Long userId);
    
    /**
     * Counts the number of users assigned to a specific role.
     * 
     * @param roleId the ID of the role
     * @return the count of users assigned to the role
     */
    @Query("SELECT COUNT(ur) FROM UserRole ur WHERE ur.role.id = :roleId")
    long countUsersByRoleId(@Param("roleId") Long roleId);
    
    /**
     * Deactivates all role assignments for a user.
     * This can be used when a user is being disabled or deleted.
     * 
     * @param userId the ID of the user
     * @return the number of updated records
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserRole ur SET ur.active = false WHERE ur.user.id = :userId AND ur.active = true")
    int deactivateAllUserRoles(@Param("userId") Long userId);
    
    /**
     * Finds expired role assignments.
     * This can be used by a cleanup job to identify and process expired role assignments.
     * 
     * @return a List of UserRole entities with expiry dates in the past
     * 
     * FIXME: Consider adding pagination support for large result sets
     */
    @Query("SELECT ur FROM UserRole ur WHERE ur.active = true AND ur.expiryDate < CURRENT_TIMESTAMP")
    List<UserRole> findExpiredRoles();
}
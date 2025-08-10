package com.gradlemedium205.usermanagement.repository;

import com.gradlemedium205.usermanagement.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Role entity providing role management data access methods.
 * Extends JpaRepository to leverage Spring Data JPA functionality for Role entities.
 * 
 * This interface enables CRUD operations for Role entities and provides custom finder
 * methods for role-specific queries.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Finds a role by its unique name.
     * 
     * @param name The name of the role to search for
     * @return An Optional containing the found Role or empty if not found
     */
    Optional<Role> findByName(String name);
    
    /**
     * Finds all roles that are currently active.
     * 
     * @return List of active roles
     */
    List<Role> findByActiveTrue();
    
    /**
     * Checks if a role with the given name already exists.
     * Useful for validation during role creation to avoid duplicates.
     * 
     * @param name The name to check for existence
     * @return true if a role with the name exists, false otherwise
     */
    boolean existsByName(String name);
    
    /**
     * Performs a case-insensitive search for roles whose names contain the specified string.
     * This can be used for role search functionality with partial name matching.
     * 
     * @param name The partial name to search for
     * @return List of roles that match the search criteria
     */
    List<Role> findByNameContainingIgnoreCase(String name);
    
    // TODO: Add method to find all roles with a specific permission
    
    // FIXME: Consider adding pagination support for methods returning potentially large result sets
}
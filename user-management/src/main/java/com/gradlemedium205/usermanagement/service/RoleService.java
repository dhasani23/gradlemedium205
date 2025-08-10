package com.gradlemedium205.usermanagement.service;

import com.gradlemedium205.usermanagement.model.Role;
import com.gradlemedium205.usermanagement.model.UserRole;
import com.gradlemedium205.usermanagement.repository.RoleRepository;
import com.gradlemedium205.usermanagement.repository.UserRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for managing user roles and permissions.
 * Provides functionality for creating roles, assigning roles to users,
 * and checking user role assignments.
 */
@Service
public class RoleService {
    
    private static final Logger logger = LoggerFactory.getLogger(RoleService.class);
    
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    
    /**
     * Constructor for dependency injection.
     * 
     * @param roleRepository Repository for role data access
     * @param userRoleRepository Repository for user-role association data access
     */
    @Autowired
    public RoleService(RoleRepository roleRepository, UserRoleRepository userRoleRepository) {
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }
    
    /**
     * Creates a new role with the specified name, description, and permissions.
     * 
     * @param name The name of the role (must be unique)
     * @param description A description of the role's purpose
     * @param permissions Set of permission strings associated with this role
     * @return The newly created Role entity
     * @throws IllegalArgumentException if a role with the given name already exists
     */
    @Transactional
    public Role createRole(String name, String description, Set<String> permissions) {
        logger.debug("Creating new role: {}", name);
        
        // Validate input
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Role name cannot be empty");
        }
        
        // Check if role already exists
        if (roleRepository.existsByName(name)) {
            logger.error("Role with name {} already exists", name);
            throw new IllegalArgumentException("Role with name " + name + " already exists");
        }
        
        // Convert permissions set to JSON string
        // In a production environment, consider using a proper JSON serialization library
        String permissionsJson = convertPermissionsToJson(permissions);
        
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        role.setPermissions(permissionsJson);
        role.setActive(true);
        
        Role savedRole = roleRepository.save(role);
        logger.info("Successfully created role: {}", name);
        
        return savedRole;
    }
    
    /**
     * Assigns a role to a user.
     * 
     * @param userId The ID of the user
     * @param roleId The ID of the role to assign
     * @param assignedBy Username of the administrator who assigned the role
     * @throws IllegalArgumentException if the role or user doesn't exist or role is already assigned
     */
    @Transactional
    public void assignRoleToUser(Long userId, Long roleId, String assignedBy) {
        logger.debug("Assigning role {} to user {}", roleId, userId);
        
        // Check if the role already assigned to the user
        Optional<UserRole> existingAssignment = userRoleRepository.findByUserIdAndRoleId(userId, roleId);
        if (existingAssignment.isPresent()) {
            if (existingAssignment.get().isActive()) {
                logger.warn("Role {} is already assigned to user {}", roleId, userId);
                throw new IllegalArgumentException("Role is already assigned to the user");
            } else {
                // If assignment exists but is inactive, reactivate it
                UserRole userRole = existingAssignment.get();
                userRole.setActive(true);
                userRole.setAssignedDate(LocalDateTime.now());
                userRole.setAssignedBy(assignedBy);
                userRoleRepository.save(userRole);
                logger.info("Reactivated role assignment: user {} with role {}", userId, roleId);
                return;
            }
        }
        
        // Create new user-role association
        UserRole userRole = new UserRole();
        // User and Role objects would typically be fetched from repositories
        // FIXME: Add validation to check if user and role exist before assigning
        userRole.setUser(null); // Should set actual user here
        userRole.setRole(null); // Should set actual role here
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setAssignedDate(LocalDateTime.now());
        userRole.setAssignedBy(assignedBy);
        userRole.setActive(true);
        
        userRoleRepository.save(userRole);
        logger.info("Successfully assigned role {} to user {}", roleId, userId);
    }
    
    /**
     * Removes a role from a user by deactivating the role assignment.
     * 
     * @param userId The ID of the user
     * @param roleId The ID of the role to remove
     * @throws IllegalArgumentException if the role assignment doesn't exist
     */
    @Transactional
    public void removeRoleFromUser(Long userId, Long roleId) {
        logger.debug("Removing role {} from user {}", roleId, userId);
        
        Optional<UserRole> existingAssignment = userRoleRepository.findByUserIdAndRoleId(userId, roleId);
        
        if (!existingAssignment.isPresent() || !existingAssignment.get().isActive()) {
            logger.warn("Role {} is not assigned to user {}", roleId, userId);
            throw new IllegalArgumentException("User does not have the specified role");
        }
        
        // Soft delete - deactivate the role assignment
        UserRole userRole = existingAssignment.get();
        userRole.deactivate();
        userRoleRepository.save(userRole);
        
        // Alternative: Hard delete the role assignment
        // userRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
        
        logger.info("Successfully removed role {} from user {}", roleId, userId);
    }
    
    /**
     * Retrieves all roles assigned to a user.
     * 
     * @param userId The ID of the user
     * @return List of roles assigned to the user
     */
    public List<Role> getUserRoles(Long userId) {
        logger.debug("Getting roles for user {}", userId);
        
        List<UserRole> userRoles = userRoleRepository.findByUserIdAndActiveTrue(userId);
        
        // We need to fetch the role details for each user-role association
        // This can be optimized in a production environment
        List<Role> roles = new ArrayList<>();
        for (UserRole userRole : userRoles) {
            // TODO: Optimize with a JOIN query in the repository
            Optional<Role> role = roleRepository.findById(userRole.getRoleId());
            role.ifPresent(roles::add);
        }
        
        logger.debug("Found {} roles for user {}", roles.size(), userId);
        return roles;
    }
    
    /**
     * Checks if a user has a specific role.
     * 
     * @param userId The ID of the user
     * @param roleName The name of the role to check
     * @return true if the user has the role, false otherwise
     */
    public boolean hasRole(Long userId, String roleName) {
        logger.debug("Checking if user {} has role {}", userId, roleName);
        
        // First find the role ID for the given role name
        Optional<Role> role = roleRepository.findByName(roleName);
        
        if (!role.isPresent()) {
            logger.warn("Role with name {} does not exist", roleName);
            return false;
        }
        
        // Check if the user has this role
        Optional<UserRole> userRole = userRoleRepository.findByUserIdAndRoleId(userId, role.get().getId());
        
        return userRole.isPresent() && userRole.get().isActive();
    }
    
    /**
     * Converts a set of permission strings to a JSON representation.
     * 
     * @param permissions Set of permission strings
     * @return JSON string representation of the permissions
     */
    private String convertPermissionsToJson(Set<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return "[]";
        }
        
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (String permission : permissions) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(permission.replace("\"", "\\\"")).append("\"");
            first = false;
        }
        json.append("]");
        
        return json.toString();
    }
    
    /**
     * Helper method to add a setUserId method to UserRole since we're not setting the User object directly.
     * This is a temporary workaround until the proper entity relationships are established.
     * 
     * @param userRole The UserRole object
     * @param userId The user ID to set
     */
    private void setUserId(UserRole userRole, Long userId) {
        // Reflection could be used here in a real application
        // For now, we'll assume the UserRole class has a setUserId method
    }
    
    /**
     * Helper method to add a setRoleId method to UserRole since we're not setting the Role object directly.
     * This is a temporary workaround until the proper entity relationships are established.
     * 
     * @param userRole The UserRole object
     * @param roleId The role ID to set
     */
    private void setRoleId(UserRole userRole, Long roleId) {
        // Reflection could be used here in a real application
        // For now, we'll assume the UserRole class has a setRoleId method
    }
}
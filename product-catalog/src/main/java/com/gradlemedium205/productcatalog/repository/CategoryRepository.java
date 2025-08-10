package com.gradlemedium205.productcatalog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gradlemedium205.productcatalog.entity.Category;

/**
 * Repository interface for Category entity with methods for hierarchical category operations.
 * Provides CRUD operations and custom query methods for category management and navigation.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Finds a category by its unique category code.
     *
     * @param categoryCode The unique code identifying the category
     * @return An Optional containing the category if found, or empty if not found
     */
    Optional<Category> findByCategoryCode(String categoryCode);
    
    /**
     * Finds all root categories (categories with no parent).
     * These are typically top-level categories displayed in navigation menus.
     *
     * @return List of root categories
     */
    List<Category> findByParentCategoryIsNull();
    
    /**
     * Finds all subcategories of a given parent category.
     *
     * @param parentCategoryId The ID of the parent category
     * @return List of child categories under the specified parent
     */
    List<Category> findByParentCategoryId(Long parentCategoryId);
    
    /**
     * Finds all active categories.
     *
     * @return List of categories marked as active
     */
    List<Category> findByActiveTrue();
    
    /**
     * Finds all active categories and orders them by display order.
     * Useful for presenting categories in a specified order in UI components.
     *
     * @return List of active categories ordered by their display order
     */
    List<Category> findByActiveTrueOrderByDisplayOrder();
    
    /**
     * Searches for categories containing the specified name pattern (case-insensitive).
     *
     * @param name The search term to look for in category names
     * @return List of categories whose names contain the search term
     */
    List<Category> findByNameContainingIgnoreCase(String name);
    
    /**
     * Counts the number of subcategories under a parent category.
     *
     * @param parentCategoryId The ID of the parent category
     * @return The count of direct child categories
     */
    long countByParentCategoryId(Long parentCategoryId);
    
    // TODO: Add method to find categories by multiple parent IDs
    
    // TODO: Consider adding method to find categories with products count
    
    // FIXME: Optimize query performance for deep category hierarchies
}
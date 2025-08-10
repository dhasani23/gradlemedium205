package com.gradlemedium205.productcatalog.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gradlemedium205.productcatalog.dto.CategoryDto;
import com.gradlemedium205.productcatalog.service.CategoryService;

/**
 * REST controller for category management and hierarchical category operations.
 * This controller provides endpoints for managing product categories, including
 * creating, updating, retrieving, and deleting categories as well as working
 * with hierarchical category structures.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Constructor for dependency injection
     * 
     * @param categoryService Service for category management operations
     */
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Creates a new category
     * 
     * @param categoryDto The category data to create
     * @return ResponseEntity containing the created category DTO with status 201 (Created)
     */
    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(@RequestBody CategoryDto categoryDto) {
        try {
            CategoryDto createdCategory = categoryService.createCategory(categoryDto);
            return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
        } catch (Exception e) {
            // TODO: Implement proper exception handling with custom exceptions
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Updates an existing category
     * 
     * @param id The ID of the category to update
     * @param categoryDto The updated category data
     * @return ResponseEntity containing the updated category DTO or appropriate error status
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable Long id, 
                                                    @RequestBody CategoryDto categoryDto) {
        try {
            // Ensure the ID in the path matches the DTO
            if (categoryDto.getId() != null && !categoryDto.getId().equals(id)) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            // Set the ID from the path if not present in the DTO
            if (categoryDto.getId() == null) {
                categoryDto.setId(id);
            }
            
            CategoryDto updatedCategory = categoryService.updateCategory(id, categoryDto);
            return ResponseEntity.ok(updatedCategory);
        } catch (RuntimeException e) {
            // FIXME: Implement proper exception handling with custom exceptions
            if (e.getMessage().contains("not found")) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Gets category by ID
     * 
     * @param id The category ID
     * @return ResponseEntity containing the category DTO or appropriate error status
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategory(@PathVariable Long id) {
        try {
            CategoryDto category = categoryService.getCategoryById(id);
            return ResponseEntity.ok(category);
        } catch (RuntimeException e) {
            // TODO: Replace with custom exception handling
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Gets category by code
     * 
     * @param categoryCode The category code
     * @return ResponseEntity containing the category DTO or appropriate error status
     */
    @GetMapping("/code/{categoryCode}")
    public ResponseEntity<CategoryDto> getCategoryByCode(@PathVariable String categoryCode) {
        try {
            CategoryDto category = categoryService.getCategoryByCode(categoryCode);
            return ResponseEntity.ok(category);
        } catch (RuntimeException e) {
            // TODO: Replace with custom exception handling
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Deletes a category
     * 
     * @param id The ID of the category to delete
     * @return ResponseEntity with appropriate status code
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("has child categories")) {
                // Cannot delete a category with children
                return new ResponseEntity<>(HttpStatus.CONFLICT);
            } else if (e.getMessage().contains("not found")) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Gets all categories
     * 
     * @return ResponseEntity containing a list of all category DTOs
     */
    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        try {
            List<CategoryDto> categories = categoryService.getAllCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            // Log the exception
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Gets root categories (categories with no parent)
     * 
     * @return ResponseEntity containing a list of root category DTOs
     */
    @GetMapping("/roots")
    public ResponseEntity<List<CategoryDto>> getRootCategories() {
        try {
            List<CategoryDto> rootCategories = categoryService.getRootCategories();
            return ResponseEntity.ok(rootCategories);
        } catch (Exception e) {
            // Log the exception
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Gets subcategories by parent category ID
     * 
     * @param parentId The parent category ID
     * @return ResponseEntity containing a list of child category DTOs
     */
    @GetMapping("/subcategories")
    public ResponseEntity<List<CategoryDto>> getSubCategories(@RequestParam Long parentId) {
        try {
            List<CategoryDto> subCategories = categoryService.getSubCategories(parentId);
            return ResponseEntity.ok(subCategories);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Gets the complete category hierarchy as a tree structure
     * 
     * @return ResponseEntity containing a list of root category DTOs with nested children
     */
    @GetMapping("/hierarchy")
    public ResponseEntity<List<CategoryDto>> getCategoryHierarchy() {
        try {
            // This is implemented in the service but we're not using it in the controller yet
            // because CategoryDto needs to be extended to include child categories
            // TODO: Implement hierarchy view once CategoryDto is extended
            
            // For now, just return root categories
            List<CategoryDto> rootCategories = categoryService.getRootCategories();
            return ResponseEntity.ok(rootCategories);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Gets active categories
     * 
     * @return ResponseEntity containing a list of active category DTOs
     */
    @GetMapping("/active")
    public ResponseEntity<List<CategoryDto>> getActiveCategories() {
        try {
            List<CategoryDto> activeCategories = categoryService.getActiveCategories();
            return ResponseEntity.ok(activeCategories);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
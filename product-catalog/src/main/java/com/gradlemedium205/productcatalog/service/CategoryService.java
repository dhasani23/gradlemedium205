package com.gradlemedium205.productcatalog.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gradlemedium205.productcatalog.dto.CategoryDto;
import com.gradlemedium205.productcatalog.entity.Category;
import com.gradlemedium205.productcatalog.mapper.CategoryMapper;
import com.gradlemedium205.productcatalog.repository.CategoryRepository;

/**
 * Category service managing category hierarchy, creation, and category-based operations.
 * This service provides business logic for working with product categories,
 * including hierarchical category structures, CRUD operations, and category filtering.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Constructor for dependency injection
     * 
     * @param categoryRepository Repository for category data access
     * @param categoryMapper Mapper for entity-DTO conversion
     */
    @Autowired
    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    /**
     * Creates a new category
     * 
     * @param categoryDto The category data to create
     * @return The created category DTO with generated ID
     */
    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) {
        Category category = CategoryMapper.toEntity(categoryDto);
        
        // Handle parent category reference if specified
        if (categoryDto.getParentCategoryId() != null) {
            categoryRepository.findById(categoryDto.getParentCategoryId())
                .ifPresent(category::setParentCategory);
        }
        
        Category savedCategory = categoryRepository.save(category);
        return CategoryMapper.toDto(savedCategory);
    }

    /**
     * Updates an existing category
     * 
     * @param id The ID of the category to update
     * @param categoryDto The updated category data
     * @return The updated category DTO
     * @throws RuntimeException if the category does not exist
     */
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {
        Category existingCategory = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with ID: " + id));
        
        // Update the category using the mapper
        CategoryMapper.updateEntity(categoryDto, existingCategory);
        
        // Handle parent category reference separately
        if (categoryDto.getParentCategoryId() != null) {
            // Don't update if parent ID is the same as current
            if (!categoryDto.getParentCategoryId().equals(
                    existingCategory.getParentCategory() != null ? 
                    existingCategory.getParentCategory().getId() : null)) {
                
                Category parentCategory = categoryRepository.findById(categoryDto.getParentCategoryId())
                    .orElseThrow(() -> new RuntimeException("Parent category not found with ID: " 
                            + categoryDto.getParentCategoryId()));
                
                existingCategory.setParentCategory(parentCategory);
            }
        } else {
            // If parent ID is null, remove the parent reference
            existingCategory.setParentCategory(null);
        }
        
        Category savedCategory = categoryRepository.save(existingCategory);
        return CategoryMapper.toDto(savedCategory);
    }

    /**
     * Gets category by ID
     * 
     * @param id The category ID
     * @return The category DTO
     * @throws RuntimeException if the category does not exist
     */
    public CategoryDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with ID: " + id));
        return CategoryMapper.toDto(category);
    }

    /**
     * Gets category by code
     * 
     * @param categoryCode The category code
     * @return The category DTO
     * @throws RuntimeException if the category does not exist
     */
    public CategoryDto getCategoryByCode(String categoryCode) {
        Category category = categoryRepository.findByCategoryCode(categoryCode)
            .orElseThrow(() -> new RuntimeException("Category not found with code: " + categoryCode));
        return CategoryMapper.toDto(category);
    }

    /**
     * Deletes a category
     * 
     * @param id The ID of the category to delete
     * @throws RuntimeException if the category does not exist or has child categories
     */
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found with ID: " + id));
        
        // Check if category has children
        if (categoryRepository.countByParentCategoryId(id) > 0) {
            throw new RuntimeException("Cannot delete category with ID: " + id 
                    + " because it has child categories. Delete children first or reassign them.");
        }
        
        // TODO: Check if category has products and handle accordingly
        
        categoryRepository.delete(category);
    }

    /**
     * Gets all categories
     * 
     * @return List of all category DTOs
     */
    public List<CategoryDto> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return CategoryMapper.toDtoList(categories);
    }

    /**
     * Gets root categories (categories with no parent)
     * 
     * @return List of root category DTOs
     */
    public List<CategoryDto> getRootCategories() {
        List<Category> rootCategories = categoryRepository.findByParentCategoryIsNull();
        return CategoryMapper.toDtoList(rootCategories);
    }

    /**
     * Gets subcategories by parent category ID
     * 
     * @param parentCategoryId The parent category ID
     * @return List of child category DTOs
     */
    public List<CategoryDto> getSubCategories(Long parentCategoryId) {
        // Verify parent exists
        if (!categoryRepository.existsById(parentCategoryId)) {
            throw new RuntimeException("Parent category not found with ID: " + parentCategoryId);
        }
        
        List<Category> subcategories = categoryRepository.findByParentCategoryId(parentCategoryId);
        return CategoryMapper.toDtoList(subcategories);
    }

    /**
     * Gets active categories
     * 
     * @return List of active category DTOs
     */
    public List<CategoryDto> getActiveCategories() {
        List<Category> activeCategories = categoryRepository.findByActiveTrueOrderByDisplayOrder();
        return CategoryMapper.toDtoList(activeCategories);
    }

    /**
     * Gets category hierarchy as a tree structure
     * 
     * @return List of root category DTOs with nested children
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getCategoryHierarchy() {
        // Get all categories in one query for better performance
        List<Category> allCategories = categoryRepository.findAll();
        
        // Create a map for quick lookup
        Map<Long, Category> categoryMap = new HashMap<>();
        for (Category category : allCategories) {
            categoryMap.put(category.getId(), category);
        }
        
        // Find the root nodes
        List<Category> rootCategories = allCategories.stream()
                .filter(c -> c.getParentCategory() == null)
                .collect(Collectors.toList());
        
        // Convert to DTOs with hierarchy
        List<CategoryDto> rootDtos = new ArrayList<>();
        for (Category rootCategory : rootCategories) {
            CategoryDto rootDto = buildCategoryHierarchy(rootCategory, allCategories, categoryMap);
            rootDtos.add(rootDto);
        }
        
        return rootDtos;
    }
    
    /**
     * Recursively builds a category hierarchy DTO structure
     * 
     * @param category The current category node
     * @param allCategories List of all categories
     * @param categoryMap Map for quick category lookup by ID
     * @return CategoryDto with hierarchical structure
     */
    private CategoryDto buildCategoryHierarchy(Category category, List<Category> allCategories, Map<Long, Category> categoryMap) {
        // Convert the current category to DTO
        CategoryDto dto = CategoryMapper.toDto(category);
        
        // Find children
        List<Category> children = allCategories.stream()
                .filter(c -> c.getParentCategory() != null && c.getParentCategory().getId().equals(category.getId()))
                .collect(Collectors.toList());
        
        // Skip processing if no children
        if (children.isEmpty()) {
            return dto;
        }
        
        // FIXME: The current CategoryDto doesn't have a field for child categories
        // This needs to be addressed to properly represent the hierarchy
        
        // TODO: Extend CategoryDto to include a list of child categories
        
        return dto;
    }
    
    /**
     * Helper method to check if a category is a descendant of another category
     * 
     * @param possibleDescendant The category to check
     * @param possibleAncestor The potential ancestor
     * @return true if possibleDescendant is a descendant of possibleAncestor
     */
    private boolean isDescendantOf(Category possibleDescendant, Category possibleAncestor) {
        if (possibleDescendant == null || possibleAncestor == null) {
            return false;
        }
        
        Category parent = possibleDescendant.getParentCategory();
        while (parent != null) {
            if (parent.getId().equals(possibleAncestor.getId())) {
                return true;
            }
            parent = parent.getParentCategory();
        }
        return false;
    }
}
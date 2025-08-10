package com.gradlemedium205.productcatalog.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.gradlemedium205.productcatalog.entity.Category;
import com.gradlemedium205.productcatalog.dto.CategoryDto;

/**
 * Mapper utility for converting between Category entity and CategoryDto.
 * Provides methods for mapping between domain entities and data transfer objects,
 * handling the conversion of entity relationships and collections.
 */
public class CategoryMapper {
    
    /**
     * Converts a Category entity to a CategoryDto
     * 
     * @param category The Category entity to convert
     * @return The corresponding CategoryDto or null if input is null
     */
    public static CategoryDto toDto(Category category) {
        if (category == null) {
            return null;
        }
        
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setCategoryCode(category.getCategoryCode());
        dto.setActive(category.isActive());
        dto.setDisplayOrder(category.getDisplayOrder());
        
        // Handle parent category reference
        if (category.getParentCategory() != null) {
            dto.setParentCategoryId(category.getParentCategory().getId());
            dto.setParentCategoryName(category.getParentCategory().getName());
        }
        
        // Note: productCount is not set here as it's not part of the Category entity
        // This would typically be set by a service layer that has access to product counts
        
        return dto;
    }
    
    /**
     * Converts a CategoryDto to a Category entity
     * 
     * @param categoryDto The CategoryDto to convert
     * @return The corresponding Category entity or null if input is null
     */
    public static Category toEntity(CategoryDto categoryDto) {
        if (categoryDto == null) {
            return null;
        }
        
        Category category = new Category();
        category.setId(categoryDto.getId());
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        category.setCategoryCode(categoryDto.getCategoryCode());
        category.setActive(categoryDto.isActive());
        category.setDisplayOrder(categoryDto.getDisplayOrder());
        
        // Parent category needs to be handled by the service layer
        // as we only have the ID in the DTO, not the full entity
        
        return category;
    }
    
    /**
     * Converts a list of Category entities to a list of CategoryDtos
     * 
     * @param categories The list of Category entities to convert
     * @return A list of corresponding CategoryDtos or empty list if input is null
     */
    public static List<CategoryDto> toDtoList(List<Category> categories) {
        if (categories == null) {
            return new ArrayList<>();
        }
        
        return categories.stream()
                .map(CategoryMapper::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of CategoryDtos to a list of Category entities
     * 
     * @param categoryDtos The list of CategoryDtos to convert
     * @return A list of corresponding Category entities or empty list if input is null
     */
    public static List<Category> toEntityList(List<CategoryDto> categoryDtos) {
        if (categoryDtos == null) {
            return new ArrayList<>();
        }
        
        return categoryDtos.stream()
                .map(CategoryMapper::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing Category entity with data from a CategoryDto
     * 
     * @param categoryDto The CategoryDto containing the updated data
     * @param category The Category entity to update
     */
    public static void updateEntity(CategoryDto categoryDto, Category category) {
        if (categoryDto == null || category == null) {
            return;
        }
        
        // Update basic fields
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        category.setCategoryCode(categoryDto.getCategoryCode());
        category.setActive(categoryDto.isActive());
        category.setDisplayOrder(categoryDto.getDisplayOrder());
        
        // NOTE: We don't update the parent category here as it requires loading the parent entity
        // This should be handled by the service layer
        
        // TODO: Consider implementing validation logic to ensure data integrity
        
        // FIXME: Consider how to handle the case where parentCategoryId is modified
        // to avoid potential circular references
    }
}
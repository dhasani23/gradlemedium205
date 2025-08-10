package com.gradlemedium205.productcatalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import com.gradlemedium205.common.entity.BaseEntity;

/**
 * Category entity representing product categories with hierarchical structure support.
 * Categories can be organized in a tree structure with parent-child relationships.
 * Each category has a unique code, name, description, and display order for presentation.
 */
@Entity
@Table(name = "categories", uniqueConstraints = {
    @UniqueConstraint(columnNames = "category_code", name = "uk_category_code")
})
public class Category extends BaseEntity {
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @Column(name = "category_code", nullable = false, length = 50)
    private String categoryCode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private Category parentCategory;
    
    @Column(name = "active", nullable = false)
    private boolean active;
    
    @Column(name = "display_order")
    private int displayOrder;
    
    /**
     * Default constructor
     */
    public Category() {
        this.active = true;  // New categories are active by default
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param name Category name
     * @param categoryCode Unique category code
     */
    public Category(String name, String categoryCode) {
        this.name = name;
        this.categoryCode = categoryCode;
        this.active = true;
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param name Category name
     * @param description Category description
     * @param categoryCode Unique category code
     * @param parentCategory Parent category reference
     * @param active Whether category is active
     * @param displayOrder Display order for sorting
     */
    public Category(String name, String description, String categoryCode, 
                   Category parentCategory, boolean active, int displayOrder) {
        this.name = name;
        this.description = description;
        this.categoryCode = categoryCode;
        this.parentCategory = parentCategory;
        this.active = active;
        this.displayOrder = displayOrder;
    }
    
    /**
     * Gets category name
     * 
     * @return the category name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets category name
     * 
     * @param name the category name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets category description
     * 
     * @return the category description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets category description
     * 
     * @param description the category description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Gets category code
     * 
     * @return the unique category code
     */
    public String getCategoryCode() {
        return categoryCode;
    }
    
    /**
     * Sets category code
     * 
     * @param categoryCode the unique category code to set
     */
    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }
    
    /**
     * Gets parent category
     * 
     * @return the parent category or null if this is a root category
     */
    public Category getParentCategory() {
        return parentCategory;
    }
    
    /**
     * Sets parent category
     * 
     * @param parentCategory the parent category to set
     */
    public void setParentCategory(Category parentCategory) {
        // Prevent circular references
        if (this.equals(parentCategory)) {
            throw new IllegalArgumentException("A category cannot be its own parent");
        }
        
        // Check for potential circular reference in ancestors
        Category ancestor = parentCategory;
        while (ancestor != null) {
            if (this.equals(ancestor)) {
                throw new IllegalArgumentException("Circular reference detected in category hierarchy");
            }
            ancestor = ancestor.getParentCategory();
        }
        
        this.parentCategory = parentCategory;
    }
    
    /**
     * Checks if category is active
     * 
     * @return true if the category is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }
    
    /**
     * Sets category active status
     * 
     * @param active the active status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }
    
    /**
     * Gets display order for sorting
     * 
     * @return the display order value
     */
    public int getDisplayOrder() {
        return displayOrder;
    }
    
    /**
     * Sets display order for sorting
     * 
     * @param displayOrder the display order to set
     */
    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    /**
     * Checks if category has a parent category
     * 
     * @return true if this category has a parent, false if it's a root category
     */
    public boolean hasParent() {
        return parentCategory != null;
    }
    
    /**
     * Returns the full path of the category in the hierarchy
     * 
     * @return String representation of the category path (e.g. "Root > Electronics > Phones")
     */
    public String getFullPath() {
        if (!hasParent()) {
            return this.name;
        }
        
        StringBuilder path = new StringBuilder();
        Category current = this;
        
        // Build path from current to root
        while (current != null) {
            if (path.length() > 0) {
                path.insert(0, " > ");
            }
            path.insert(0, current.getName());
            current = current.getParentCategory();
        }
        
        return path.toString();
    }
    
    /**
     * Calculates the depth level in the category hierarchy
     * 
     * @return the depth level (0 for root categories, 1 for their children, etc.)
     */
    public int getDepthLevel() {
        int level = 0;
        Category current = this.parentCategory;
        
        while (current != null) {
            level++;
            current = current.getParentCategory();
        }
        
        return level;
    }
    
    @Override
    public String toString() {
        return "Category [id=" + getId() + 
               ", name=" + name + 
               ", categoryCode=" + categoryCode + 
               ", active=" + active + 
               ", parentId=" + (parentCategory != null ? parentCategory.getId() : "null") + "]";
    }
    
    // TODO: Consider adding methods for managing child categories directly
    
    // FIXME: Need to implement cascading active state to child categories when a parent is deactivated
}
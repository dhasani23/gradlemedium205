package com.gradlemedium205.productcatalog.dto;

/**
 * Data Transfer Object for Category entity with hierarchical structure support.
 * This DTO is used to transfer category data between layers without exposing
 * the internal entity implementation details. It supports the representation
 * of hierarchical category structures through parentCategoryId and parentCategoryName.
 */
public class CategoryDto {
    
    private Long id;
    private String name;
    private String description;
    private String categoryCode;
    private Long parentCategoryId;
    private String parentCategoryName;
    private boolean active;
    private int displayOrder;
    private int productCount;
    
    /**
     * Default constructor
     */
    public CategoryDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Constructor with minimal required fields
     * 
     * @param id the category ID
     * @param name the category name
     */
    public CategoryDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param id the category ID
     * @param name the category name
     * @param description the category description
     * @param categoryCode the category code
     * @param parentCategoryId the parent category ID
     * @param parentCategoryName the parent category name
     * @param active whether the category is active
     * @param displayOrder the display order of the category
     * @param productCount the number of products in the category
     */
    public CategoryDto(Long id, String name, String description, String categoryCode,
                       Long parentCategoryId, String parentCategoryName, boolean active,
                       int displayOrder, int productCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.categoryCode = categoryCode;
        this.parentCategoryId = parentCategoryId;
        this.parentCategoryName = parentCategoryName;
        this.active = active;
        this.displayOrder = displayOrder;
        this.productCount = productCount;
    }
    
    /**
     * Gets category ID
     * 
     * @return the category ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets category ID
     * 
     * @param id the category ID to set
     */
    public void setId(Long id) {
        this.id = id;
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
     * @return the category code
     */
    public String getCategoryCode() {
        return categoryCode;
    }
    
    /**
     * Sets category code
     * 
     * @param categoryCode the category code to set
     */
    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }
    
    /**
     * Gets parent category ID
     * 
     * @return the parent category ID
     */
    public Long getParentCategoryId() {
        return parentCategoryId;
    }
    
    /**
     * Sets parent category ID
     * 
     * @param parentCategoryId the parent category ID to set
     */
    public void setParentCategoryId(Long parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }
    
    /**
     * Gets parent category name
     * 
     * @return the parent category name
     */
    public String getParentCategoryName() {
        return parentCategoryName;
    }
    
    /**
     * Sets parent category name
     * 
     * @param parentCategoryName the parent category name to set
     */
    public void setParentCategoryName(String parentCategoryName) {
        this.parentCategoryName = parentCategoryName;
    }
    
    /**
     * Checks if the category is active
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
     * Gets display order
     * 
     * @return the display order
     */
    public int getDisplayOrder() {
        return displayOrder;
    }
    
    /**
     * Sets display order
     * 
     * @param displayOrder the display order to set
     */
    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    /**
     * Gets product count
     * 
     * @return the product count
     */
    public int getProductCount() {
        return productCount;
    }
    
    /**
     * Sets product count
     * 
     * @param productCount the product count to set
     */
    public void setProductCount(int productCount) {
        this.productCount = productCount;
    }
    
    /**
     * Determines if this category is a root category (has no parent)
     * 
     * @return true if this is a root category, false otherwise
     */
    public boolean isRootCategory() {
        return parentCategoryId == null;
    }
    
    /**
     * Creates a string representation of the CategoryDto
     * 
     * @return a string representation of this category
     */
    @Override
    public String toString() {
        return "CategoryDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", categoryCode='" + categoryCode + '\'' +
                ", parentCategoryId=" + parentCategoryId +
                ", parentCategoryName='" + parentCategoryName + '\'' +
                ", active=" + active +
                ", displayOrder=" + displayOrder +
                ", productCount=" + productCount +
                '}';
    }
    
    /**
     * Checks equality based on the ID
     * 
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        CategoryDto that = (CategoryDto) o;
        
        return id != null ? id.equals(that.id) : that.id == null;
    }
    
    /**
     * Generates hash code based on the ID
     * 
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
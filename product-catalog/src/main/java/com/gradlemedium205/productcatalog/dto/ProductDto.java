package com.gradlemedium205.productcatalog.dto;

import java.math.BigDecimal;
import com.gradlemedium205.productcatalog.entity.Product;
import com.gradlemedium205.productcatalog.mapper.ProductMapper;

/**
 * Data Transfer Object for Product entity used in API requests and responses.
 * Contains essential product information and is used to transfer data between the 
 * client and server without exposing the internal entity structure.
 */
public class ProductDto {
    
    /**
     * Unique identifier for the product
     */
    private Long id;
    
    /**
     * Name of the product
     */
    private String name;
    
    /**
     * Detailed description of the product
     */
    private String description;
    
    /**
     * Unique code for identifying the product in the system
     */
    private String productCode;
    
    /**
     * Brand or manufacturer of the product
     */
    private String brand;
    
    /**
     * Weight of the product in appropriate units
     */
    private Double weight;
    
    /**
     * Physical dimensions of the product in the format L x W x H
     */
    private String dimensions;
    
    /**
     * Current status of the product (e.g., ACTIVE, DISCONTINUED)
     */
    private String status;
    
    /**
     * Identifier of the category this product belongs to
     */
    private Long categoryId;
    
    /**
     * Name of the category this product belongs to
     */
    private String categoryName;
    
    /**
     * Current price of the product
     */
    private BigDecimal currentPrice;
    
    /**
     * URL to the primary product image
     */
    private String imageUrl;
    
    /**
     * Default constructor
     */
    public ProductDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Gets product ID
     * 
     * @return the product ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets product ID
     * 
     * @param id the product ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets product name
     * 
     * @return the product name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets product name
     * 
     * @param name the product name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets product description
     * 
     * @return the product description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets product description
     * 
     * @param description the product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Gets product code
     * 
     * @return the product code
     */
    public String getProductCode() {
        return productCode;
    }
    
    /**
     * Sets product code
     * 
     * @param productCode the product code to set
     */
    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }
    
    /**
     * Gets product brand
     * 
     * @return the product brand
     */
    public String getBrand() {
        return brand;
    }
    
    /**
     * Sets product brand
     * 
     * @param brand the product brand to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    /**
     * Gets product weight
     * 
     * @return the product weight
     */
    public Double getWeight() {
        return weight;
    }
    
    /**
     * Sets product weight
     * 
     * @param weight the product weight to set
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }
    
    /**
     * Gets product dimensions
     * 
     * @return the product dimensions
     */
    public String getDimensions() {
        return dimensions;
    }
    
    /**
     * Sets product dimensions
     * 
     * @param dimensions the product dimensions to set
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }
    
    /**
     * Gets product status
     * 
     * @return the product status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Sets product status
     * 
     * @param status the product status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Gets category ID
     * 
     * @return the category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }
    
    /**
     * Sets category ID
     * 
     * @param categoryId the category ID to set
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
    
    /**
     * Gets category name
     * 
     * @return the category name
     */
    public String getCategoryName() {
        return categoryName;
    }
    
    /**
     * Sets category name
     * 
     * @param categoryName the category name to set
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    /**
     * Gets current price
     * 
     * @return the current price
     */
    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }
    
    /**
     * Sets current price
     * 
     * @param currentPrice the current price to set
     */
    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }
    
    /**
     * Gets primary image URL
     * 
     * @return the image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }
    
    /**
     * Sets primary image URL
     * 
     * @param imageUrl the image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    @Override
    public String toString() {
        return "ProductDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", productCode='" + productCode + '\'' +
                ", brand='" + brand + '\'' +
                ", status='" + status + '\'' +
                ", categoryName='" + categoryName + '\'' +
                ", currentPrice=" + currentPrice +
                '}';
    }
    
    // TODO: Add builder pattern for easier object creation
    
    // TODO: Consider adding validation annotations for API request validation
    
    /**
     * Converts this ProductDto to a Product entity.
     * 
     * @return A Product entity with data from this DTO
     */
    public Product toEntity() {
        return ProductMapper.toEntity(this);
    }
    // TODO: Consider implementing equals() and hashCode() methods
}
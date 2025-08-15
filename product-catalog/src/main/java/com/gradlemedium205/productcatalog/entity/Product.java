package com.gradlemedium205.productcatalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;

import com.gradlemedium205.common.entity.BaseEntity;

/**
 * Product entity representing a product in the catalog with basic information
 * like name, description, price, and category.
 * <p>
 * This entity extends the BaseEntity which provides common fields like id, createdAt, updatedAt, and version.
 */
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Column(nullable = false)
    private String name;
    
    @Column(length = 2000)
    private String description;
    
    @Column(name = "product_code", nullable = false, unique = true)
    private String productCode;
    
    @Column
    private String brand;
    
    @Column
    private Double weight;
    
    @Column
    private String dimensions;
    
    @Column(nullable = false)
    private String status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    
    /**
     * Default constructor required by JPA
     */
    public Product() {
        // Required by JPA
    }
    
    /**
     * Constructor with essential product information
     *
     * @param name        product name
     * @param productCode unique product code
     * @param status      product status (ACTIVE, INACTIVE, DISCONTINUED)
     */
    public Product(String name, String productCode, String status) {
        this.name = name;
        this.productCode = productCode;
        this.status = status;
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
     * Gets product weight in grams
     *
     * @return the product weight
     */
    public Double getWeight() {
        return weight;
    }

    /**
     * Sets product weight in grams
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
     * @return the product status (ACTIVE, INACTIVE, DISCONTINUED)
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets product status
     *
     * @param status the product status to set (ACTIVE, INACTIVE, DISCONTINUED)
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets product category
     *
     * @return the product category
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Sets product category
     *
     * @param category the product category to set
     */
    public void setCategory(Category category) {
        this.category = category;
    }
    
    /**
     * Checks if product is active
     *
     * @return true if product status is "ACTIVE", false otherwise
     */
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(this.status);
    }
    
    // TODO: Add validation methods for product fields
    
    // FIXME: Consider using enum for product status instead of String for type safety
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", productCode='" + productCode + '\'' +
                ", brand='" + brand + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
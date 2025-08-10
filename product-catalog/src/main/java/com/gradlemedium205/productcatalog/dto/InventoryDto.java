package com.gradlemedium205.productcatalog.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Inventory entity containing stock information.
 * This class represents inventory data that can be transferred between different layers
 * of the application, and is used for API responses and requests.
 */
public class InventoryDto {

    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private int reservedQuantity;
    private int availableQuantity;
    private int reorderLevel;
    private String location;
    private LocalDateTime lastUpdated;

    /**
     * Default constructor for InventoryDto
     */
    public InventoryDto() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Parameterized constructor for creating a new inventory data transfer object
     * 
     * @param id The inventory identifier
     * @param productId The associated product's identifier
     * @param productName The name of the product
     * @param quantity Current stock quantity
     * @param reservedQuantity Reserved stock quantity
     * @param availableQuantity Available stock quantity
     * @param reorderLevel Quantity level at which reordering should occur
     * @param location Storage location
     * @param lastUpdated Last update timestamp
     */
    public InventoryDto(Long id, Long productId, String productName, int quantity, int reservedQuantity, 
                        int availableQuantity, int reorderLevel, String location, LocalDateTime lastUpdated) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.reservedQuantity = reservedQuantity;
        this.availableQuantity = availableQuantity;
        this.reorderLevel = reorderLevel;
        this.location = location;
        this.lastUpdated = lastUpdated;
    }

    /**
     * Gets inventory ID
     * 
     * @return The inventory identifier
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets inventory ID
     * 
     * @param id The inventory identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets product ID
     * 
     * @return The product identifier
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Sets product ID
     * 
     * @param productId The product identifier to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Gets product name
     * 
     * @return The name of the product
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Sets product name
     * 
     * @param productName The name of the product to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    /**
     * Gets current quantity
     * 
     * @return Current stock quantity
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Sets current quantity
     * 
     * @param quantity Current stock quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        // TODO: Consider adding validation for negative quantity values
        updateAvailableQuantity();
    }
    
    /**
     * Gets reserved quantity
     * 
     * @return Reserved stock quantity
     */
    public int getReservedQuantity() {
        return reservedQuantity;
    }
    
    /**
     * Sets reserved quantity
     * 
     * @param reservedQuantity Reserved stock quantity to set
     */
    public void setReservedQuantity(int reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
        // TODO: Consider adding validation for negative reservedQuantity values
        // FIXME: This should validate that reservedQuantity doesn't exceed total quantity
        updateAvailableQuantity();
    }
    
    /**
     * Gets available quantity
     * 
     * @return Available stock quantity
     */
    public int getAvailableQuantity() {
        return availableQuantity;
    }
    
    /**
     * Sets available quantity
     * 
     * @param availableQuantity Available stock quantity to set
     */
    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }
    
    /**
     * Gets reorder level
     * 
     * @return Reorder level threshold
     */
    public int getReorderLevel() {
        return reorderLevel;
    }
    
    /**
     * Sets reorder level
     * 
     * @param reorderLevel Reorder level threshold to set
     */
    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
    
    /**
     * Gets storage location
     * 
     * @return Storage location
     */
    public String getLocation() {
        return location;
    }
    
    /**
     * Sets storage location
     * 
     * @param location Storage location to set
     */
    public void setLocation(String location) {
        this.location = location;
    }
    
    /**
     * Gets last update timestamp
     * 
     * @return Last update timestamp
     */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    /**
     * Sets last update timestamp
     * 
     * @param lastUpdated Last update timestamp to set
     */
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * Updates the available quantity based on total quantity minus reserved quantity
     */
    private void updateAvailableQuantity() {
        this.availableQuantity = Math.max(0, this.quantity - this.reservedQuantity);
    }
    
    /**
     * Checks if inventory needs to be reordered based on available quantity and reorder level
     * 
     * @return True if inventory level is at or below reorder level
     */
    public boolean needsReordering() {
        return this.availableQuantity <= this.reorderLevel;
    }
    
    /**
     * Creates a string representation of InventoryDto
     * 
     * @return String representation of this DTO
     */
    @Override
    public String toString() {
        return "InventoryDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", reservedQuantity=" + reservedQuantity +
                ", availableQuantity=" + availableQuantity +
                ", reorderLevel=" + reorderLevel +
                ", location='" + location + '\'' +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}
package com.gradlemedium205.productcatalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;

import com.gradlemedium205.common.entity.BaseEntity;
import com.gradlemedium205.productcatalog.exception.InsufficientStockException;

/**
 * Inventory entity tracking stock levels, availability, and inventory management for products.
 * <p>
 * This entity manages product stock levels, reservations, and provides methods for stock operations
 * such as reserving stock, releasing reservations, and checking stock availability.
 * <p>
 * The entity extends BaseEntity which provides common fields like id, createdAt, updatedAt, and version.
 */
@Entity
@Table(name = "inventory")
public class Inventory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(nullable = false)
    private int quantity;
    
    @Column(name = "reserved_quantity")
    private int reservedQuantity;
    
    @Column(name = "reorder_level")
    private int reorderLevel;
    
    @Column(name = "max_stock_level")
    private int maxStockLevel;
    
    @Column
    private String location;
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    /**
     * Default constructor required by JPA
     */
    public Inventory() {
        // Required by JPA
    }

    /**
     * Creates a new inventory record with essential information
     *
     * @param product The product this inventory tracks
     * @param quantity Initial stock quantity
     * @param reorderLevel Level at which reorder should be triggered
     */
    public Inventory(Product product, int quantity, int reorderLevel) {
        this.product = product;
        this.quantity = quantity;
        this.reservedQuantity = 0;
        this.reorderLevel = reorderLevel;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Gets product reference
     *
     * @return the product this inventory tracks
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets product reference
     *
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Gets current stock quantity
     *
     * @return the total quantity in stock
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets current stock quantity
     *
     * @param quantity the quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Gets reserved stock quantity
     *
     * @return the quantity reserved for orders
     */
    public int getReservedQuantity() {
        return reservedQuantity;
    }

    /**
     * Sets reserved stock quantity
     *
     * @param reservedQuantity the reserved quantity to set
     */
    public void setReservedQuantity(int reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    /**
     * Gets reorder level
     *
     * @return the minimum stock level before reorder
     */
    public int getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Sets reorder level
     *
     * @param reorderLevel the reorder level to set
     */
    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Gets maximum stock level
     *
     * @return the maximum stock level
     */
    public int getMaxStockLevel() {
        return maxStockLevel;
    }

    /**
     * Sets maximum stock level
     *
     * @param maxStockLevel the maximum stock level to set
     */
    public void setMaxStockLevel(int maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }

    /**
     * Gets storage location
     *
     * @return the storage location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Sets storage location
     *
     * @param location the storage location to set
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Gets last update timestamp
     *
     * @return the timestamp of last update
     */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    /**
     * Sets last update timestamp
     *
     * @param lastUpdated the last updated timestamp to set
     */
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * Gets available quantity (total quantity minus reserved quantity)
     *
     * @return the available quantity that can be ordered
     */
    public int getAvailableQuantity() {
        return quantity - reservedQuantity;
    }

    /**
     * Reserves stock for an order. The reserved quantity is subtracted from the available quantity.
     * If the requested quantity exceeds available stock, reservation fails.
     *
     * @param quantity the quantity to reserve
     * @return true if reservation was successful, false otherwise
     * @throws InsufficientStockException if there is not enough available stock
     */
    public boolean reserveStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be positive");
        }
        
        if (getAvailableQuantity() < quantity) {
            throw new InsufficientStockException(
                String.valueOf(product.getId()), 
                quantity, 
                getAvailableQuantity()
            );
        }
        
        reservedQuantity += quantity;
        lastUpdated = LocalDateTime.now();
        return true;
    }

    /**
     * Releases previously reserved stock. This operation increases available quantity
     * by reducing the reserved quantity.
     *
     * @param quantity the quantity to release from reservation
     */
    public void releaseReservedStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to release must be positive");
        }
        
        if (quantity > reservedQuantity) {
            throw new IllegalArgumentException("Cannot release more than the reserved quantity");
        }
        
        reservedQuantity -= quantity;
        lastUpdated = LocalDateTime.now();
    }

    /**
     * Updates the total stock quantity. This can be used for receiving new stock
     * or adjusting inventory after physical counts.
     * Positive values add to inventory, negative values reduce inventory.
     *
     * @param quantityChange the change in quantity (positive for increase, negative for decrease)
     * @throws IllegalArgumentException if resulting quantity would be negative
     */
    public void updateStock(int quantityChange) {
        if (quantity + quantityChange < 0) {
            throw new IllegalArgumentException("Stock update would result in negative quantity");
        }
        
        if (quantity + quantityChange < reservedQuantity) {
            throw new IllegalArgumentException("Stock update would result in reserved quantity exceeding total quantity");
        }
        
        quantity += quantityChange;
        lastUpdated = LocalDateTime.now();
    }

    /**
     * Checks if stock is below reorder level
     *
     * @return true if current quantity is below reorder level
     */
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }
    
    /**
     * Automatically updates the lastUpdated timestamp before persist
     */
    @PrePersist
    @PreUpdate
    protected void updateTimestamp() {
        lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Calculates the percentage of stock remaining compared to max stock level
     * 
     * @return percentage of stock remaining, or 100 if maxStockLevel is not set
     */
    public int getStockPercentage() {
        if (maxStockLevel <= 0) {
            return 100; // Default if max level not set
        }
        return (quantity * 100) / maxStockLevel;
    }
    
    /**
     * Determines if current stock is above maximum level
     * 
     * @return true if current quantity exceeds maximum stock level
     */
    public boolean isOverStocked() {
        return maxStockLevel > 0 && quantity > maxStockLevel;
    }
    
    // TODO: Add methods for batch operations on inventory
    
    // FIXME: Consider adding inventory history tracking for audit purposes
    
    @Override
    public String toString() {
        return "Inventory{" +
                "productId=" + (product != null ? product.getId() : "null") +
                ", quantity=" + quantity +
                ", reservedQuantity=" + reservedQuantity +
                ", availableQuantity=" + getAvailableQuantity() +
                ", location='" + location + '\'' +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}
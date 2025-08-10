package com.gradlemedium205.orderprocessing.model;

import com.gradlemedium205.common.entity.BaseEntity;

import java.math.BigDecimal;

/**
 * Entity representing available shipping methods with cost calculation rules and delivery timeframes.
 */
public class ShippingMethod extends BaseEntity {
    
    private String name;
    private String description;
    private BigDecimal baseRate;
    private BigDecimal weightFactor;
    private BigDecimal distanceFactor;
    private Integer estimatedDeliveryDays;
    private Boolean active;
    
    public ShippingMethod() {
        // Default constructor
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getBaseRate() {
        return baseRate;
    }
    
    public void setBaseRate(BigDecimal baseRate) {
        this.baseRate = baseRate;
    }
    
    public BigDecimal getWeightFactor() {
        return weightFactor;
    }
    
    public void setWeightFactor(BigDecimal weightFactor) {
        this.weightFactor = weightFactor;
    }
    
    public BigDecimal getDistanceFactor() {
        return distanceFactor;
    }
    
    public void setDistanceFactor(BigDecimal distanceFactor) {
        this.distanceFactor = distanceFactor;
    }
    
    public Integer getEstimatedDeliveryDays() {
        return estimatedDeliveryDays;
    }
    
    public void setEstimatedDeliveryDays(Integer estimatedDeliveryDays) {
        this.estimatedDeliveryDays = estimatedDeliveryDays;
    }
    
    public Boolean isActive() {
        return active;
    }
    
    public void setActive(Boolean active) {
        this.active = active;
    }
    
    @Override
    public String toString() {
        return "ShippingMethod{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", baseRate=" + baseRate +
                ", weightFactor=" + weightFactor +
                ", distanceFactor=" + distanceFactor +
                ", estimatedDeliveryDays=" + estimatedDeliveryDays +
                ", active=" + active +
                '}';
    }
}
package com.gradlemedium205.productcatalog.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object for Price entity containing pricing information.
 * This DTO is used to transfer price information between different layers
 * of the application and in API responses.
 * 
 * @author gradlemedium205
 * @version 1.0
 */
public class PriceDto {
    
    /**
     * Price ID
     */
    private Long id;
    
    /**
     * Product ID
     */
    private Long productId;
    
    /**
     * Regular price
     */
    private BigDecimal regularPrice;
    
    /**
     * Sale price
     */
    private BigDecimal salePrice;
    
    /**
     * Current applicable price
     */
    private BigDecimal currentPrice;
    
    /**
     * Currency code
     */
    private String currency;
    
    /**
     * Price effective date
     */
    private LocalDate effectiveDate;
    
    /**
     * Price expiry date
     */
    private LocalDate expiryDate;
    
    /**
     * Tax rate
     */
    private BigDecimal taxRate;
    
    /**
     * Default constructor
     */
    public PriceDto() {
        // Default constructor
    }
    
    /**
     * Parameterized constructor with essential fields
     * 
     * @param id Price ID
     * @param productId Product ID
     * @param regularPrice Regular price
     * @param currentPrice Current applicable price
     * @param currency Currency code
     */
    public PriceDto(Long id, Long productId, BigDecimal regularPrice, 
                  BigDecimal currentPrice, String currency) {
        this.id = id;
        this.productId = productId;
        this.regularPrice = regularPrice;
        this.currentPrice = currentPrice;
        this.currency = currency;
    }
    
    /**
     * Gets price ID
     * 
     * @return Price ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets price ID
     * 
     * @param id Price ID
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets current applicable price
     * 
     * @return Current applicable price
     */
    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }
    
    /**
     * Sets current applicable price
     * 
     * @param currentPrice Current applicable price
     */
    public void setCurrentPrice(BigDecimal currentPrice) {
        // Validate that the price is not negative
        if (currentPrice != null && currentPrice.compareTo(BigDecimal.ZERO) < 0) {
            // TODO: Consider using a custom exception or validation framework
            throw new IllegalArgumentException("Current price cannot be negative");
        }
        this.currentPrice = currentPrice;
    }
    
    /**
     * Gets product ID
     * 
     * @return Product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Sets product ID
     * 
     * @param productId Product ID
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Gets regular price
     * 
     * @return Regular price
     */
    public BigDecimal getRegularPrice() {
        return regularPrice;
    }
    
    /**
     * Sets regular price
     * 
     * @param regularPrice Regular price
     */
    public void setRegularPrice(BigDecimal regularPrice) {
        this.regularPrice = regularPrice;
    }
    
    /**
     * Gets sale price
     * 
     * @return Sale price
     */
    public BigDecimal getSalePrice() {
        return salePrice;
    }
    
    /**
     * Sets sale price
     * 
     * @param salePrice Sale price
     */
    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }
    
    /**
     * Gets currency code
     * 
     * @return Currency code
     */
    public String getCurrency() {
        return currency;
    }
    
    /**
     * Sets currency code
     * 
     * @param currency Currency code
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    /**
     * Gets price effective date
     * 
     * @return Price effective date
     */
    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }
    
    /**
     * Sets price effective date
     * 
     * @param effectiveDate Price effective date
     */
    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }
    
    /**
     * Gets price expiry date
     * 
     * @return Price expiry date
     */
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    /**
     * Sets price expiry date
     * 
     * @param expiryDate Price expiry date
     */
    public void setExpiryDate(LocalDate expiryDate) {
        // FIXME: Add validation to ensure expiryDate is after effectiveDate
        this.expiryDate = expiryDate;
    }
    
    /**
     * Gets tax rate
     * 
     * @return Tax rate
     */
    public BigDecimal getTaxRate() {
        return taxRate;
    }
    
    /**
     * Sets tax rate
     * 
     * @param taxRate Tax rate
     */
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    
    /**
     * Calculates the total price including tax
     * 
     * @return Total price with tax
     */
    public BigDecimal calculatePriceWithTax() {
        // If tax rate or current price is null, return current price
        if (taxRate == null || currentPrice == null) {
            return currentPrice;
        }
        
        // Calculate price with tax
        BigDecimal taxAmount = currentPrice.multiply(taxRate.divide(new BigDecimal("100")));
        return currentPrice.add(taxAmount);
    }
    
    /**
     * Determines if this price is currently on sale
     * 
     * @return true if the product is on sale, false otherwise
     */
    public boolean isOnSale() {
        return salePrice != null && 
               currentPrice != null && 
               salePrice.compareTo(currentPrice) == 0 &&
               salePrice.compareTo(regularPrice) < 0;
    }
    
    /**
     * Calculates the discount percentage if the item is on sale
     * 
     * @return Discount percentage or null if not on sale
     */
    public BigDecimal getDiscountPercentage() {
        if (!isOnSale() || regularPrice == null || regularPrice.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        
        BigDecimal discount = regularPrice.subtract(salePrice);
        return discount.multiply(new BigDecimal("100")).divide(regularPrice, 2, BigDecimal.ROUND_HALF_UP);
    }
    
    @Override
    public String toString() {
        return "PriceDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", regularPrice=" + regularPrice +
                ", salePrice=" + salePrice +
                ", currentPrice=" + currentPrice +
                ", currency='" + currency + '\'' +
                ", effectiveDate=" + effectiveDate +
                ", expiryDate=" + expiryDate +
                ", taxRate=" + taxRate +
                '}';
    }
}
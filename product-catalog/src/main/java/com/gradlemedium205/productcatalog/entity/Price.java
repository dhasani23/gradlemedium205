package com.gradlemedium205.productcatalog.entity;

import com.gradlemedium205.common.entity.BaseEntity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Price entity managing product pricing information including regular price, 
 * sale price, and pricing rules.
 * <p>
 * This entity extends the BaseEntity which provides common fields like id, createdAt, 
 * updatedAt, and version.
 */
@Entity
@Table(name = "prices")
public class Price extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "regular_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal regularPrice;

    @Column(name = "sale_price", precision = 19, scale = 4)
    private BigDecimal salePrice;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "tax_rate", precision = 6, scale = 4)
    private BigDecimal taxRate;

    /**
     * Default constructor required by JPA
     */
    public Price() {
        // Required by JPA
    }

    /**
     * Constructor with essential pricing information
     *
     * @param product      the product reference
     * @param regularPrice the regular product price
     * @param currency     the currency code (e.g., USD, EUR)
     */
    public Price(Product product, BigDecimal regularPrice, String currency) {
        this.product = product;
        this.regularPrice = regularPrice;
        this.currency = currency;
        this.effectiveDate = LocalDate.now();
    }

    /**
     * Gets current applicable price (sale price if available, otherwise regular price)
     *
     * @return the current applicable price
     */
    public BigDecimal getCurrentPrice() {
        if (isOnSale()) {
            return salePrice;
        }
        return regularPrice;
    }

    /**
     * Gets regular price
     *
     * @return the regular price
     */
    public BigDecimal getRegularPrice() {
        return regularPrice;
    }

    /**
     * Sets regular price
     *
     * @param regularPrice the regular price to set
     */
    public void setRegularPrice(BigDecimal regularPrice) {
        this.regularPrice = regularPrice;
    }

    /**
     * Gets sale price
     *
     * @return the sale price
     */
    public BigDecimal getSalePrice() {
        return salePrice;
    }

    /**
     * Sets sale price
     *
     * @param salePrice the sale price to set
     */
    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    /**
     * Checks if product is on sale
     *
     * @return true if product has a valid sale price and is within the sale period, false otherwise
     */
    public boolean isOnSale() {
        if (salePrice == null || salePrice.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        LocalDate today = LocalDate.now();
        
        // Check if today is within the sale period
        boolean withinEffectivePeriod = effectiveDate == null || !today.isBefore(effectiveDate);
        boolean withinExpiryPeriod = expiryDate == null || !today.isAfter(expiryDate);
        
        return withinEffectivePeriod && withinExpiryPeriod;
    }

    /**
     * Checks if price is currently valid based on effective and expiry dates
     *
     * @return true if the price is currently valid, false otherwise
     */
    public boolean isPriceValid() {
        LocalDate today = LocalDate.now();
        
        boolean afterEffectiveDate = effectiveDate == null || !today.isBefore(effectiveDate);
        boolean beforeExpiryDate = expiryDate == null || !today.isAfter(expiryDate);
        
        return afterEffectiveDate && beforeExpiryDate;
    }

    /**
     * Calculates tax amount based on current price and tax rate
     *
     * @return the calculated tax amount
     */
    public BigDecimal calculateTaxAmount() {
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal currentPrice = getCurrentPrice();
        return currentPrice.multiply(taxRate.divide(new BigDecimal("100"), 4, BigDecimal.ROUND_HALF_UP));
    }

    /**
     * Gets the product reference
     *
     * @return the product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets the product reference
     *
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Gets the currency code
     *
     * @return the currency code
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Sets the currency code
     *
     * @param currency the currency code to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * Gets the price effective date
     *
     * @return the effective date
     */
    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    /**
     * Sets the price effective date
     *
     * @param effectiveDate the effective date to set
     */
    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    /**
     * Gets the price expiry date
     *
     * @return the expiry date
     */
    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the price expiry date
     *
     * @param expiryDate the expiry date to set
     */
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Gets the tax rate percentage
     *
     * @return the tax rate
     */
    public BigDecimal getTaxRate() {
        return taxRate;
    }

    /**
     * Sets the tax rate percentage
     *
     * @param taxRate the tax rate to set
     */
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    
    /**
     * Calculates total price including tax
     *
     * @return the total price with tax included
     */
    public BigDecimal getPriceWithTax() {
        return getCurrentPrice().add(calculateTaxAmount());
    }
    
    // TODO: Add validation for currency code format (should be ISO 4217 compliant)
    // TODO: Add validation for negative prices
    
    // FIXME: Consider handling currency conversion for multi-currency support
    // FIXME: Implement proper tax calculation based on regional tax rules
    
    @Override
    public String toString() {
        return "Price{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getId() : null) +
                ", regularPrice=" + regularPrice +
                ", salePrice=" + salePrice +
                ", currency='" + currency + '\'' +
                ", effectiveDate=" + effectiveDate +
                ", expiryDate=" + expiryDate +
                '}';
    }
}
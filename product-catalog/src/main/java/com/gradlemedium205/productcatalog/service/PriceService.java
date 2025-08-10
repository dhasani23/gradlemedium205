package com.gradlemedium205.productcatalog.service;

import com.gradlemedium205.productcatalog.dto.PriceDto;
import com.gradlemedium205.productcatalog.entity.Price;
import com.gradlemedium205.productcatalog.entity.Product;
import com.gradlemedium205.productcatalog.exception.ProductNotFoundException;
import com.gradlemedium205.productcatalog.mapper.PriceMapper;
import com.gradlemedium205.productcatalog.repository.PriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Price service managing product pricing, price calculations, and pricing rules.
 * This service provides functionality for creating, updating, and retrieving price information,
 * as well as specialized pricing operations like setting sale prices and calculating discounts.
 * 
 * @author gradlemedium205
 * @version 1.0
 */
@Service
public class PriceService {

    private final PriceRepository priceRepository;
    private final ProductService productService;
    private final PriceMapper priceMapper;

    /**
     * Constructor for dependency injection
     * 
     * @param priceRepository Price repository for data access
     * @param productService Product service for product data access
     * @param priceMapper Price mapper for entity/DTO conversions
     */
    @Autowired
    public PriceService(PriceRepository priceRepository, ProductService productService, PriceMapper priceMapper) {
        this.priceRepository = priceRepository;
        this.productService = productService;
        this.priceMapper = priceMapper;
    }

    /**
     * Creates a new price record for a product
     * 
     * @param priceDto Price data transfer object with new price information
     * @return The created price as a DTO
     * @throws ProductNotFoundException if the product does not exist
     */
    @Transactional
    public PriceDto createPrice(PriceDto priceDto) {
        if (priceDto == null) {
            throw new IllegalArgumentException("Price data cannot be null");
        }
        
        if (priceDto.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        
        // Verify that the product exists
        Product product = productService.getProductEntityById(priceDto.getProductId());
        
        // Check if a price already exists for this product
        Optional<Price> existingPrice = priceRepository.findByProduct(product);
        if (existingPrice.isPresent()) {
            // Update existing price instead of creating a new one
            return updatePrice(existingPrice.get().getId(), priceDto);
        }
        
        // Create a new price entity
        Price price = priceMapper.toEntity(priceDto, product);
        
        // Set default values if needed
        if (price.getEffectiveDate() == null) {
            price.setEffectiveDate(LocalDate.now());
        }
        
        // Calculate and set current price based on regular and sale price
        price.setProduct(product);
        
        // Save to the database
        price = priceRepository.save(price);
        
        return priceMapper.toDto(price);
    }

    /**
     * Updates an existing price record
     * 
     * @param id ID of the price record to update
     * @param priceDto Updated price data
     * @return The updated price as a DTO
     * @throws IllegalArgumentException if the price ID doesn't exist
     */
    @Transactional
    public PriceDto updatePrice(Long id, PriceDto priceDto) {
        if (id == null || priceDto == null) {
            throw new IllegalArgumentException("Price ID and data cannot be null");
        }
        
        // Find the existing price
        Price existingPrice = priceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Price not found with ID: " + id));
        
        // Check if the product ID has changed and needs to be updated
        if (priceDto.getProductId() != null && 
            (existingPrice.getProduct() == null || 
             !priceDto.getProductId().equals(existingPrice.getProduct().getId()))) {
            
            Product product = productService.getProductEntityById(priceDto.getProductId());
            priceMapper.updateEntity(priceDto, existingPrice, product);
        } else {
            // Update without changing the product
            priceMapper.updateEntity(priceDto, existingPrice);
        }
        
        // Save the updated price
        Price updatedPrice = priceRepository.save(existingPrice);
        
        return priceMapper.toDto(updatedPrice);
    }

    /**
     * Retrieves a price record by product ID
     * 
     * @param productId ID of the product
     * @return Price information as a DTO
     * @throws ProductNotFoundException if the product or its price doesn't exist
     */
    @Transactional(readOnly = true)
    public PriceDto getPriceByProductId(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Verify that the product exists
        Product product = productService.getProductEntityById(productId);
        
        // Find the price for this product
        Price price = priceRepository.findByProduct(product)
                .orElseThrow(() -> new ProductNotFoundException("Price not found for product with ID: " + productId));
        
        return priceMapper.toDto(price);
    }

    /**
     * Gets the current effective price for a product
     * 
     * @param productId ID of the product
     * @return Current price as BigDecimal
     * @throws ProductNotFoundException if the product or its price doesn't exist
     */
    @Transactional(readOnly = true)
    public BigDecimal getCurrentPrice(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Find the price for this product
        Optional<Price> priceOptional = priceRepository.findByProductId(productId);
        
        if (!priceOptional.isPresent()) {
            // Check if the product exists before throwing an exception
            productService.getProductEntityById(productId); // Will throw ProductNotFoundException if not found
            throw new ProductNotFoundException("Price not found for product with ID: " + productId);
        }
        
        Price price = priceOptional.get();
        return price.getCurrentPrice();
    }

    /**
     * Updates the regular price for a product
     * 
     * @param productId ID of the product
     * @param price New regular price
     * @throws ProductNotFoundException if the product doesn't exist
     */
    @Transactional
    public void updateRegularPrice(Long productId, BigDecimal price) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Regular price cannot be null or negative");
        }
        
        // Verify that the product exists
        Product product = productService.getProductEntityById(productId);
        
        // Find existing price or create a new one
        Price priceEntity = priceRepository.findByProduct(product)
                .orElseGet(() -> {
                    Price newPrice = new Price();
                    newPrice.setProduct(product);
                    newPrice.setCurrency("USD"); // Default currency
                    newPrice.setEffectiveDate(LocalDate.now());
                    return newPrice;
                });
        
        // Update the regular price
        priceEntity.setRegularPrice(price);
        
        // If no sale price is set, update current price as well
        if (priceEntity.getSalePrice() == null || !priceEntity.isOnSale()) {
            // No change to current price needed, as it's calculated from regular and sale price
        }
        
        priceRepository.save(priceEntity);
    }

    /**
     * Sets a sale price for a product
     * 
     * @param productId ID of the product
     * @param salePrice New sale price
     * @throws ProductNotFoundException if the product doesn't exist
     * @throws IllegalArgumentException if the sale price is invalid
     */
    @Transactional
    public void setSalePrice(Long productId, BigDecimal salePrice) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        if (salePrice == null || salePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Sale price cannot be null or negative");
        }
        
        // Find existing price
        Optional<Price> priceOptional = priceRepository.findByProductId(productId);
        
        Price priceEntity;
        if (priceOptional.isPresent()) {
            priceEntity = priceOptional.get();
            
            // Validate that sale price is less than regular price
            if (priceEntity.getRegularPrice() != null && 
                salePrice.compareTo(priceEntity.getRegularPrice()) >= 0) {
                throw new IllegalArgumentException("Sale price must be less than regular price");
            }
            
        } else {
            // If no price exists, we need to create a new price record with regular price
            Product product = productService.getProductEntityById(productId);
            
            // Cannot set a sale price without a regular price
            throw new IllegalArgumentException("Cannot set a sale price for product ID " + 
                productId + " without first setting a regular price");
        }
        
        // Set the sale price
        priceEntity.setSalePrice(salePrice);
        
        // Set effective dates for the sale if not already set
        if (priceEntity.getEffectiveDate() == null) {
            priceEntity.setEffectiveDate(LocalDate.now());
        }
        
        // Save the updated price
        priceRepository.save(priceEntity);
    }

    /**
     * Removes a sale price from a product, reverting to the regular price
     * 
     * @param productId ID of the product
     * @throws ProductNotFoundException if the product doesn't exist or has no price
     */
    @Transactional
    public void removeSalePrice(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Find existing price
        Price priceEntity = priceRepository.findByProductId(productId)
                .orElseThrow(() -> new ProductNotFoundException("Price not found for product with ID: " + productId));
        
        // Remove the sale price
        priceEntity.setSalePrice(null);
        
        // Reset any sale-specific dates
        // Keeping the effective date as is
        priceEntity.setExpiryDate(null);
        
        // Save the updated price
        priceRepository.save(priceEntity);
    }

    /**
     * Gets a list of products that are currently on sale
     * 
     * @return List of price DTOs for products on sale
     */
    @Transactional(readOnly = true)
    public List<PriceDto> getProductsOnSale() {
        List<Price> onSalePrices = priceRepository.findBySalePriceIsNotNull();
        
        // Filter to include only those with valid sale dates
        LocalDate today = LocalDate.now();
        
        List<Price> validSalePrices = onSalePrices.stream()
            .filter(price -> {
                boolean validEffective = price.getEffectiveDate() == null || 
                                        !today.isBefore(price.getEffectiveDate());
                boolean validExpiry = price.getExpiryDate() == null || 
                                     !today.isAfter(price.getExpiryDate());
                return validEffective && validExpiry;
            })
            .collect(java.util.stream.Collectors.toList());
        
        return priceMapper.toDtoList(validSalePrices);
    }

    /**
     * Calculates a discounted price based on an original price and discount percentage
     * 
     * @param originalPrice Original price
     * @param discountPercentage Discount percentage (e.g., 10.0 for 10%)
     * @return The discounted price
     * @throws IllegalArgumentException for invalid inputs
     */
    public BigDecimal calculateDiscountedPrice(BigDecimal originalPrice, double discountPercentage) {
        if (originalPrice == null) {
            throw new IllegalArgumentException("Original price cannot be null");
        }
        
        if (originalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Original price cannot be negative");
        }
        
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        
        // No discount case
        if (discountPercentage == 0) {
            return originalPrice;
        }
        
        // Full discount case
        if (discountPercentage == 100) {
            return BigDecimal.ZERO;
        }
        
        // Calculate discount amount
        BigDecimal discountFactor = BigDecimal.valueOf(discountPercentage / 100.0);
        BigDecimal discountAmount = originalPrice.multiply(discountFactor);
        
        // Calculate final price
        return originalPrice.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates tax amount based on a price and tax rate
     * 
     * @param price Base price
     * @param taxRate Tax rate as percentage (e.g., 7.5 for 7.5%)
     * @return The calculated tax amount
     * @throws IllegalArgumentException for invalid inputs
     */
    public BigDecimal calculateTax(BigDecimal price, BigDecimal taxRate) {
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        
        if (taxRate == null) {
            throw new IllegalArgumentException("Tax rate cannot be null");
        }
        
        if (taxRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tax rate cannot be negative");
        }
        
        // Zero tax case
        if (taxRate.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        // Calculate tax amount: price * (taxRate / 100)
        return price.multiply(taxRate.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP))
                .setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Gets the tax rate for a specific product
     * 
     * @param productId ID of the product
     * @return Tax rate as percentage or null if not set
     * @throws ProductNotFoundException if the product or its price doesn't exist
     */
    @Transactional(readOnly = true)
    public BigDecimal getProductTaxRate(Long productId) {
        PriceDto priceDto = getPriceByProductId(productId);
        return priceDto.getTaxRate();
    }
    
    /**
     * Sets the tax rate for a specific product
     * 
     * @param productId ID of the product
     * @param taxRate Tax rate as percentage
     * @throws ProductNotFoundException if the product doesn't exist
     */
    @Transactional
    public void setProductTaxRate(Long productId, BigDecimal taxRate) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tax rate cannot be null or negative");
        }
        
        // Find existing price or create a new one
        Optional<Price> priceOptional = priceRepository.findByProductId(productId);
        
        Price priceEntity;
        if (priceOptional.isPresent()) {
            priceEntity = priceOptional.get();
        } else {
            // If no price exists, we need to create a new price record
            Product product = productService.getProductEntityById(productId);
            
            // Cannot set a tax rate without a regular price
            throw new IllegalArgumentException("Cannot set a tax rate for product ID " + 
                productId + " without first setting a regular price");
        }
        
        // Set the tax rate
        priceEntity.setTaxRate(taxRate);
        
        // Save the updated price
        priceRepository.save(priceEntity);
    }
    
    /**
     * Gets the price history for a product
     * 
     * @param productId ID of the product
     * @return List of historical price records
     * @throws ProductNotFoundException if the product doesn't exist
     */
    @Transactional(readOnly = true)
    public List<PriceDto> getPriceHistory(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Verify that the product exists
        productService.getProductEntityById(productId);
        
        // Get price history ordered by effective date
        List<Price> priceHistory = priceRepository.findByProductIdOrderByEffectiveDateDesc(productId);
        
        return priceMapper.toDtoList(priceHistory);
    }
    
    // TODO: Implement price comparison functionality across different products
    // TODO: Add support for currency conversion for international pricing
    // TODO: Implement bulk price update operations
    
    // FIXME: Handle concurrent price updates to prevent race conditions
    // FIXME: Improve validation for price changes to ensure business rules are followed
}
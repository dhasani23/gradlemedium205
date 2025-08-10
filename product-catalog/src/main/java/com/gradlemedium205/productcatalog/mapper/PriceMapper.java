package com.gradlemedium205.productcatalog.mapper;

import com.gradlemedium205.productcatalog.entity.Price;
import com.gradlemedium205.productcatalog.dto.PriceDto;
import com.gradlemedium205.productcatalog.entity.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper utility for converting between Price entity and PriceDto.
 * This class provides methods for bi-directional conversion between entity and DTO objects.
 * 
 * @author gradlemedium205
 * @version 1.0
 */
public class PriceMapper {
    
    /**
     * Converts a Price entity to a PriceDto.
     * 
     * @param price the Price entity to convert
     * @return the resulting PriceDto, or null if the input is null
     */
    public PriceDto toDto(Price price) {
        if (price == null) {
            return null;
        }
        
        PriceDto priceDto = new PriceDto();
        priceDto.setId(price.getId());
        priceDto.setProductId(price.getProduct() != null ? price.getProduct().getId() : null);
        priceDto.setRegularPrice(price.getRegularPrice());
        priceDto.setSalePrice(price.getSalePrice());
        priceDto.setCurrentPrice(price.getCurrentPrice());
        priceDto.setCurrency(price.getCurrency());
        priceDto.setEffectiveDate(price.getEffectiveDate());
        priceDto.setExpiryDate(price.getExpiryDate());
        priceDto.setTaxRate(price.getTaxRate());
        
        return priceDto;
    }
    
    /**
     * Converts a PriceDto to a Price entity.
     * Note: This method creates a new Price entity but doesn't set the Product relationship.
     * The Product relationship should be set separately after calling this method.
     * 
     * @param priceDto the PriceDto to convert
     * @return the resulting Price entity, or null if the input is null
     */
    public Price toEntity(PriceDto priceDto) {
        if (priceDto == null) {
            return null;
        }
        
        Price price = new Price();
        updateEntity(priceDto, price);
        
        return price;
    }
    
    /**
     * Converts a list of Price entities to a list of PriceDtos.
     * 
     * @param prices the list of Price entities to convert
     * @return the resulting list of PriceDtos, or an empty list if the input is null
     */
    public List<PriceDto> toDtoList(List<Price> prices) {
        if (prices == null) {
            return new ArrayList<>();
        }
        
        return prices.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of PriceDtos to a list of Price entities.
     * Note: The Product relationships in the resulting entities should be set separately.
     * 
     * @param priceDtos the list of PriceDtos to convert
     * @return the resulting list of Price entities, or an empty list if the input is null
     */
    public List<Price> toEntityList(List<PriceDto> priceDtos) {
        if (priceDtos == null) {
            return new ArrayList<>();
        }
        
        return priceDtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing Price entity with data from a PriceDto.
     * Note: This method doesn't update the Product relationship. If needed, it should be updated separately.
     * 
     * @param priceDto the source PriceDto
     * @param price the target Price entity to update
     */
    public void updateEntity(PriceDto priceDto, Price price) {
        if (priceDto == null || price == null) {
            return;
        }
        
        // Do not update ID as it's typically managed by the persistence layer
        // price.setId(priceDto.getId());
        
        // We don't update the Product relationship here
        
        price.setRegularPrice(priceDto.getRegularPrice());
        price.setSalePrice(priceDto.getSalePrice());
        price.setCurrency(priceDto.getCurrency());
        price.setEffectiveDate(priceDto.getEffectiveDate());
        price.setExpiryDate(priceDto.getExpiryDate());
        price.setTaxRate(priceDto.getTaxRate());
        
        // FIXME: Need to validate currency code format (should be ISO 4217 compliant)
        
        // TODO: Consider adding validation for date ranges (expiry should be after effective)
        // TODO: Consider adding validation for negative prices
    }
    
    /**
     * Updates an existing Price entity with data from a PriceDto and sets the Product relationship.
     * Use this method when you have the Product instance and want to update both the price data
     * and its relationship to a product.
     * 
     * @param priceDto the source PriceDto
     * @param price the target Price entity to update
     * @param product the Product entity to associate with the Price
     */
    public void updateEntity(PriceDto priceDto, Price price, Product product) {
        updateEntity(priceDto, price);
        
        if (price != null && product != null) {
            price.setProduct(product);
        }
        
        // FIXME: Consider handling cases when product is null but priceDto.productId is not
    }
    
    /**
     * Creates a full Price entity from a PriceDto and a Product.
     * This is useful when creating a new Price entity from a DTO and you already have the Product instance.
     * 
     * @param priceDto the source PriceDto
     * @param product the Product entity to associate with the Price
     * @return a new Price entity with all properties set
     */
    public Price toEntity(PriceDto priceDto, Product product) {
        Price price = toEntity(priceDto);
        
        if (price != null && product != null) {
            price.setProduct(product);
        }
        
        return price;
    }
}
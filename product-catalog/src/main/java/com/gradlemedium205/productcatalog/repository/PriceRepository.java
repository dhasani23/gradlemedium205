package com.gradlemedium205.productcatalog.repository;

import com.gradlemedium205.productcatalog.entity.Price;
import com.gradlemedium205.productcatalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Price entity with pricing queries and historical price tracking.
 * <p>
 * This repository provides methods for retrieving and managing product pricing information,
 * including historical price data, price validation based on effective and expiry dates,
 * and specialized pricing queries.
 */
@Repository
public interface PriceRepository extends JpaRepository<Price, Long> {

    /**
     * Finds current price by product ID.
     * <p>
     * This method returns the currently valid price for a product based on
     * effective and expiry dates. If multiple valid prices exist, returns the one
     * with the most recent effective date.
     *
     * @param productId the product ID
     * @return an Optional containing the current price if found, empty otherwise
     */
    Optional<Price> findByProductId(Long productId);
    
    /**
     * Finds current price by product entity.
     * <p>
     * This method returns the currently valid price for a product based on
     * effective and expiry dates. If multiple valid prices exist, returns the one
     * with the most recent effective date.
     *
     * @param product the product entity
     * @return an Optional containing the current price if found, empty otherwise
     */
    Optional<Price> findByProduct(Product product);
    
    /**
     * Finds valid price by product ID and date range.
     * <p>
     * This method returns a price that is valid within the specified date range,
     * meaning its effective date is before or equal to the given effective date
     * and its expiry date is after or equal to the given expiry date.
     *
     * @param productId      the product ID
     * @param effectiveDate  the date from which the price is effective
     * @param expiryDate     the date until which the price is valid
     * @return an Optional containing the valid price if found, empty otherwise
     */
    Optional<Price> findByProductIdAndEffectiveDateLessThanEqualAndExpiryDateGreaterThanEqual(
            Long productId, LocalDate effectiveDate, LocalDate expiryDate);
    
    /**
     * Finds price history by product ID ordered by effective date.
     * <p>
     * This method returns a list of all prices for a specific product, ordered
     * by their effective dates in descending order (most recent first).
     *
     * @param productId the product ID
     * @return a list of prices for the product ordered by effective date
     */
    List<Price> findByProductIdOrderByEffectiveDateDesc(Long productId);
    
    /**
     * Finds products on sale.
     * <p>
     * This method returns a list of prices for products that are currently on sale,
     * meaning they have a non-null sale price.
     *
     * @return a list of prices for products on sale
     */
    List<Price> findBySalePriceIsNotNull();
    
    /**
     * Finds prices within a specified price range.
     * <p>
     * This method returns a list of prices where the regular price
     * falls within the specified minimum and maximum range.
     *
     * @param minPrice the minimum price (inclusive)
     * @param maxPrice the maximum price (inclusive)
     * @return a list of prices within the specified range
     */
    List<Price> findByRegularPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Finds prices by currency.
     * <p>
     * This method returns a list of all prices with the specified currency.
     *
     * @param currency the currency code (e.g., USD, EUR)
     * @return a list of prices with the specified currency
     */
    List<Price> findByCurrency(String currency);
    
    // TODO: Add query method for finding prices with upcoming sales
    // TODO: Add query method for finding prices expiring soon
    
    // FIXME: Consider adding a custom query to find prices that are valid for a specific date
    // FIXME: Current implementation might not handle timezone differences correctly
}
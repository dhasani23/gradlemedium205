package com.gradlemedium205.productcatalog.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Utility class providing helper methods for product operations and validations.
 * Contains various methods to validate product data, format product codes, and perform
 * price calculations.
 */
public final class ProductUtils {

    // Constants for validation
    private static final int MIN_PRODUCT_NAME_LENGTH = 3;
    private static final int MAX_PRODUCT_NAME_LENGTH = 100;
    private static final Pattern PRODUCT_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s\\-_&(),.]+$");
    private static final BigDecimal MIN_PRICE = BigDecimal.ZERO;
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999.99");
    private static final String PRODUCT_CODE_FORMAT = "%s-%06d";
    private static final int SCALE_FOR_PRICE = 2;

    /**
     * Public constructor for Spring dependency injection.
     */
    public ProductUtils() {
    }
    
    /**
     * Collects a stream into a list using Java 8 compatible approach.
     * This is a utility method for Java 8 environments where Stream.toList() is not available.
     * 
     * @param <T> the type of elements in the stream
     * @param stream the stream to collect
     * @return a list containing the elements of the stream
     */
    public static <T> java.util.List<T> toList(java.util.stream.Stream<T> stream) {
        return stream.collect(java.util.stream.Collectors.toList());
    }

    /**
     * Validates if a product name is valid.
     * A valid product name must:
     * - Not be null or empty
     * - Be between 3 and 100 characters
     * - Contain only alphanumeric characters, spaces, and common punctuation
     *
     * @param name the product name to validate
     * @return true if the product name is valid, false otherwise
     */
    public static boolean isValidProductName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        int length = name.trim().length();
        if (length < MIN_PRODUCT_NAME_LENGTH || length > MAX_PRODUCT_NAME_LENGTH) {
            return false;
        }

        return PRODUCT_NAME_PATTERN.matcher(name).matches();
    }

    /**
     * Validates if a product price is valid.
     * A valid price must:
     * - Not be null
     * - Be greater than or equal to zero
     * - Be less than or equal to 99,999.99
     *
     * @param price the price to validate
     * @return true if the price is valid, false otherwise
     */
    public static boolean isValidPrice(BigDecimal price) {
        if (price == null) {
            return false;
        }

        return price.compareTo(MIN_PRICE) >= 0 && price.compareTo(MAX_PRICE) <= 0;
    }

    /**
     * Formats a product code based on category code and sequence number.
     * The format is: {categoryCode}-{sequence} where sequence is padded with
     * leading zeros to make it 6 digits long.
     *
     * @param categoryCode the category code (e.g., "ELEC", "BOOK")
     * @param sequence the sequential number for the product
     * @return the formatted product code
     * @throws IllegalArgumentException if categoryCode is null or empty
     */
    public static String formatProductCode(String categoryCode, int sequence) {
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Category code cannot be null or empty");
        }
        
        // Ensure sequence is positive
        if (sequence < 0) {
            throw new IllegalArgumentException("Sequence number must be non-negative");
        }

        return String.format(PRODUCT_CODE_FORMAT, categoryCode.trim().toUpperCase(), sequence);
    }

    /**
     * Calculates the discounted price based on original price and discount percentage.
     * The result is rounded to 2 decimal places using HALF_UP rounding mode.
     *
     * @param originalPrice the original price of the product
     * @param discountPercentage the discount percentage (e.g., 10.0 for 10% discount)
     * @return the discounted price
     * @throws IllegalArgumentException if originalPrice is null or discount is invalid
     */
    public static BigDecimal calculateDiscountedPrice(BigDecimal originalPrice, double discountPercentage) {
        if (originalPrice == null) {
            throw new IllegalArgumentException("Original price cannot be null");
        }
        
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }

        // Calculate discount amount
        BigDecimal discountMultiplier = BigDecimal.ONE.subtract(
                BigDecimal.valueOf(discountPercentage).divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP));
        
        // Apply discount and round to 2 decimal places
        return originalPrice.multiply(discountMultiplier)
                .setScale(SCALE_FOR_PRICE, RoundingMode.HALF_UP);
    }
    
    /**
     * Normalizes a product name by trimming whitespace and converting to title case.
     * This is useful for display purposes or before storing product names.
     *
     * @param productName the product name to normalize
     * @return the normalized product name
     * @throws IllegalArgumentException if productName is null
     * 
     * TODO: Implement smart title case that preserves common abbreviations and brand names
     */
    public static String normalizeProductName(String productName) {
        if (productName == null) {
            throw new IllegalArgumentException("Product name cannot be null");
        }
        
        return productName.trim();
    }
    
    /**
     * Checks if the given price is on sale based on the comparison between
     * regular price and sale price.
     *
     * @param regularPrice the regular price of the product
     * @param salePrice the sale price of the product
     * @return true if the product is on sale (sale price < regular price), false otherwise
     * @throws IllegalArgumentException if either price is null
     * 
     * FIXME: Consider adding a minimum percentage difference to qualify as "on sale"
     */
    public static boolean isOnSale(BigDecimal regularPrice, BigDecimal salePrice) {
        if (regularPrice == null || salePrice == null) {
            throw new IllegalArgumentException("Prices cannot be null");
        }
        
        return salePrice.compareTo(regularPrice) < 0;
    }
}
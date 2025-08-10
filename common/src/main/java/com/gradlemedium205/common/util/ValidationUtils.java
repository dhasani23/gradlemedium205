package com.gradlemedium205.common.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class containing static methods for common validation operations.
 * This class provides functionality for validating email addresses, phone numbers,
 * and performing other common data format validation tasks.
 * 
 * @since 1.0
 */
public final class ValidationUtils {

    /**
     * Regular expression pattern for validating email addresses.
     * This pattern follows the RFC 5322 standard for email validation.
     */
    public static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");

    /**
     * Regular expression pattern for validating phone numbers.
     * This pattern validates phone numbers with optional country codes,
     * allowing for various formats like +1-123-456-7890, (123) 456-7890, etc.
     */
    public static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(\\+\\d{1,3}( )?)?((\\(\\d{3}\\))|\\d{3})[- .]?\\d{3}[- .]?\\d{4}$");

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ValidationUtils() {
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }

    /**
     * Validates if the provided email address format is correct.
     *
     * @param email the email address to validate
     * @return true if the email format is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        return matcher.matches();
    }

    /**
     * Validates if the provided phone number format is correct.
     *
     * @param phoneNumber the phone number to validate
     * @return true if the phone number format is valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            return false;
        }
        Matcher matcher = PHONE_PATTERN.matcher(phoneNumber);
        return matcher.matches();
    }

    /**
     * Checks if the provided string is not null and not empty.
     *
     * @param value the string to check
     * @return true if the string is not null and not empty, false otherwise
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates if the string length is within specified bounds.
     *
     * @param value the string to validate
     * @param minLength the minimum acceptable length (inclusive)
     * @param maxLength the maximum acceptable length (inclusive)
     * @return true if the string length is within bounds, false otherwise
     * @throws IllegalArgumentException if minLength is negative or greater than maxLength
     */
    public static boolean isValidLength(String value, int minLength, int maxLength) {
        if (minLength < 0) {
            throw new IllegalArgumentException("Minimum length cannot be negative");
        }
        if (minLength > maxLength) {
            throw new IllegalArgumentException("Minimum length cannot be greater than maximum length");
        }
        
        if (value == null) {
            return minLength == 0;
        }
        
        int length = value.length();
        return length >= minLength && length <= maxLength;
    }

    /**
     * Checks if the string contains only numeric characters.
     *
     * @param value the string to check
     * @return true if the string contains only numeric characters, false otherwise
     */
    public static boolean isNumeric(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        
        // Check each character in the string
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        
        return true;
    }
    
    // TODO: Add additional validation methods for dates, URLs, and other common formats
    
    // FIXME: Current email validation pattern does not support all valid TLDs according to latest standards
}
package com.gradlemedium205.common.util;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * Utility class for string manipulation operations including sanitization, 
 * formatting, and transformation.
 * 
 * This class provides common string operations used throughout the application.
 * All methods are static and the class cannot be instantiated.
 */
public final class StringUtils {

    /**
     * Regular expression pattern for removing special characters during sanitization
     */
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[^\\w\\s-]");
    
    /**
     * Character set used for random string generation
     */
    private static final String ALPHANUMERIC_CHARS = 
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    
    /**
     * Secure random instance for generating random strings
     */
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Private constructor to prevent instantiation of utility class
     */
    private StringUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Checks if the provided string is null or empty.
     *
     * @param str the string to check
     * @return true if the string is null or empty, false otherwise
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Checks if the provided string is not null and not empty.
     *
     * @param str the string to check
     * @return true if the string is not null and not empty, false otherwise
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * Capitalizes the first character of the provided string.
     * If the string is null or empty, returns the input unchanged.
     *
     * @param str the string to capitalize
     * @return the capitalized string, or the original string if it's null or empty
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        if (str.length() == 1) {
            return str.toUpperCase();
        }
        
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * Truncates the string to the specified maximum length.
     * If the string is shorter than maxLength, returns the original string.
     * If maxLength is negative, returns an empty string.
     *
     * @param str the string to truncate
     * @param maxLength the maximum length of the result string
     * @return the truncated string
     */
    public static String truncate(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        
        if (maxLength < 0) {
            return "";
        }
        
        if (str.length() <= maxLength) {
            return str;
        }
        
        return str.substring(0, maxLength);
    }

    /**
     * Sanitizes the string by removing special characters and trimming whitespace.
     * Returns null if the input is null.
     *
     * @param str the string to sanitize
     * @return the sanitized string
     */
    public static String sanitize(String str) {
        if (str == null) {
            return null;
        }
        
        // Replace special characters with empty string and trim whitespace
        String sanitized = SPECIAL_CHARS_PATTERN.matcher(str).replaceAll("");
        return sanitized.trim();
    }

    /**
     * Generates a random alphanumeric string of the specified length.
     * If the requested length is less than 1, returns an empty string.
     *
     * @param length the length of the random string to generate
     * @return the generated random string
     * @throws IllegalArgumentException if length is negative
     */
    public static String generateRandomString(int length) {
        if (length < 0) {
            throw new IllegalArgumentException("Length must be non-negative");
        }
        
        if (length == 0) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomIndex = RANDOM.nextInt(ALPHANUMERIC_CHARS.length());
            sb.append(ALPHANUMERIC_CHARS.charAt(randomIndex));
        }
        
        return sb.toString();
    }
    
    /**
     * TODO: Add method for replacing multiple characters in a string
     */
    
    /**
     * FIXME: The sanitize method should handle HTML escape characters properly
     */
}
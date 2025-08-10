package com.gradlemedium205.common.constants;

/**
 * Application-wide constants class containing standardized values used across the application.
 * This includes pagination settings, date/time format patterns, status indicators, and other
 * commonly used constants to maintain consistency throughout the codebase.
 * 
 * @since 1.0
 */
public final class CommonConstants {

    /**
     * Private constructor to prevent instantiation of constants class.
     */
    private CommonConstants() {
        throw new AssertionError("CommonConstants class should not be instantiated");
    }

    // Pagination constants
    /**
     * Default page size for paginated responses if not specified by the client.
     * Used across all paginated API endpoints.
     */
    public static final int DEFAULT_PAGE_SIZE = 20;
    
    /**
     * Maximum allowed page size for paginated responses to prevent excessive data loading.
     * Requests exceeding this limit will be capped to this value.
     */
    public static final int MAX_PAGE_SIZE = 100;
    
    // Date and time format constants
    /**
     * Standard date format pattern used across the application.
     * Format: yyyy-MM-dd (ISO 8601)
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    
    /**
     * Standard datetime format pattern used across the application.
     * Format: yyyy-MM-dd'T'HH:mm:ss.SSSXXX (ISO 8601 with timezone)
     */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";
    
    /**
     * Default timezone for the application.
     * Uses UTC for consistent time representation across different deployments.
     * 
     * TODO: Consider making this configurable via properties file
     */
    public static final String DEFAULT_TIMEZONE = "UTC";
    
    // Status indicators
    /**
     * Success status constant used in API responses.
     */
    public static final String SUCCESS_STATUS = "SUCCESS";
    
    /**
     * Error status constant used in API responses.
     */
    public static final String ERROR_STATUS = "ERROR";
    
    // FIXME: Add additional status codes as needed for different response scenarios
}
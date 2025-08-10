package com.gradlemedium205.common.util;

import com.gradlemedium205.common.constants.CommonConstants;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility class for date and time operations including formatting, parsing, and timezone conversions.
 * This class provides a standardized way to handle date/time operations across the application
 * to maintain consistency and simplify common date manipulation tasks.
 * 
 * @since 1.0
 */
public final class DateUtils {
    
    /**
     * Default formatter for dates using the application standard date format pattern.
     * Uses the format defined in {@link CommonConstants#DATE_FORMAT}.
     */
    public static final DateTimeFormatter DEFAULT_DATE_FORMATTER = 
            DateTimeFormatter.ofPattern(CommonConstants.DATE_FORMAT);
    
    /**
     * Default formatter for date-times using the application standard datetime format pattern.
     * Uses the format defined in {@link CommonConstants#DATETIME_FORMAT}.
     */
    public static final DateTimeFormatter DEFAULT_DATETIME_FORMATTER = 
            DateTimeFormatter.ofPattern(CommonConstants.DATETIME_FORMAT);
    
    /**
     * Default timezone for date/time operations.
     */
    private static final ZoneId DEFAULT_ZONE = ZoneId.of(CommonConstants.DEFAULT_TIMEZONE);
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private DateUtils() {
        throw new AssertionError("DateUtils class should not be instantiated");
    }
    
    /**
     * Formats a LocalDate instance to a string representation using the application's default date format.
     * 
     * @param date The LocalDate to format
     * @return Formatted date string, or null if the input date is null
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DEFAULT_DATE_FORMATTER);
    }
    
    /**
     * Formats a LocalDateTime instance to a string representation using the application's default datetime format.
     * 
     * @param dateTime The LocalDateTime to format
     * @return Formatted datetime string, or null if the input datetime is null
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DEFAULT_DATETIME_FORMATTER);
    }
    
    /**
     * Parses a date string into a LocalDate object using the application's default date format.
     * 
     * @param dateString The string to parse
     * @return LocalDate instance parsed from the string
     * @throws DateTimeParseException if the text cannot be parsed
     */
    public static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(dateString.trim(), DEFAULT_DATE_FORMATTER);
    }
    
    /**
     * Parses a datetime string into a LocalDateTime object using the application's default datetime format.
     * 
     * @param dateTimeString The string to parse
     * @return LocalDateTime instance parsed from the string
     * @throws DateTimeParseException if the text cannot be parsed
     */
    public static LocalDateTime parseDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeString.trim(), DEFAULT_DATETIME_FORMATTER);
    }
    
    /**
     * Returns the current timestamp in the system default timezone.
     * 
     * @return Current LocalDateTime instance
     */
    public static LocalDateTime getCurrentTimestamp() {
        return LocalDateTime.now();
    }
    
    /**
     * Adds a specified number of days to a given date.
     * 
     * @param date The base date
     * @param days Number of days to add (can be negative to subtract days)
     * @return A new LocalDate with the specified days added
     */
    public static LocalDate addDays(LocalDate date, long days) {
        if (date == null) {
            return null;
        }
        return date.plusDays(days);
    }
    
    /**
     * Safely parses a date string, returning null instead of throwing an exception for invalid formats.
     * 
     * @param dateString The string to parse
     * @return LocalDate instance parsed from the string, or null if parsing fails
     */
    public static LocalDate parseDateSafe(String dateString) {
        try {
            return parseDate(dateString);
        } catch (DateTimeParseException e) {
            // FIXME: Consider if logging is appropriate here
            return null;
        }
    }
    
    /**
     * Safely parses a datetime string, returning null instead of throwing an exception for invalid formats.
     * 
     * @param dateTimeString The string to parse
     * @return LocalDateTime instance parsed from the string, or null if parsing fails
     */
    public static LocalDateTime parseDateTimeSafe(String dateTimeString) {
        try {
            return parseDateTime(dateTimeString);
        } catch (DateTimeParseException e) {
            // FIXME: Consider if logging is appropriate here
            return null;
        }
    }
    
    /**
     * Converts a LocalDateTime to the application's default timezone.
     * 
     * TODO: Implement this method when timezone conversion is needed
     * 
     * @param dateTime The LocalDateTime to convert
     * @return LocalDateTime in the default timezone
     */
    public static LocalDateTime toDefaultTimeZone(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        // Implementation placeholder for timezone conversion
        // This would typically involve ZonedDateTime conversion
        return dateTime; // Temporary implementation
    }
}
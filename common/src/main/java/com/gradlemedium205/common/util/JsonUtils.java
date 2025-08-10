package com.gradlemedium205.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;

/**
 * Utility class for JSON serialization and deserialization operations using Jackson library.
 * This class provides methods to convert between Java objects and JSON strings.
 */
public final class JsonUtils {

    /**
     * Jackson ObjectMapper instance for JSON operations.
     * Configured as a singleton for efficient reuse across the application.
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private JsonUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Converts a Java object to a JSON string representation.
     *
     * @param object The object to convert to JSON
     * @return JSON string representation of the object
     * @throws RuntimeException if serialization fails
     */
    public static String toJson(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            // FIXME: Consider a more specific exception type rather than generic RuntimeException
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }

    /**
     * Converts a JSON string to a Java object of the specified type.
     *
     * @param json  The JSON string to convert
     * @param clazz The class of the target object
     * @param <T>   The type of the target object
     * @return An instance of the target class populated from the JSON string
     * @throws RuntimeException if deserialization fails
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (IOException e) {
            // TODO: Add logging to capture the specific exception details
            throw new RuntimeException("Failed to convert JSON to object of type " + clazz.getName(), e);
        }
    }

    /**
     * Converts a JSON string to a Java object using a TypeReference for complex generic types.
     * This method is useful for deserializing collections and other generic types.
     *
     * @param json          The JSON string to convert
     * @param typeReference The TypeReference representing the target type
     * @param <T>           The type of the target object
     * @return An instance of the target type populated from the JSON string
     * @throws RuntimeException if deserialization fails
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert JSON to complex type", e);
        }
    }

    /**
     * Validates whether the provided string is valid JSON.
     *
     * @param json The string to validate as JSON
     * @return true if the string is valid JSON, false otherwise
     */
    public static boolean isValidJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Parse the JSON string to validate its structure
            OBJECT_MAPPER.readTree(json);
            return true;
        } catch (IOException e) {
            // TODO: Consider adding debug level logging here
            return false;
        }
    }
    
    // TODO: Add methods for pretty-printing JSON and customizing ObjectMapper configuration
}
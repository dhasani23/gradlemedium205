package com.gradlemedium205.common.dto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Generic API response wrapper providing standardized response format for all REST endpoints.
 * This class encapsulates the response data with status indicators, messages, and timestamps
 * to ensure consistent API response structure across the application.
 *
 * @param <T> Type of data payload in the response
 */
public class ApiResponse<T> {

    /**
     * Flag indicating whether the API call was successful
     */
    private boolean success;
    
    /**
     * Response message or error description
     */
    private String message;
    
    /**
     * Response data payload
     */
    private T data;
    
    /**
     * Timestamp when the response was generated
     */
    private LocalDateTime timestamp;
    
    /**
     * Error code if the response indicates an error
     */
    private String errorCode;

    /**
     * Default constructor initializing timestamp to current time
     */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor with all fields
     *
     * @param success   whether the API call was successful
     * @param message   response message
     * @param data      response data payload
     * @param timestamp timestamp of response generation
     * @param errorCode error code if applicable
     */
    public ApiResponse(boolean success, String message, T data, LocalDateTime timestamp, String errorCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = (timestamp != null) ? timestamp : LocalDateTime.now();
        this.errorCode = errorCode;
    }

    /**
     * Creates a successful API response with data
     *
     * @param data response data
     * @param <T>  type of response data
     * @return a success response with the provided data
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Success", data, LocalDateTime.now(), null);
    }

    /**
     * Creates a successful API response with data and custom message
     *
     * @param data    response data
     * @param message success message
     * @param <T>     type of response data
     * @return a success response with the provided data and message
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now(), null);
    }

    /**
     * Creates an error API response with error message
     *
     * @param message error message
     * @param <T>     type of response data
     * @return an error response with the provided message
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now(), null);
    }

    /**
     * Creates an error API response with error code and message
     *
     * @param errorCode error code
     * @param message   error message
     * @param <T>       type of response data
     * @return an error response with the provided error code and message
     */
    public static <T> ApiResponse<T> error(String errorCode, String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now(), errorCode);
    }

    /**
     * Checks if the response indicates success
     *
     * @return true if the response indicates success, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Sets the success flag
     *
     * @param success whether the API call was successful
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Gets the response message
     *
     * @return the response message or error description
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the response message
     *
     * @param message response message or error description
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the response data
     *
     * @return the response data payload
     */
    public T getData() {
        return data;
    }

    /**
     * Sets the response data
     *
     * @param data response data payload
     */
    public void setData(T data) {
        this.data = data;
    }

    /**
     * Gets the response timestamp
     *
     * @return timestamp when the response was generated
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the response timestamp
     *
     * @param timestamp timestamp when the response was generated
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the error code
     *
     * @return error code if the response indicates an error, null otherwise
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Sets the error code
     *
     * @param errorCode error code for error responses
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Returns string representation of the API response
     * 
     * @return string representation of the response
     */
    @Override
    public String toString() {
        return "ApiResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", timestamp=" + timestamp +
                ", errorCode='" + errorCode + '\'' +
                '}';
    }

    /**
     * Compares this response with another object for equality
     * 
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ApiResponse<?> that = (ApiResponse<?>) o;
        return success == that.success &&
                Objects.equals(message, that.message) &&
                Objects.equals(data, that.data) &&
                Objects.equals(timestamp, that.timestamp) &&
                Objects.equals(errorCode, that.errorCode);
    }

    /**
     * Generates a hash code for this response
     * 
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(success, message, data, timestamp, errorCode);
    }
}
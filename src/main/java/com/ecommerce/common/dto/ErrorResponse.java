package com.ecommerce.common.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error response DTO used for returning consistent error information
 * to API consumers. Contains details about the error including error code,
 * message, status, and timestamp.
 */
public class ErrorResponse {
    
    private String errorCode;
    private String message;
    private String detailedMessage;
    private int status;
    private LocalDateTime timestamp;
    private Map<String, String> validationErrors;
    private Map<String, Object> additionalDetails;
    
    /**
     * Default constructor
     */
    public ErrorResponse() {
    }
    
    /**
     * Constructor with all basic error information
     * 
     * @param errorCode The error code identifying the error type
     * @param message User-friendly error message
     * @param detailedMessage Detailed error message for debugging
     * @param status HTTP status code
     * @param timestamp Time when the error occurred
     */
    public ErrorResponse(String errorCode, String message, String detailedMessage, int status, LocalDateTime timestamp) {
        this.errorCode = errorCode;
        this.message = message;
        this.detailedMessage = detailedMessage;
        this.status = status;
        this.timestamp = timestamp;
    }

    /**
     * @return the error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * @param errorCode the error code to set
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * @return the user-friendly error message
     */
    public String getMessage() {
        return message;
    }

    /**
     * @param message the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * @return the detailed error message
     */
    public String getDetailedMessage() {
        return detailedMessage;
    }

    /**
     * @param detailedMessage the detailed message to set
     */
    public void setDetailedMessage(String detailedMessage) {
        this.detailedMessage = detailedMessage;
    }

    /**
     * @return the HTTP status code
     */
    public int getStatus() {
        return status;
    }

    /**
     * @param status the HTTP status code to set
     */
    public void setStatus(int status) {
        this.status = status;
    }

    /**
     * @return the timestamp when the error occurred
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * @return validation errors map for validation exceptions
     */
    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    /**
     * @param validationErrors the validation errors to set
     */
    public void setValidationErrors(Map<String, String> validationErrors) {
        this.validationErrors = validationErrors;
    }

    /**
     * @return additional error details
     */
    public Map<String, Object> getAdditionalDetails() {
        return additionalDetails;
    }

    /**
     * @param additionalDetails the additional details to set
     */
    public void setAdditionalDetails(Map<String, Object> additionalDetails) {
        this.additionalDetails = additionalDetails;
    }
    
    /**
     * Adds a single additional detail to the error response
     * 
     * @param key The key for the additional detail
     * @param value The value for the additional detail
     */
    public void addAdditionalDetail(String key, Object value) {
        if (this.additionalDetails == null) {
            throw new IllegalStateException("AdditionalDetails map is null. Initialize it first.");
        }
        this.additionalDetails.put(key, value);
    }

    @Override
    public String toString() {
        return "ErrorResponse{" +
                "errorCode='" + errorCode + '\'' +
                ", message='" + message + '\'' +
                ", status=" + status +
                ", timestamp=" + timestamp +
                '}';
    }
}
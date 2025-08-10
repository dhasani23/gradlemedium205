package com.gradlemedium205.awsintegration.exception;

/**
 * Custom exception class for AWS integration related errors and failures.
 */
public class AwsException extends RuntimeException {

    /**
     * AWS specific error code for the exception
     */
    private final String awsErrorCode;
    
    /**
     * Name of the AWS service that caused the exception
     */
    private final String awsServiceName;
    
    /**
     * Constructor with message parameter
     *
     * @param message Error message describing the exception
     */
    public AwsException(String message) {
        super(message);
        this.awsErrorCode = null;
        this.awsServiceName = null;
    }
    
    /**
     * Constructor with message and cause parameters
     *
     * @param message Error message describing the exception
     * @param cause   The underlying cause of this exception
     */
    public AwsException(String message, Throwable cause) {
        super(message, cause);
        this.awsErrorCode = null;
        this.awsServiceName = null;
    }
    
    /**
     * Constructor with message, AWS error code, and service name parameters
     *
     * @param message        Error message describing the exception
     * @param awsErrorCode   The specific AWS error code
     * @param awsServiceName The name of the AWS service that caused the exception
     */
    public AwsException(String message, String awsErrorCode, String awsServiceName) {
        super(message);
        this.awsErrorCode = awsErrorCode;
        this.awsServiceName = awsServiceName;
    }
    
    /**
     * Get the AWS error code
     *
     * @return The AWS error code
     */
    public String getAwsErrorCode() {
        return awsErrorCode;
    }
    
    /**
     * Get the AWS service name
     *
     * @return The name of the AWS service that caused the exception
     */
    public String getAwsServiceName() {
        return awsServiceName;
    }
}
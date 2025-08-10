package com.gradlemedium205.awsintegration.exception;

/**
 * Specific exception class for SNS related errors and failures.
 */
public class SnsException extends RuntimeException {

    /**
     * ARN of the SNS topic involved in the error
     */
    private final String topicArn;
    
    /**
     * Error code
     */
    private final String errorCode;
    
    /**
     * Constructor with message parameter
     *
     * @param message Error message describing the exception
     */
    public SnsException(String message) {
        super(message);
        this.topicArn = null;
        this.errorCode = null;
    }
    
    /**
     * Constructor with message and topic ARN parameters
     *
     * @param message  Error message describing the exception
     * @param topicArn ARN of the SNS topic involved in the error
     */
    public SnsException(String message, String topicArn) {
        super(message);
        this.topicArn = topicArn;
        this.errorCode = null;
    }
    
    /**
     * Constructor with message, topic ARN and cause parameters
     *
     * @param message  Error message describing the exception
     * @param topicArn ARN of the SNS topic involved in the error
     * @param cause    The underlying cause of this exception
     */
    public SnsException(String message, String topicArn, Throwable cause) {
        super(message, cause);
        this.topicArn = topicArn;
        this.errorCode = null;
    }
    
    /**
     * Constructor with message, topic ARN, error code, and cause parameters
     *
     * @param message   Error message describing the exception
     * @param topicArn  ARN of the SNS topic involved in the error
     * @param errorCode AWS error code
     * @param cause     The underlying cause of this exception
     */
    public SnsException(String message, String topicArn, String errorCode, Throwable cause) {
        super(message, cause);
        this.topicArn = topicArn;
        this.errorCode = errorCode;
    }
    
    /**
     * Get the SNS topic ARN
     *
     * @return ARN of the SNS topic involved in the error
     */
    public String getTopicArn() {
        return topicArn;
    }
    
    /**
     * Get the error code
     *
     * @return AWS error code
     */
    public String getErrorCode() {
        return errorCode;
    }
}
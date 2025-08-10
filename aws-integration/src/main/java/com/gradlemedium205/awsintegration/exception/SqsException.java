package com.gradlemedium205.awsintegration.exception;

/**
 * Specific exception class for SQS related errors and failures.
 */
public class SqsException extends RuntimeException {

    /**
     * URL of the SQS queue involved in the error
     */
    private final String queueUrl;
    
    /**
     * Receipt handle of the SQS message that failed
     */
    private final String receiptHandle;
    
    /**
     * Constructor with message parameter
     *
     * @param message Error message describing the exception
     */
    public SqsException(String message) {
        super(message);
        this.queueUrl = null;
        this.receiptHandle = null;
    }
    
    /**
     * Constructor with message and cause
     *
     * @param message Error message describing the exception
     * @param cause   The underlying cause of this exception
     */
    public SqsException(String message, Throwable cause) {
        super(message, cause);
        this.queueUrl = null;
        this.receiptHandle = null;
    }
    
    /**
     * Constructor with message and queue URL parameters
     *
     * @param message  Error message describing the exception
     * @param queueUrl URL of the SQS queue involved in the error
     */
    public SqsException(String message, String queueUrl) {
        super(message);
        this.queueUrl = queueUrl;
        this.receiptHandle = null;
    }
    
    /**
     * Constructor with message, cause, and queue URL parameters
     *
     * @param message  Error message describing the exception
     * @param cause    The underlying cause of this exception
     * @param queueUrl URL of the SQS queue involved in the error
     */
    public SqsException(String message, Throwable cause, String queueUrl) {
        super(message, cause);
        this.queueUrl = queueUrl;
        this.receiptHandle = null;
    }
    
    /**
     * Constructor with all parameters
     *
     * @param message       Error message describing the exception
     * @param queueUrl      URL of the SQS queue involved in the error
     * @param receiptHandle Receipt handle of the SQS message that failed
     */
    public SqsException(String message, String queueUrl, String receiptHandle) {
        super(message);
        this.queueUrl = queueUrl;
        this.receiptHandle = receiptHandle;
    }
    
    /**
     * Get the SQS queue URL
     *
     * @return The URL of the SQS queue involved in the error
     */
    public String getQueueUrl() {
        return queueUrl;
    }
    
    /**
     * Get the SQS receipt handle
     *
     * @return The receipt handle of the SQS message that failed
     */
    public String getReceiptHandle() {
        return receiptHandle;
    }
}
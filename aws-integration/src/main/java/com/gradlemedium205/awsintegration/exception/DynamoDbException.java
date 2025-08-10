package com.gradlemedium205.awsintegration.exception;

/**
 * Exception thrown when a DynamoDB operation fails.
 */
public class DynamoDbException extends RuntimeException {

    private String entityType;
    private String operation;

    /**
     * Creates a new DynamoDbException with the specified detail message.
     *
     * @param message the detail message
     */
    public DynamoDbException(String message) {
        super(message);
    }

    /**
     * Creates a new DynamoDbException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    public DynamoDbException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Creates a new DynamoDbException with the specified detail message, cause, and operation details.
     *
     * @param message    the detail message
     * @param cause      the cause
     * @param entityType the entity type that was being operated on
     * @param operation  the operation that failed
     */
    public DynamoDbException(String message, Throwable cause, String entityType, String operation) {
        super(message, cause);
        this.entityType = entityType;
        this.operation = operation;
    }
    
    /**
     * Gets the entity type that was being operated on when the exception occurred.
     *
     * @return the entity type
     */
    public String getEntityType() {
        return entityType;
    }
    
    /**
     * Gets the operation that failed.
     *
     * @return the operation
     */
    public String getOperation() {
        return operation;
    }
}
package com.gradlemedium205.awsintegration.config;

/**
 * Configuration properties class for AWS services.
 * 
 * This class manages AWS configurations including regions, endpoints, credentials,
 * and service-specific settings for DynamoDB, SNS, and SQS services.
 */
public class AwsProperties {
    
    /**
     * AWS region for service operations
     */
    private String region;
    
    /**
     * AWS access key for authentication
     */
    private String accessKey;
    
    /**
     * AWS secret key for authentication
     */
    private String secretKey;
    
    /**
     * Custom DynamoDB endpoint URL
     * Used for local development or specific regional endpoints
     */
    private String dynamoDbEndpoint;
    
    /**
     * Custom SNS endpoint URL
     * Used for local development or specific regional endpoints
     */
    private String snsEndpoint;
    
    /**
     * Custom SQS endpoint URL
     * Used for local development or specific regional endpoints
     */
    private String sqsEndpoint;
    
    /**
     * Prefix for DynamoDB table names
     * Useful for environment isolation (e.g., dev-, test-, prod-)
     */
    private String tableNamePrefix;
    
    /**
     * Connection timeout in milliseconds
     * Default value will be used if not specified
     */
    private Integer connectionTimeout;
    
    /**
     * Number of retry attempts for failed operations
     * Default value will be used if not specified
     */
    private Integer retryCount;
    
    /**
     * Constructor with default region for testing
     */
    public AwsProperties() {
        this.region = "us-east-1"; // Default region
    }
    
    /**
     * Constructor with region
     * 
     * @param region AWS region to use
     */
    public AwsProperties(String region) {
        this.region = region;
    }
    
    /**
     * Get the AWS region
     * 
     * @return the configured AWS region
     */
    public String getRegion() {
        return region;
    }
    
    /**
     * Set the AWS region
     * 
     * @param region the AWS region to set
     */
    public void setRegion(String region) {
        this.region = region;
    }
    
    /**
     * Get the AWS access key
     * 
     * @return the configured AWS access key
     */
    public String getAccessKey() {
        return accessKey;
    }
    
    /**
     * Set the AWS access key
     * 
     * @param accessKey the AWS access key to set
     */
    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }
    
    /**
     * Get the AWS secret key
     * 
     * @return the configured AWS secret key
     */
    public String getSecretKey() {
        return secretKey;
    }
    
    /**
     * Set the AWS secret key
     * 
     * @param secretKey the AWS secret key to set
     */
    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }
    
    /**
     * Get the DynamoDB endpoint
     * 
     * @return the configured DynamoDB endpoint URL
     */
    public String getDynamoDbEndpoint() {
        return dynamoDbEndpoint;
    }
    
    /**
     * Set the DynamoDB endpoint
     * 
     * @param dynamoDbEndpoint the DynamoDB endpoint URL to set
     */
    public void setDynamoDbEndpoint(String dynamoDbEndpoint) {
        this.dynamoDbEndpoint = dynamoDbEndpoint;
    }
    
    /**
     * Get the SNS endpoint
     * 
     * @return the configured SNS endpoint URL
     */
    public String getSnsEndpoint() {
        return snsEndpoint;
    }
    
    /**
     * Set the SNS endpoint
     * 
     * @param snsEndpoint the SNS endpoint URL to set
     */
    public void setSnsEndpoint(String snsEndpoint) {
        this.snsEndpoint = snsEndpoint;
    }
    
    /**
     * Get the SQS endpoint
     * 
     * @return the configured SQS endpoint URL
     */
    public String getSqsEndpoint() {
        return sqsEndpoint;
    }
    
    /**
     * Set the SQS endpoint
     * 
     * @param sqsEndpoint the SQS endpoint URL to set
     */
    public void setSqsEndpoint(String sqsEndpoint) {
        this.sqsEndpoint = sqsEndpoint;
    }
    
    /**
     * Get the table name prefix
     * 
     * @return the configured table name prefix
     */
    public String getTableNamePrefix() {
        return tableNamePrefix;
    }
    
    /**
     * Set the table name prefix
     * 
     * @param tableNamePrefix the table name prefix to set
     */
    public void setTableNamePrefix(String tableNamePrefix) {
        this.tableNamePrefix = tableNamePrefix;
    }
    
    /**
     * Get the connection timeout
     * 
     * @return the configured connection timeout in milliseconds
     */
    public Integer getConnectionTimeout() {
        return connectionTimeout;
    }
    
    /**
     * Set the connection timeout
     * 
     * @param connectionTimeout the connection timeout in milliseconds to set
     */
    public void setConnectionTimeout(Integer connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }
    
    /**
     * Get the retry count
     * 
     * @return the configured number of retry attempts
     */
    public Integer getRetryCount() {
        return retryCount;
    }
    
    /**
     * Set the retry count
     * 
     * @param retryCount the number of retry attempts to set
     */
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    /**
     * Validates if the essential AWS properties are configured
     * 
     * @return true if all required properties are set, false otherwise
     */
    public boolean isValid() {
        return region != null && accessKey != null && secretKey != null;
    }
    
    /**
     * Creates a builder string with the current configuration settings
     * for debugging purposes, but excludes sensitive information
     * 
     * @return String representation of the configuration (excluding secrets)
     */
    @Override
    public String toString() {
        return "AwsProperties{" +
                "region='" + region + '\'' +
                ", accessKey='" + (accessKey != null ? "******" : null) + '\'' +
                ", secretKey='" + (secretKey != null ? "******" : null) + '\'' +
                ", dynamoDbEndpoint='" + dynamoDbEndpoint + '\'' +
                ", snsEndpoint='" + snsEndpoint + '\'' +
                ", sqsEndpoint='" + sqsEndpoint + '\'' +
                ", tableNamePrefix='" + tableNamePrefix + '\'' +
                ", connectionTimeout=" + connectionTimeout +
                ", retryCount=" + retryCount +
                '}';
    }
}
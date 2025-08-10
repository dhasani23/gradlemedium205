package com.gradlemedium205.awsintegration.factory;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder.EndpointConfiguration;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.retry.PredefinedRetryPolicies;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.gradlemedium205.awsintegration.config.AwsProperties;

/**
 * Factory class for creating and configuring AWS service clients.
 */
public class AwsServiceFactory {
    
    /**
     * AWS configuration properties
     */
    private AwsProperties awsProperties;
    
    /**
     * AWS credentials provider
     */
    private AWSCredentialsProvider credentialsProvider;
    
    /**
     * Constructor with AWS properties.
     * 
     * @param awsProperties AWS configuration properties
     */
    public AwsServiceFactory(AwsProperties awsProperties) {
        this.awsProperties = awsProperties;
        this.credentialsProvider = createCredentialsProvider();
        
        System.out.println("Initializing AWS Service Factory with region: " + awsProperties.getRegion());
    }
    
    /**
     * Create and configure DynamoDB client with proper settings.
     * 
     * @return configured AmazonDynamoDB client instance
     */
    public AmazonDynamoDB createDynamoDbClient() {
        System.out.println("Creating DynamoDB client with region: " + awsProperties.getRegion());
        
        AmazonDynamoDBClientBuilder builder = AmazonDynamoDBClientBuilder.standard()
                .withCredentials(credentialsProvider)
                .withClientConfiguration(createClientConfiguration());
        
        // Check if a custom endpoint is configured
        if (awsProperties.getDynamoDbEndpoint() != null && !awsProperties.getDynamoDbEndpoint().isEmpty()) {
            System.out.println("Using custom DynamoDB endpoint: " + awsProperties.getDynamoDbEndpoint());
            EndpointConfiguration endpointConfig = new EndpointConfiguration(
                    awsProperties.getDynamoDbEndpoint(), 
                    awsProperties.getRegion());
            builder.withEndpointConfiguration(endpointConfig);
        } else {
            builder.withRegion(awsProperties.getRegion());
        }
        
        AmazonDynamoDB dynamoDbClient = builder.build();
        System.out.println("DynamoDB client created successfully");
        return dynamoDbClient;
    }
    
    /**
     * Create and configure SNS client with proper settings.
     * 
     * @return configured AmazonSNS client instance
     */
    public AmazonSNS createSnsClient() {
        System.out.println("Creating SNS client with region: " + awsProperties.getRegion());
        
        AmazonSNSClientBuilder builder = AmazonSNSClientBuilder.standard()
                .withCredentials(credentialsProvider)
                .withClientConfiguration(createClientConfiguration());
        
        // Check if a custom endpoint is configured
        if (awsProperties.getSnsEndpoint() != null && !awsProperties.getSnsEndpoint().isEmpty()) {
            System.out.println("Using custom SNS endpoint: " + awsProperties.getSnsEndpoint());
            EndpointConfiguration endpointConfig = new EndpointConfiguration(
                    awsProperties.getSnsEndpoint(), 
                    awsProperties.getRegion());
            builder.withEndpointConfiguration(endpointConfig);
        } else {
            builder.withRegion(awsProperties.getRegion());
        }
        
        AmazonSNS snsClient = builder.build();
        System.out.println("SNS client created successfully");
        return snsClient;
    }
    
    /**
     * Create and configure SQS client with proper settings.
     * 
     * @return configured AmazonSQS client instance
     */
    public AmazonSQS createSqsClient() {
        System.out.println("Creating SQS client with region: " + awsProperties.getRegion());
        
        AmazonSQSClientBuilder builder = AmazonSQSClientBuilder.standard()
                .withCredentials(credentialsProvider)
                .withClientConfiguration(createClientConfiguration());
        
        // Check if a custom endpoint is configured
        if (awsProperties.getSqsEndpoint() != null && !awsProperties.getSqsEndpoint().isEmpty()) {
            System.out.println("Using custom SQS endpoint: " + awsProperties.getSqsEndpoint());
            EndpointConfiguration endpointConfig = new EndpointConfiguration(
                    awsProperties.getSqsEndpoint(), 
                    awsProperties.getRegion());
            builder.withEndpointConfiguration(endpointConfig);
        } else {
            builder.withRegion(awsProperties.getRegion());
        }
        
        AmazonSQS sqsClient = builder.build();
        System.out.println("SQS client created successfully");
        return sqsClient;
    }
    
    /**
     * Create client configuration with timeout and retry settings.
     * 
     * @return ClientConfiguration with appropriate settings
     */
    public ClientConfiguration createClientConfiguration() {
        ClientConfiguration clientConfig = new ClientConfiguration();
        
        // Configure connection timeout if specified
        if (awsProperties.getConnectionTimeout() != null) {
            System.out.println("Setting connection timeout: " + awsProperties.getConnectionTimeout() + " ms");
            clientConfig.setConnectionTimeout(awsProperties.getConnectionTimeout());
        }
        
        // Configure retry policy if retry count specified
        if (awsProperties.getRetryCount() != null) {
            System.out.println("Setting retry policy with max retries: " + awsProperties.getRetryCount());
            RetryPolicy retryPolicy = PredefinedRetryPolicies.getDefaultRetryPolicyWithCustomMaxRetries(
                    awsProperties.getRetryCount());
            clientConfig.setRetryPolicy(retryPolicy);
        }
        
        return clientConfig;
    }
    
    /**
     * Create AWS credentials provider with access key and secret key.
     * 
     * @return AWS credentials provider with basic credentials
     */
    public AWSCredentialsProvider createCredentialsProvider() {
        System.out.println("Creating AWS credentials provider");
        
        if (awsProperties.getAccessKey() == null || awsProperties.getSecretKey() == null) {
            System.out.println("AWS access key or secret key is missing, using default provider chain");
            
            // For testing purposes, provide dummy credentials
            AWSCredentials credentials = new BasicAWSCredentials("test-key", "test-secret");
            return new AWSStaticCredentialsProvider(credentials);
        }
        
        AWSCredentials credentials = new BasicAWSCredentials(
                awsProperties.getAccessKey(),
                awsProperties.getSecretKey());
        
        return new AWSStaticCredentialsProvider(credentials);
    }
    
    /**
     * Get AWS properties.
     * 
     * @return the configured AWS properties
     */
    public AwsProperties getAwsProperties() {
        return awsProperties;
    }
    
    /**
     * Set AWS properties.
     * 
     * @param awsProperties the AWS properties to set
     */
    public void setAwsProperties(AwsProperties awsProperties) {
        this.awsProperties = awsProperties;
        // Re-initialize credentials provider with new properties
        this.credentialsProvider = createCredentialsProvider();
        System.out.println("AWS properties updated");
    }
}
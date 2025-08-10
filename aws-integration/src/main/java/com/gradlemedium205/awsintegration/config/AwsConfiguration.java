package com.gradlemedium205.awsintegration.config;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder.EndpointConfiguration;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;

/**
 * AWS configuration class for setting up AWS clients.
 */
public class AwsConfiguration {

    private final AwsProperties awsProperties;

    /**
     * Constructor with AWS properties.
     * 
     * @param awsProperties AWS configuration properties
     */
    public AwsConfiguration(AwsProperties awsProperties) {
        this.awsProperties = awsProperties;
        System.out.println("Initializing AWS Configuration with region: " + awsProperties.getRegion());
    }
    
    /**
     * Returns the AWS properties.
     * 
     * @return AWS properties
     */
    public AwsProperties awsProperties() {
        return awsProperties;
    }

    /**
     * Creates AWS credentials from configuration properties.
     * 
     * @return AWS credentials
     */
    public AWSCredentials awsCredentials() {
        return new BasicAWSCredentials(
                awsProperties.getAccessKey(),
                awsProperties.getSecretKey()
        );
    }

    /**
     * Creates a DynamoDB client.
     * 
     * @return Amazon DynamoDB client
     */
    public AmazonDynamoDB dynamoDBClient() {
        AmazonDynamoDBClientBuilder builder = AmazonDynamoDBClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(awsCredentials()))
                .withRegion(awsProperties.getRegion());

        // Configure custom endpoint if specified
        if (awsProperties.getDynamoDbEndpoint() != null && !awsProperties.getDynamoDbEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new EndpointConfiguration(
                            awsProperties.getDynamoDbEndpoint(),
                            awsProperties.getRegion()
                    )
            );
        }

        return builder.build();
    }

    /**
     * Creates a DynamoDB mapper.
     * 
     * @return DynamoDB mapper
     */
    public DynamoDBMapper dynamoDBMapper() {
        return new DynamoDBMapper(dynamoDBClient());
    }

    /**
     * Creates an SNS client.
     * 
     * @return Amazon SNS client
     */
    public AmazonSNS snsClient() {
        AmazonSNSClientBuilder builder = AmazonSNSClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(awsCredentials()))
                .withRegion(awsProperties.getRegion());

        // Configure custom endpoint if specified
        if (awsProperties.getSnsEndpoint() != null && !awsProperties.getSnsEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new EndpointConfiguration(
                            awsProperties.getSnsEndpoint(),
                            awsProperties.getRegion()
                    )
            );
        }

        return builder.build();
    }

    /**
     * Creates an SQS client.
     * 
     * @return Amazon SQS client
     */
    public AmazonSQS sqsClient() {
        AmazonSQSClientBuilder builder = AmazonSQSClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(awsCredentials()))
                .withRegion(awsProperties.getRegion());

        // Configure custom endpoint if specified
        if (awsProperties.getSqsEndpoint() != null && !awsProperties.getSqsEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new EndpointConfiguration(
                            awsProperties.getSqsEndpoint(),
                            awsProperties.getRegion()
                    )
            );
        }

        return builder.build();
    }
}
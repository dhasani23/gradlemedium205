package com.gradlemedium205.awsintegration.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.gradlemedium205.awsintegration.repository.OrderDynamoDbRepository;
import com.gradlemedium205.awsintegration.repository.UserDynamoDbRepository;
import com.gradlemedium205.awsintegration.repository.impl.OrderDynamoDbRepositoryImpl;
import com.gradlemedium205.awsintegration.repository.impl.UserDynamoDbRepositoryImpl;

/**
 * Configuration class for DynamoDB-specific beans.
 */
public class DynamoDbConfiguration {

    private final AwsConfiguration awsConfiguration;

    /**
     * Constructor with AWS configuration.
     * 
     * @param awsConfiguration AWS configuration
     */
    public DynamoDbConfiguration(AwsConfiguration awsConfiguration) {
        this.awsConfiguration = awsConfiguration;
    }

    /**
     * Creates a DynamoDB client.
     * 
     * @return Amazon DynamoDB client
     */
    public AmazonDynamoDB dynamoDBClient() {
        return awsConfiguration.dynamoDBClient();
    }

    /**
     * Creates a DynamoDB mapper.
     * 
     * @return DynamoDB mapper
     */
    public DynamoDBMapper dynamoDBMapper() {
        return awsConfiguration.dynamoDBMapper();
    }

    /**
     * Creates an OrderDynamoDbRepository.
     * 
     * @return OrderDynamoDbRepository implementation
     */
    public OrderDynamoDbRepository orderDynamoDbRepository() {
        return new OrderDynamoDbRepositoryImpl(dynamoDBMapper());
    }

    /**
     * Creates a UserDynamoDbRepository.
     * 
     * @return UserDynamoDbRepository implementation
     */
    public UserDynamoDbRepository userDynamoDbRepository() {
        return new UserDynamoDbRepositoryImpl(dynamoDBMapper());
    }
}
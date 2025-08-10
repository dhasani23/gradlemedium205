package com.gradlemedium205.awsintegration.repository.impl;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.gradlemedium205.awsintegration.exception.DynamoDbException;
import com.gradlemedium205.awsintegration.repository.UserDynamoDbRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ArrayList;

/**
 * Implementation of user-specific DynamoDB repository with custom query methods for user data operations.
 */
public class UserDynamoDbRepositoryImpl extends DynamoDbRepositoryImpl<Object> implements UserDynamoDbRepository {

    private final Class<?> userClass;
    
    /**
     * Constructor with DynamoDB mapper
     * 
     * @param dynamoDBMapper the DynamoDB mapper used for database operations
     * @throws IllegalArgumentException if dynamoDBMapper is null
     */
    public UserDynamoDbRepositoryImpl(DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper, Object.class);
        Objects.requireNonNull(dynamoDBMapper, "DynamoDBMapper cannot be null");
        this.userClass = Object.class;
    }

    @Override
    public Object findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        try {
            Map<String, AttributeValue> eav = new HashMap<>();
            eav.put(":email", new AttributeValue().withS(email));
            
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("email = :email")
                    .withExpressionAttributeValues(eav);
            
            List<Object> results = new ArrayList<>();
            
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            throw new DynamoDbException("Failed to find user by email: " + email, e,
                    "User", "findByEmail");
        }
    }

    @Override
    public Object findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        
        try {
            Map<String, AttributeValue> eav = new HashMap<>();
            eav.put(":username", new AttributeValue().withS(username));
            
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("username = :username")
                    .withExpressionAttributeValues(eav);
            
            List<Object> results = new ArrayList<>();
            
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            throw new DynamoDbException("Failed to find user by username: " + username, e,
                    "User", "findByUsername");
        }
    }

    @Override
    public List<Object> findByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        
        try {
            Map<String, AttributeValue> eav = new HashMap<>();
            eav.put(":status", new AttributeValue().withS(status));
            
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("enabled = :status")
                    .withExpressionAttributeValues(eav);
            
            return new ArrayList<>();
        } catch (Exception e) {
            throw new DynamoDbException("Failed to find users by status: " + status, e,
                    "User", "findByStatus");
        }
    }

    @Override
    public List<Object> findActiveUsers() {
        try {
            Map<String, AttributeValue> eav = new HashMap<>();
            eav.put(":enabled", new AttributeValue().withBOOL(true));
            
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("enabled = :enabled")
                    .withExpressionAttributeValues(eav);
            
            return new ArrayList<>();
        } catch (Exception e) {
            throw new DynamoDbException("Failed to find active users", e, 
                    "User", "findActiveUsers");
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        try {
            return findByEmail(email) != null;
        } catch (DynamoDbException e) {
            throw e;
        } catch (Exception e) {
            throw new DynamoDbException("Failed to check if user exists by email: " + email, e,
                    "User", "existsByEmail");
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        
        try {
            return findByUsername(username) != null;
        } catch (DynamoDbException e) {
            throw e;
        } catch (Exception e) {
            throw new DynamoDbException("Failed to check if user exists by username: " + username, e,
                    "User", "existsByUsername");
        }
    }
}
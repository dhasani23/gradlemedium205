package com.gradlemedium205.awsintegration.repository.impl;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.gradlemedium205.awsintegration.exception.DynamoDbException;
import com.gradlemedium205.awsintegration.repository.DynamoDbRepository;

import java.util.List;
import java.util.Objects;

/**
 * Generic implementation of DynamoDB repository providing common database operations using DynamoDBMapper.
 *
 * @param <T> the type of entity managed by this repository
 */
@SuppressWarnings("unchecked")
public class DynamoDbRepositoryImpl<T> implements DynamoDbRepository<T> {

    /**
     * DynamoDB mapper for database operations
     */
    private final DynamoDBMapper dynamoDBMapper;
    
    /**
     * Class type of the entity
     */
    private final Class<?> entityClass;

    /**
     * Constructor with DynamoDB mapper and entity class
     *
     * @param dynamoDBMapper the DynamoDB mapper used for database operations
     * @param entityClass the class type of the entity
     */
    public DynamoDbRepositoryImpl(DynamoDBMapper dynamoDBMapper, Class<?> entityClass) {
        this.dynamoDBMapper = Objects.requireNonNull(dynamoDBMapper, "DynamoDBMapper cannot be null");
        this.entityClass = Objects.requireNonNull(entityClass, "Entity class cannot be null");
    }

    @Override
    public T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        try {
            dynamoDBMapper.save(entity);
            return entity;
        } catch (Exception e) {
            throw new DynamoDbException("Failed to save entity", e);
        }
    }

    @Override
    public T findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty");
        }
        
        try {
            Object result = dynamoDBMapper.load(entityClass, id);
            return (T) result;
        } catch (Exception e) {
            throw new DynamoDbException("Failed to find entity by ID: " + id, e);
        }
    }

    @Override
    public List<T> findAll() {
        try {
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
            return dynamoDBMapper.scan((Class<T>) entityClass, scanExpression);
        } catch (Exception e) {
            throw new DynamoDbException("Failed to find all entities", e);
        }
    }

    @Override
    public void deleteById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty");
        }
        
        try {
            T entity = findById(id);
            if (entity != null) {
                dynamoDBMapper.delete(entity);
            }
        } catch (DynamoDbException e) {
            throw e;
        } catch (Exception e) {
            throw new DynamoDbException("Failed to delete entity by ID: " + id, e);
        }
    }

    @Override
    public void delete(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        try {
            dynamoDBMapper.delete(entity);
        } catch (Exception e) {
            throw new DynamoDbException("Failed to delete entity", e);
        }
    }

    @Override
    public boolean existsById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty");
        }
        
        try {
            return findById(id) != null;
        } catch (DynamoDbException e) {
            throw e;
        } catch (Exception e) {
            throw new DynamoDbException("Failed to check if entity exists by ID: " + id, e);
        }
    }

    @Override
    public long count() {
        try {
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
            return dynamoDBMapper.count(entityClass, scanExpression);
        } catch (Exception e) {
            throw new DynamoDbException("Failed to count entities", e);
        }
    }

    /**
     * Get DynamoDB mapper
     */
    public DynamoDBMapper getDynamoDBMapper() {
        return dynamoDBMapper;
    }
    
    /**
     * Get entity class
     */
    public Class<?> getEntityClass() {
        return entityClass;
    }
}
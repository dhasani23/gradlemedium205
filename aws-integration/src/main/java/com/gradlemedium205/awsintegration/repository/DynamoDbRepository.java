package com.gradlemedium205.awsintegration.repository;

import java.util.List;

/**
 * Generic DynamoDB repository interface defining standard CRUD operations for DynamoDB entities.
 * This interface provides a consistent API for working with different entity types in DynamoDB.
 * 
 * @param <T> the type of entity managed by this repository
 */
public interface DynamoDbRepository<T> {

    /**
     * Saves an entity to DynamoDB. This operation can be used for both 
     * creating new entities and updating existing ones.
     *
     * @param entity the entity to save
     * @return the saved entity, possibly with generated IDs or timestamps
     * @throws IllegalArgumentException if the entity is null or invalid
     */
    T save(T entity);

    /**
     * Finds an entity by its unique identifier.
     *
     * @param id the ID of the entity to find
     * @return the found entity or null if none exists with the given ID
     * @throws IllegalArgumentException if id is null or empty
     */
    T findById(String id);

    /**
     * Retrieves all entities of the managed type from DynamoDB.
     * 
     * @return a list of all entities, or an empty list if none exist
     * @throws RuntimeException if there's an error accessing the database
     */
    List<T> findAll();

    /**
     * Deletes an entity by its unique identifier.
     * 
     * @param id the ID of the entity to delete
     * @throws IllegalArgumentException if id is null or empty
     */
    void deleteById(String id);

    /**
     * Deletes the given entity from DynamoDB.
     * 
     * @param entity the entity to delete
     * @throws IllegalArgumentException if the entity is null
     */
    void delete(T entity);

    /**
     * Checks if an entity with the given ID exists.
     * 
     * @param id the ID to check for existence
     * @return true if an entity with the given ID exists, false otherwise
     * @throws IllegalArgumentException if id is null or empty
     */
    boolean existsById(String id);

    /**
     * Counts the total number of entities of this type in DynamoDB.
     * 
     * @return the count of entities
     * @throws RuntimeException if there's an error accessing the database
     */
    long count();
}
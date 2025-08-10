package com.gradlemedium205.awsintegration.repository;

import java.util.Date;
import java.util.List;

/**
 * Order-specific DynamoDB repository interface extending base repository with order-related query methods.
 * This interface provides specialized data access operations for Order entities stored in DynamoDB.
 * It extends the generic DynamoDbRepository interface with methods specific to order operations.
 */
public interface OrderDynamoDbRepository extends DynamoDbRepository<Object> {
    
    /**
     * Finds all orders associated with the given customer ID.
     * 
     * @param customerId the unique identifier of the customer
     * @return a list of orders belonging to the specified customer, or an empty list if none found
     * @throws IllegalArgumentException if customerId is null or empty
     */
    List<Object> findByCustomerId(String customerId);
    
    /**
     * Finds all orders with the specified status.
     * 
     * @param status the order status to search for
     * @return a list of orders with the specified status, or an empty list if none found
     * @throws IllegalArgumentException if status is null or invalid
     */
    List<Object> findByStatus(String status);
    
    /**
     * Finds all orders created within the specified date range.
     * Orders with creation date equal to startDate or endDate are included in the results.
     * 
     * @param startDate the start date (inclusive) of the range
     * @param endDate the end date (inclusive) of the range
     * @return a list of orders within the specified date range, or an empty list if none found
     * @throws IllegalArgumentException if startDate or endDate is null
     * @throws IllegalArgumentException if startDate is after endDate
     */
    List<Object> findByDateRange(Date startDate, Date endDate);
    
    /**
     * Finds all orders with a pending status.
     * This is a convenience method equivalent to findByStatus("PENDING").
     * 
     * @return a list of pending orders, or an empty list if none found
     * @throws RuntimeException if there's an error accessing the database
     */
    List<Object> findPendingOrders();
    
    /**
     * Finds all orders with a completed status.
     * This is a convenience method equivalent to findByStatus("COMPLETED").
     * 
     * @return a list of completed orders, or an empty list if none found
     * @throws RuntimeException if there's an error accessing the database
     */
    List<Object> findCompletedOrders();
    
    /**
     * Finds an order by its unique order number.
     * 
     * @param orderNumber the order number to search for
     * @return the order with the specified order number, or null if not found
     * @throws IllegalArgumentException if orderNumber is null or empty
     * @throws RuntimeException if there's an error accessing the database
     */
    Object findByOrderNumber(String orderNumber);
}
package com.ecommerce.testing.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * TestDataManager is responsible for creating and managing test data for integration tests.
 * It provides methods for creating specific test data sets, tracking created data,
 * and cleaning up after tests are completed to ensure a clean testing environment.
 */
public class TestDataManager {
    
    private static final Logger logger = Logger.getLogger(TestDataManager.class.getName());
    
    /**
     * Map of test data sets for different testing scenarios
     * Key: Data set name, Value: Data set configuration/content
     */
    private Map<String, Object> testDataSets;
    
    /**
     * List of created test data identifiers for tracking and cleanup
     * Contains identifiers (like database IDs) of data created during tests
     */
    private List<String> createdTestData;
    
    /**
     * Creates a new TestDataManager instance.
     */
    public TestDataManager() {
        this.testDataSets = new HashMap<>();
        this.createdTestData = new ArrayList<>();
        initializeDefaultTestDataSets();
    }
    
    /**
     * Initialize default test data sets that are commonly used in tests
     */
    @SuppressWarnings("unchecked")
    private void initializeDefaultTestDataSets() {
        // Product catalog test data
        Map<String, Object> productCatalogData = new HashMap<>();
        productCatalogData.put("standardProducts", createStandardProductsData());
        productCatalogData.put("discountedProducts", createDiscountedProductsData());
        testDataSets.put("productCatalog", productCatalogData);
        
        // User data
        Map<String, Object> userData = new HashMap<>();
        userData.put("customers", createCustomersData());
        userData.put("admins", createAdminsData());
        testDataSets.put("users", userData);
        
        // Order data
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("pendingOrders", createPendingOrdersData());
        orderData.put("completedOrders", createCompletedOrdersData());
        testDataSets.put("orders", orderData);
        
        logger.info("Default test data sets initialized");
    }
    
    /**
     * Creates test data for a specific scenario
     * 
     * @param dataSetName Name of the data set to create (must exist in testDataSets)
     * @throws IllegalArgumentException if the requested data set doesn't exist
     */
    public void createTestData(String dataSetName) {
        if (!testDataSets.containsKey(dataSetName)) {
            throw new IllegalArgumentException("Unknown test data set: " + dataSetName);
        }
        
        logger.info("Creating test data for scenario: " + dataSetName);
        
        try {
            Object dataSet = testDataSets.get(dataSetName);
            
            if (dataSetName.equals("productCatalog")) {
                createProductCatalogTestData(dataSet);
            } else if (dataSetName.equals("users")) {
                createUserTestData(dataSet);
            } else if (dataSetName.equals("orders")) {
                createOrderTestData(dataSet);
            } else {
                // Generic handling for other data sets
                createGenericTestData(dataSetName, dataSet);
            }
            
            logger.info("Successfully created test data for: " + dataSetName);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to create test data for: " + dataSetName, e);
            throw new RuntimeException("Test data creation failed", e);
        }
    }
    
    /**
     * Cleans up all created test data to restore the system to a clean state
     */
    public void cleanupTestData() {
        logger.info("Cleaning up " + createdTestData.size() + " test data items");
        
        // Process in reverse order to handle dependencies correctly
        for (int i = createdTestData.size() - 1; i >= 0; i--) {
            String dataId = createdTestData.get(i);
            try {
                // Parse the identifier to determine type and actual ID
                String[] parts = dataId.split(":");
                String type = parts[0];
                String id = parts[1];
                
                deleteTestData(type, id);
                logger.fine("Deleted test data: " + dataId);
            } catch (Exception e) {
                logger.log(Level.WARNING, "Failed to delete test data: " + dataId, e);
                // Continue with other deletions even if one fails
            }
        }
        
        createdTestData.clear();
        logger.info("Test data cleanup completed");
    }
    
    /**
     * Resets database to clean state for testing
     * This is more comprehensive than cleanupTestData as it can reset the entire database
     */
    public void resetDatabase() {
        logger.info("Resetting database to clean state");
        
        try {
            // First clean up any tracked test data
            cleanupTestData();
            
            // Then perform database truncation/reset operations
            truncateOrderTables();
            truncateProductTables();
            truncateUserTables();
            
            // Reset sequences/auto-increment counters
            resetDatabaseSequences();
            
            logger.info("Database reset completed successfully");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Database reset failed", e);
            throw new RuntimeException("Failed to reset database", e);
        }
    }
    
    /**
     * Helper method to delete test data based on type and ID
     */
    private void deleteTestData(String type, String id) {
        // FIXME: Implement actual deletion logic based on database connectivity
        switch (type) {
            case "product":
                // Delete product logic here
                break;
            case "user":
                // Delete user logic here
                break;
            case "order":
                // Delete order logic here
                break;
            default:
                logger.warning("Unknown test data type: " + type);
        }
    }
    
    /**
     * Create product catalog test data
     */
    private void createProductCatalogTestData(Object dataSet) {
        // TODO: Implement actual database operations to create product test data
        Map<String, Object> productData = (Map<String, Object>) dataSet;
        
        // Track created data for later cleanup
        createdTestData.add("product:1001");
        createdTestData.add("product:1002");
        createdTestData.add("product:1003");
    }
    
    /**
     * Create user test data
     */
    private void createUserTestData(Object dataSet) {
        // TODO: Implement actual database operations to create user test data
        Map<String, Object> userData = (Map<String, Object>) dataSet;
        
        // Track created data for later cleanup
        createdTestData.add("user:101");
        createdTestData.add("user:102");
    }
    
    /**
     * Create order test data
     */
    private void createOrderTestData(Object dataSet) {
        // TODO: Implement actual database operations to create order test data
        Map<String, Object> orderData = (Map<String, Object>) dataSet;
        
        // Track created data for later cleanup
        createdTestData.add("order:5001");
        createdTestData.add("order:5002");
    }
    
    /**
     * Generic handler for other types of test data
     */
    private void createGenericTestData(String dataSetName, Object dataSet) {
        // TODO: Implement generic data creation logic
        logger.info("Creating generic test data for: " + dataSetName);
        
        // Track created data with generic identifier
        createdTestData.add("generic:" + System.currentTimeMillis());
    }
    
    /**
     * Truncate order-related tables
     */
    private void truncateOrderTables() {
        // TODO: Implement actual truncation of order tables
        logger.info("Truncating order tables");
    }
    
    /**
     * Truncate product-related tables
     */
    private void truncateProductTables() {
        // TODO: Implement actual truncation of product tables
        logger.info("Truncating product tables");
    }
    
    /**
     * Truncate user-related tables
     */
    private void truncateUserTables() {
        // TODO: Implement actual truncation of user tables
        logger.info("Truncating user tables");
    }
    
    /**
     * Reset database sequences/auto-increment counters
     */
    private void resetDatabaseSequences() {
        // TODO: Implement actual sequence reset logic
        logger.info("Resetting database sequences");
    }
    
    /**
     * Helper method to create standard products test data
     */
    private List<Map<String, Object>> createStandardProductsData() {
        List<Map<String, Object>> products = new ArrayList<>();
        
        Map<String, Object> product1 = new HashMap<>();
        product1.put("name", "Standard Laptop");
        product1.put("price", 999.99);
        product1.put("category", "Electronics");
        product1.put("stockQuantity", 50);
        
        Map<String, Object> product2 = new HashMap<>();
        product2.put("name", "Standard Phone");
        product2.put("price", 499.99);
        product2.put("category", "Electronics");
        product2.put("stockQuantity", 100);
        
        products.add(product1);
        products.add(product2);
        
        return products;
    }
    
    /**
     * Helper method to create discounted products test data
     */
    private List<Map<String, Object>> createDiscountedProductsData() {
        List<Map<String, Object>> products = new ArrayList<>();
        
        Map<String, Object> product1 = new HashMap<>();
        product1.put("name", "Sale Laptop");
        product1.put("price", 799.99);
        product1.put("originalPrice", 1099.99);
        product1.put("category", "Electronics");
        product1.put("stockQuantity", 20);
        
        Map<String, Object> product2 = new HashMap<>();
        product2.put("name", "Sale Phone");
        product2.put("price", 399.99);
        product2.put("originalPrice", 599.99);
        product2.put("category", "Electronics");
        product2.put("stockQuantity", 30);
        
        products.add(product1);
        products.add(product2);
        
        return products;
    }
    
    /**
     * Helper method to create customer user test data
     */
    private List<Map<String, Object>> createCustomersData() {
        List<Map<String, Object>> customers = new ArrayList<>();
        
        Map<String, Object> customer1 = new HashMap<>();
        customer1.put("username", "customer1");
        customer1.put("email", "customer1@example.com");
        customer1.put("status", "ACTIVE");
        
        Map<String, Object> customer2 = new HashMap<>();
        customer2.put("username", "customer2");
        customer2.put("email", "customer2@example.com");
        customer2.put("status", "ACTIVE");
        
        customers.add(customer1);
        customers.add(customer2);
        
        return customers;
    }
    
    /**
     * Helper method to create admin user test data
     */
    private List<Map<String, Object>> createAdminsData() {
        List<Map<String, Object>> admins = new ArrayList<>();
        
        Map<String, Object> admin1 = new HashMap<>();
        admin1.put("username", "admin1");
        admin1.put("email", "admin1@example.com");
        admin1.put("role", "ADMIN");
        admin1.put("status", "ACTIVE");
        
        admins.add(admin1);
        
        return admins;
    }
    
    /**
     * Helper method to create pending orders test data
     */
    private List<Map<String, Object>> createPendingOrdersData() {
        List<Map<String, Object>> orders = new ArrayList<>();
        
        Map<String, Object> order1 = new HashMap<>();
        order1.put("customerId", "101");
        order1.put("orderStatus", "PENDING");
        order1.put("totalAmount", 1299.98);
        
        orders.add(order1);
        
        return orders;
    }
    
    /**
     * Helper method to create completed orders test data
     */
    private List<Map<String, Object>> createCompletedOrdersData() {
        List<Map<String, Object>> orders = new ArrayList<>();
        
        Map<String, Object> order1 = new HashMap<>();
        order1.put("customerId", "102");
        order1.put("orderStatus", "COMPLETED");
        order1.put("totalAmount", 499.99);
        
        orders.add(order1);
        
        return orders;
    }
}
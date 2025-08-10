package com.gradlemedium205.productcatalog.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.gradlemedium205.productcatalog.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * DynamoDB repository for Product entity providing scalable product data storage and retrieval.
 */
@Repository
public class ProductDynamoRepository {

    private final DynamoDBMapper dynamoDBMapper;

    /**
     * Constructor with DynamoDB mapper.
     * 
     * @param dynamoDBMapper the DynamoDB mapper used for database operations
     */
    @Autowired
    public ProductDynamoRepository(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    /**
     * Save a product to DynamoDB.
     *
     * @param product the product to save
     * @return the saved product
     */
    public Product save(Product product) {
        try {
            dynamoDBMapper.save(product);
            return product;
        } catch (Exception e) {
            throw new RuntimeException("Failed to save product: " + e.getMessage(), e);
        }
    }

    /**
     * Find a product by its ID.
     *
     * @param productId the product ID
     * @return the product, or empty if not found
     */
    public Optional<Product> findById(String productId) {
        try {
            Product product = dynamoDBMapper.load(Product.class, productId);
            return Optional.ofNullable(product);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find product by id: " + e.getMessage(), e);
        }
    }

    /**
     * Find all products.
     *
     * @return a list of all products
     */
    public List<Product> findAll() {
        try {
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
            return dynamoDBMapper.scan(Product.class, scanExpression);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find all products: " + e.getMessage(), e);
        }
    }

    /**
     * Delete a product from DynamoDB.
     *
     * @param product the product to delete
     */
    public void delete(Product product) {
        try {
            dynamoDBMapper.delete(product);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete product: " + e.getMessage(), e);
        }
    }

    /**
     * Finds product by product code in DynamoDB.
     * 
     * @param productCode the product code to search for
     * @return an Optional containing the product if found, empty Optional otherwise
     */
    public Optional<Product> findByProductCode(String productCode) {
        if (productCode == null || productCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Product code cannot be null or empty");
        }

        try {
            Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
            expressionAttributeValues.put(":productCodeValue", new AttributeValue().withS(productCode));
            
            // Assuming there's a Global Secondary Index on productCode attribute named "ProductCodeIndex"
            DynamoDBQueryExpression<Product> queryExpression = new DynamoDBQueryExpression<Product>()
                    .withIndexName("ProductCodeIndex")
                    .withConsistentRead(false) // GSI queries don't support consistent reads
                    .withKeyConditionExpression("productCode = :productCodeValue")
                    .withExpressionAttributeValues(expressionAttributeValues);
            
            List<Product> results = dynamoDBMapper.query(Product.class, queryExpression);
            
            // Product code should be unique, so we should get at most one result
            return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
        } catch (Exception e) {
            throw new RuntimeException("Failed to find product by product code: " + productCode, e);
        }
    }

    /**
     * Finds products by category in DynamoDB.
     * 
     * @param category the category to search for
     * @return a list of products in the specified category, or an empty list if none found
     */
    public List<Product> findByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be null or empty");
        }

        try {
            // Create a map of attribute names and values for the query
            Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
            expressionAttributeValues.put(":categoryValue", new AttributeValue().withS(category));
            
            // We need to use expression attribute names to avoid conflicts with reserved words
            Map<String, String> expressionAttributeNames = new HashMap<>();
            expressionAttributeNames.put("#category", "category");
            
            // Use scan with filter expression since we may not have a GSI on category name
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("#category.name = :categoryValue")
                    .withExpressionAttributeValues(expressionAttributeValues)
                    .withExpressionAttributeNames(expressionAttributeNames);
            
            return dynamoDBMapper.scan(Product.class, scanExpression);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find products by category: " + category, e);
        }
    }

    /**
     * Finds products by brand in DynamoDB.
     * 
     * @param brand the brand to search for
     * @return a list of products with the specified brand, or an empty list if none found
     */
    public List<Product> findByBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be null or empty");
        }

        try {
            Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
            expressionAttributeValues.put(":brandValue", new AttributeValue().withS(brand));
            
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("brand = :brandValue")
                    .withExpressionAttributeValues(expressionAttributeValues);
            
            // TODO: Consider creating a GSI on brand if this query is frequently used
            
            return dynamoDBMapper.scan(Product.class, scanExpression);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find products by brand: " + brand, e);
        }
    }

    /**
     * Finds products by status in DynamoDB.
     * 
     * @param status the status to search for (e.g., ACTIVE, INACTIVE, DISCONTINUED)
     * @return a list of products with the specified status, or an empty list if none found
     */
    public List<Product> findByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }

        try {
            Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
            expressionAttributeValues.put(":statusValue", new AttributeValue().withS(status));
            
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("status = :statusValue")
                    .withExpressionAttributeValues(expressionAttributeValues);
            
            return dynamoDBMapper.scan(Product.class, scanExpression);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find products by status: " + status, e);
        }
    }

    /**
     * Searches products by name in DynamoDB. This performs a partial case-insensitive match.
     * 
     * @param name the name or partial name to search for
     * @return a list of products matching the name criteria, or an empty list if none found
     */
    public List<Product> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }

        try {
            // Use contains expression for partial name matching
            Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
            expressionAttributeValues.put(":nameValue", new AttributeValue().withS(name.toLowerCase()));
            
            // The contains function requires using expression attribute names to avoid reserved keyword conflicts
            Map<String, String> expressionAttributeNames = new HashMap<>();
            expressionAttributeNames.put("#productName", "name");
            
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression()
                    .withFilterExpression("contains(lower(#productName), :nameValue)")
                    .withExpressionAttributeValues(expressionAttributeValues)
                    .withExpressionAttributeNames(expressionAttributeNames);
            
            return dynamoDBMapper.scan(Product.class, scanExpression);
            
            // FIXME: DynamoDB doesn't directly support case-insensitive searches or the lower() function
            // A better approach would be to store a lowercase version of the name as a separate attribute
            // or implement client-side filtering if the dataset is small enough
        } catch (Exception e) {
            throw new RuntimeException("Failed to search products by name containing: " + name, e);
        }
    }

    /**
     * Finds recent products in DynamoDB, ordered by creation date descending.
     * 
     * @param limit maximum number of products to return
     * @return a list of recent products limited to the specified count
     */
    public List<Product> findRecentProducts(int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("Limit must be greater than 0");
        }

        try {
            // DynamoDB doesn't directly support ordering in queries unless it's on a sort key
            // We'll need to fetch all products and sort them client-side
            DynamoDBScanExpression scanExpression = new DynamoDBScanExpression();
            List<Product> allProducts = dynamoDBMapper.scan(Product.class, scanExpression);
            
            // Sort by createdAt date descending and limit results
            return allProducts.stream()
                    .sorted(Comparator.comparing(Product::getCreatedAt).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());
            
            // TODO: Implement a more efficient solution using GSI on createdAt if the dataset is large
        } catch (Exception e) {
            throw new RuntimeException("Failed to find recent products with limit: " + limit, e);
        }
    }

    /**
     * Updates product status in DynamoDB.
     * 
     * @param productId the ID of the product to update
     * @param status the new status to set
     */
    public void updateProductStatus(String productId, String status) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }

        try {
            // First, load the existing product
            Product product = dynamoDBMapper.load(Product.class, productId);
            if (product == null) {
                throw new RuntimeException("Product not found with ID: " + productId);
            }
            
            // Update the status and save changes
            product.setStatus(status);
            // If this entity extends BaseEntity, update the updated timestamp
            product.setUpdatedAt(LocalDateTime.now());
            dynamoDBMapper.save(product);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update product status. ID: " + productId + ", Status: " + status, e);
        }
    }
}
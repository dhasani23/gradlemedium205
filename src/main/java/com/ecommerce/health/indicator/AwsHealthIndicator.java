package com.ecommerce.health.indicator;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.dynamodbv2.model.ListTablesRequest;
import com.amazonaws.services.dynamodbv2.model.ListTablesResult;
import com.amazonaws.services.sns.model.ListTopicsRequest;
import com.amazonaws.services.sns.model.ListTopicsResult;
import com.amazonaws.services.sqs.model.ListQueuesRequest;
import com.amazonaws.services.sqs.model.ListQueuesResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Health indicator for monitoring AWS services connectivity and status.
 * This class implements Spring's HealthIndicator interface to provide health 
 * information about AWS services including DynamoDB, SNS, and SQS.
 */
@Component
public class AwsHealthIndicator implements HealthIndicator {
    
    private static final Logger logger = LoggerFactory.getLogger(AwsHealthIndicator.class);
    
    /**
     * Health status cache timeout (30 seconds)
     */
    private static final long STATUS_CACHE_TIMEOUT = TimeUnit.SECONDS.toMillis(30);
    
    /**
     * DynamoDB client for health checks
     */
    private final AmazonDynamoDB dynamoDbClient;
    
    /**
     * SNS client for health checks
     */
    private final AmazonSNS snsClient;
    
    /**
     * SQS client for health checks
     */
    private final AmazonSQS sqsClient;
    
    /**
     * Cached health status
     */
    private Health cachedHealth;
    
    /**
     * Timestamp when the health status was last checked
     */
    private long lastCheckedTimestamp;
    
    /**
     * Constructor for AwsHealthIndicator
     * 
     * @param dynamoDbClient DynamoDB client for health checks
     * @param snsClient SNS client for health checks
     * @param sqsClient SQS client for health checks
     */
    @Autowired
    public AwsHealthIndicator(AmazonDynamoDB dynamoDbClient, AmazonSNS snsClient, AmazonSQS sqsClient) {
        this.dynamoDbClient = dynamoDbClient;
        this.snsClient = snsClient;
        this.sqsClient = sqsClient;
        this.lastCheckedTimestamp = 0;
    }
    
    /**
     * Performs AWS services health check
     * 
     * @return Health object containing status and details of AWS services
     */
    @Override
    public Health health() {
        // Check if we have a valid cached result to avoid excessive AWS API calls
        if (cachedHealth != null && 
            System.currentTimeMillis() - lastCheckedTimestamp < STATUS_CACHE_TIMEOUT) {
            logger.debug("Returning cached AWS services health status");
            return cachedHealth;
        }
        
        logger.debug("Checking AWS services health");
        
        try {
            // Check individual AWS service health
            boolean dynamoDbHealth = checkDynamoDbHealth();
            boolean snsHealth = checkSnsHealth();
            boolean sqsHealth = checkSqsHealth();
            
            // Overall health is UP only if all services are healthy
            boolean overallHealth = dynamoDbHealth && snsHealth && sqsHealth;
            
            Health.Builder builder = overallHealth ? Health.up() : Health.down();
            
            // Add service status details
            Map<String, Object> dynamoDbDetails = getDynamoDbDetails(dynamoDbHealth);
            Map<String, Object> snsDetails = getSnsDetails(snsHealth);
            Map<String, Object> sqsDetails = getSqsDetails(sqsHealth);
            
            builder.withDetail("dynamoDB", dynamoDbDetails);
            builder.withDetail("sns", snsDetails);
            builder.withDetail("sqs", sqsDetails);
            builder.withDetail("timestamp", System.currentTimeMillis());
            
            // Cache the result
            cachedHealth = builder.build();
            lastCheckedTimestamp = System.currentTimeMillis();
            
            return cachedHealth;
        } catch (Exception e) {
            logger.error("Error checking AWS services health", e);
            
            // Create error health status
            Health.Builder builder = Health.down();
            builder.withDetail("error", e.getMessage());
            builder.withDetail("errorType", e.getClass().getName());
            builder.withDetail("timestamp", System.currentTimeMillis());
            
            // Cache the error result
            cachedHealth = builder.build();
            lastCheckedTimestamp = System.currentTimeMillis();
            
            return cachedHealth;
        }
    }
    
    /**
     * Checks DynamoDB service availability
     * 
     * @return true if DynamoDB service is available and responsive, false otherwise
     */
    public boolean checkDynamoDbHealth() {
        logger.debug("Checking DynamoDB health");
        
        try {
            long startTime = System.currentTimeMillis();
            
            // Perform a simple API operation to check connectivity
            ListTablesRequest request = new ListTablesRequest().withLimit(1);
            ListTablesResult result = dynamoDbClient.listTables(request);
            
            long responseTime = System.currentTimeMillis() - startTime;
            logger.debug("DynamoDB health check successful, response time: {} ms", responseTime);
            
            return true;
        } catch (AmazonServiceException e) {
            logger.warn("DynamoDB health check failed: {} - HTTP Status: {}", 
                       e.getMessage(), e.getStatusCode());
            return false;
        } catch (Exception e) {
            logger.warn("DynamoDB health check failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks SNS service availability
     * 
     * @return true if SNS service is available and responsive, false otherwise
     */
    public boolean checkSnsHealth() {
        logger.debug("Checking SNS health");
        
        try {
            long startTime = System.currentTimeMillis();
            
            // Perform a simple API operation to check connectivity
            ListTopicsRequest request = new ListTopicsRequest();
            ListTopicsResult result = snsClient.listTopics(request);
            
            long responseTime = System.currentTimeMillis() - startTime;
            logger.debug("SNS health check successful, response time: {} ms", responseTime);
            
            return true;
        } catch (AmazonServiceException e) {
            logger.warn("SNS health check failed: {} - HTTP Status: {}", 
                       e.getMessage(), e.getStatusCode());
            return false;
        } catch (Exception e) {
            logger.warn("SNS health check failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks SQS service availability
     * 
     * @return true if SQS service is available and responsive, false otherwise
     */
    public boolean checkSqsHealth() {
        logger.debug("Checking SQS health");
        
        try {
            long startTime = System.currentTimeMillis();
            
            // Perform a simple API operation to check connectivity
            ListQueuesRequest request = new ListQueuesRequest();
            ListQueuesResult result = sqsClient.listQueues(request);
            
            long responseTime = System.currentTimeMillis() - startTime;
            logger.debug("SQS health check successful, response time: {} ms", responseTime);
            
            return true;
        } catch (AmazonServiceException e) {
            logger.warn("SQS health check failed: {} - HTTP Status: {}", 
                       e.getMessage(), e.getStatusCode());
            return false;
        } catch (Exception e) {
            logger.warn("SQS health check failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets detailed information about DynamoDB health
     * 
     * @param isHealthy Whether the DynamoDB service is healthy
     * @return Map of DynamoDB health details
     */
    private Map<String, Object> getDynamoDbDetails(boolean isHealthy) {
        Map<String, Object> details = new HashMap<>();
        details.put("status", isHealthy ? "UP" : "DOWN");
        
        if (isHealthy) {
            try {
                // Get additional details about the DynamoDB service
                long startTime = System.currentTimeMillis();
                ListTablesResult result = dynamoDbClient.listTables(new ListTablesRequest().withLimit(10));
                long responseTime = System.currentTimeMillis() - startTime;
                
                details.put("responseTime", responseTime + "ms");
                details.put("tableCount", result.getTableNames().size());
                details.put("region", dynamoDbClient.getRegion().getName());
                
                // Get endpoint information if available
                try {
                    details.put("endpoint", dynamoDbClient.getEndpoint().getServiceEndpoint());
                } catch (Exception e) {
                    logger.debug("Unable to determine DynamoDB endpoint: {}", e.getMessage());
                }
            } catch (Exception e) {
                logger.warn("Error getting DynamoDB details: {}", e.getMessage());
                details.put("detailsError", e.getMessage());
            }
        } else {
            details.put("error", "DynamoDB service is not available");
        }
        
        return details;
    }
    
    /**
     * Gets detailed information about SNS health
     * 
     * @param isHealthy Whether the SNS service is healthy
     * @return Map of SNS health details
     */
    private Map<String, Object> getSnsDetails(boolean isHealthy) {
        Map<String, Object> details = new HashMap<>();
        details.put("status", isHealthy ? "UP" : "DOWN");
        
        if (isHealthy) {
            try {
                // Get additional details about the SNS service
                long startTime = System.currentTimeMillis();
                ListTopicsResult result = snsClient.listTopics();
                long responseTime = System.currentTimeMillis() - startTime;
                
                details.put("responseTime", responseTime + "ms");
                details.put("topicCount", result.getTopics().size());
                details.put("region", snsClient.getRegion().getName());
                
                // Get endpoint information if available
                try {
                    details.put("endpoint", snsClient.getEndpoint().getServiceEndpoint());
                } catch (Exception e) {
                    logger.debug("Unable to determine SNS endpoint: {}", e.getMessage());
                }
            } catch (Exception e) {
                logger.warn("Error getting SNS details: {}", e.getMessage());
                details.put("detailsError", e.getMessage());
            }
        } else {
            details.put("error", "SNS service is not available");
        }
        
        return details;
    }
    
    /**
     * Gets detailed information about SQS health
     * 
     * @param isHealthy Whether the SQS service is healthy
     * @return Map of SQS health details
     */
    private Map<String, Object> getSqsDetails(boolean isHealthy) {
        Map<String, Object> details = new HashMap<>();
        details.put("status", isHealthy ? "UP" : "DOWN");
        
        if (isHealthy) {
            try {
                // Get additional details about the SQS service
                long startTime = System.currentTimeMillis();
                ListQueuesResult result = sqsClient.listQueues();
                long responseTime = System.currentTimeMillis() - startTime;
                
                details.put("responseTime", responseTime + "ms");
                details.put("queueCount", result.getQueueUrls() != null ? result.getQueueUrls().size() : 0);
                details.put("region", sqsClient.getRegion().getName());
                
                // Get endpoint information if available
                try {
                    details.put("endpoint", sqsClient.getEndpoint().getServiceEndpoint());
                } catch (Exception e) {
                    logger.debug("Unable to determine SQS endpoint: {}", e.getMessage());
                }
            } catch (Exception e) {
                logger.warn("Error getting SQS details: {}", e.getMessage());
                details.put("detailsError", e.getMessage());
            }
        } else {
            details.put("error", "SQS service is not available");
        }
        
        return details;
    }
    
    /**
     * Reset cached health status to force a fresh check
     */
    public void resetCache() {
        this.cachedHealth = null;
        this.lastCheckedTimestamp = 0;
        logger.debug("Reset AWS health cache");
    }
}
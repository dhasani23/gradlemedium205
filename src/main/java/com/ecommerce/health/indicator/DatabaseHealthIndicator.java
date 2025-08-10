package com.ecommerce.health.indicator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Health indicator for monitoring database connectivity and performance.
 * This class implements Spring's HealthIndicator interface to provide
 * health information about database connections and performance metrics.
 */
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthIndicator.class);
    
    /**
     * Maximum acceptable database response time in milliseconds
     */
    private static final long MAX_ACCEPTABLE_RESPONSE_TIME = 1000;
    
    /**
     * Health status cache timeout (1 minute)
     */
    private static final long STATUS_CACHE_TIMEOUT = TimeUnit.MINUTES.toMillis(1);
    
    /**
     * The query used to validate database connectivity
     */
    private static final String VALIDATION_QUERY = "SELECT 1";
    
    /**
     * Data source for database connection testing
     */
    private final DataSource dataSource;
    
    /**
     * JDBC template for executing health check queries
     */
    private final JdbcTemplate jdbcTemplate;
    
    /**
     * Cached health status
     */
    private Health cachedHealth;
    
    /**
     * Timestamp when the health status was last checked
     */
    private long lastCheckedTimestamp;
    
    /**
     * Constructor for DatabaseHealthIndicator
     * 
     * @param dataSource Data source for database connection testing
     * @param jdbcTemplate JDBC template for executing health check queries
     */
    @Autowired
    public DatabaseHealthIndicator(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
        this.lastCheckedTimestamp = 0;
    }
    
    /**
     * Performs database health check
     * 
     * @return Health object containing database status and details
     */
    @Override
    public Health health() {
        // Check if we have a valid cached result to avoid excessive checks
        if (cachedHealth != null && 
            System.currentTimeMillis() - lastCheckedTimestamp < STATUS_CACHE_TIMEOUT) {
            logger.debug("Returning cached database health status");
            return cachedHealth;
        }
        
        logger.debug("Checking database health");
        
        try {
            // Check database connectivity
            boolean isConnected = checkDatabaseConnectivity();
            
            // Measure response time only if connected
            long responseTime = isConnected ? measureResponseTime() : -1;
            
            Health.Builder builder = isConnected ? Health.up() : Health.down();
            
            // Add details to health status
            builder.withDetail("connected", isConnected);
            
            if (isConnected) {
                builder.withDetail("responseTime", responseTime + "ms");
                
                // Check if response time exceeds threshold
                boolean responseTimeAcceptable = responseTime <= MAX_ACCEPTABLE_RESPONSE_TIME;
                if (!responseTimeAcceptable) {
                    builder.withDetail("warning", "Database response time is high");
                }
                
                // Get additional database information
                try {
                    Map<String, Object> dbInfo = getDatabaseMetadata();
                    builder.withDetails(dbInfo);
                } catch (Exception e) {
                    logger.warn("Failed to retrieve database metadata: {}", e.getMessage());
                }
                
                // Check connection pool status
                try {
                    Map<String, Object> poolInfo = getConnectionPoolInfo();
                    builder.withDetail("connectionPool", poolInfo);
                } catch (Exception e) {
                    logger.warn("Failed to retrieve connection pool info: {}", e.getMessage());
                }
            } else {
                builder.withDetail("error", "Database connection failed");
            }
            
            builder.withDetail("timestamp", System.currentTimeMillis());
            
            // Cache the result
            cachedHealth = builder.build();
            lastCheckedTimestamp = System.currentTimeMillis();
            
            return cachedHealth;
        } catch (Exception e) {
            logger.error("Error checking database health", e);
            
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
     * Checks if database is accessible
     * 
     * @return true if database is accessible, false otherwise
     */
    public boolean checkDatabaseConnectivity() {
        logger.debug("Checking database connectivity");
        
        try {
            // First try using JDBC template to execute validation query
            jdbcTemplate.queryForObject(VALIDATION_QUERY, Integer.class);
            logger.debug("Database connectivity check successful");
            return true;
        } catch (DataAccessException e) {
            logger.warn("JDBC template connectivity check failed: {}", e.getMessage());
            
            // Fall back to basic connection test
            return checkBasicConnectivity();
        }
    }
    
    /**
     * Measures database response time for performance monitoring
     * 
     * @return Response time in milliseconds
     */
    public long measureResponseTime() {
        logger.debug("Measuring database response time");
        
        try {
            long startTime = System.currentTimeMillis();
            
            // Execute validation query to measure response time
            jdbcTemplate.queryForObject(VALIDATION_QUERY, Integer.class);
            
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            logger.debug("Database response time: {} ms", responseTime);
            
            return responseTime;
        } catch (DataAccessException e) {
            logger.error("Failed to measure database response time", e);
            return -1;
        }
    }
    
    /**
     * Fallback method to check basic connectivity using raw JDBC connection
     * 
     * @return true if connection can be established, false otherwise
     */
    private boolean checkBasicConnectivity() {
        Connection connection = null;
        
        try {
            logger.debug("Attempting basic database connectivity check");
            connection = dataSource.getConnection();
            boolean valid = connection.isValid(5); // 5 seconds timeout
            
            logger.debug("Basic connectivity check result: {}", valid);
            return valid;
        } catch (SQLException e) {
            logger.error("Basic connectivity check failed", e);
            return false;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    logger.warn("Error closing database connection", e);
                }
            }
        }
    }
    
    /**
     * Retrieves database metadata for health details
     * 
     * @return Map of database metadata
     */
    private Map<String, Object> getDatabaseMetadata() {
        Map<String, Object> metadata = new HashMap<>();
        Connection connection = null;
        
        try {
            connection = dataSource.getConnection();
            
            metadata.put("databaseProductName", connection.getMetaData().getDatabaseProductName());
            metadata.put("databaseProductVersion", connection.getMetaData().getDatabaseProductVersion());
            metadata.put("driverName", connection.getMetaData().getDriverName());
            metadata.put("driverVersion", connection.getMetaData().getDriverVersion());
            
            // Check if database is in read-only mode
            boolean readOnly = connection.isReadOnly();
            metadata.put("readOnly", readOnly);
            
            if (readOnly) {
                metadata.put("warning", "Database is in read-only mode");
            }
            
            return metadata;
        } catch (SQLException e) {
            logger.warn("Failed to retrieve database metadata", e);
            
            metadata.put("error", "Failed to retrieve database metadata: " + e.getMessage());
            return metadata;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    logger.warn("Error closing database connection", e);
                }
            }
        }
    }
    
    /**
     * Gets information about the connection pool
     * 
     * @return Map of connection pool metrics
     */
    private Map<String, Object> getConnectionPoolInfo() {
        Map<String, Object> poolInfo = new HashMap<>();
        
        try {
            // Try to execute SQL to get connection pool information
            // Note: This is database-specific and may need adjustments based on actual implementation
            
            // TODO: Implement database-specific connection pool queries
            // For example, if using HikariCP:
            // SELECT pool_name, active_connections, idle_connections, total_connections
            // FROM information_schema.hikaricp_pool_stats;
            
            // For now, add placeholder info
            poolInfo.put("poolType", determineConnectionPoolType());
            poolInfo.put("note", "Detailed pool stats requires database-specific implementation");
            
            // FIXME: Implement actual connection pool metrics retrieval
            // This should be replaced with actual metrics from the connection pool
            
            return poolInfo;
        } catch (Exception e) {
            logger.warn("Failed to retrieve connection pool info", e);
            
            poolInfo.put("error", "Failed to retrieve connection pool info: " + e.getMessage());
            return poolInfo;
        }
    }
    
    /**
     * Attempts to determine the connection pool implementation
     * 
     * @return Name of connection pool or "Unknown"
     */
    private String determineConnectionPoolType() {
        // Check class names to determine connection pool type
        try {
            String dataSourceClassName = dataSource.getClass().getName().toLowerCase();
            
            if (dataSourceClassName.contains("hikari")) {
                return "HikariCP";
            } else if (dataSourceClassName.contains("tomcat")) {
                return "Tomcat JDBC Pool";
            } else if (dataSourceClassName.contains("dbcp")) {
                return "Apache DBCP";
            } else if (dataSourceClassName.contains("c3p0")) {
                return "C3P0";
            } else {
                return dataSource.getClass().getSimpleName();
            }
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    /**
     * Reset cached health status to force a fresh check
     */
    public void resetCache() {
        this.cachedHealth = null;
        this.lastCheckedTimestamp = 0;
        logger.debug("Reset database health cache");
    }
}
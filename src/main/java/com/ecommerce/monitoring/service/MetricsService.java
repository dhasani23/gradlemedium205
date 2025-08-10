package com.ecommerce.monitoring.service;

import java.util.Map;

/**
 * Service interface for collecting, aggregating, and exposing application metrics.
 * Provides methods for retrieving performance, business, and system metrics.
 */
public interface MetricsService {
    
    /**
     * Collects and returns performance metrics like response times, throughput, etc.
     *
     * @return Map containing performance metric key-value pairs
     */
    Map<String, Object> collectPerformanceMetrics();
    
    /**
     * Collects and returns business metrics and KPIs like sales, user registrations, etc.
     *
     * @return Map containing business metric key-value pairs
     */
    Map<String, Object> collectBusinessMetrics();
    
    /**
     * Aggregates metrics over a specified time range.
     *
     * @param timeRange The time range to aggregate metrics for (e.g., "1h", "24h", "7d")
     * @return Map containing aggregated metric key-value pairs
     */
    Map<String, Object> aggregateMetrics(String timeRange);
    
    /**
     * Exports metrics in the specified format.
     *
     * @param format The format to export metrics in (e.g., "prometheus", "json")
     * @return String containing the formatted metrics
     */
    String exportMetrics(String format);
}
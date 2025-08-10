package com.ecommerce.monitoring.service.impl;

import com.ecommerce.monitoring.collector.BusinessMetricsCollector;
import com.ecommerce.monitoring.collector.PerformanceMetricsCollector;
import com.ecommerce.monitoring.service.MetricsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Service implementation responsible for collecting, aggregating, and exposing
 * various application metrics including performance, business, and system metrics.
 */
@Service
public class MetricsServiceImpl implements MetricsService {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;
    
    private final MeterRegistry meterRegistry;
    private final PerformanceMetricsCollector performanceCollector;
    private final BusinessMetricsCollector businessCollector;
    private final ObjectMapper objectMapper;
    
    /**
     * Constructs a new MetricsServiceImpl with required dependencies.
     * 
     * @param meterRegistry The Micrometer meter registry for metrics collection
     * @param performanceCollector Collector for performance metrics
     * @param businessCollector Collector for business metrics
     */
    @Autowired
    public MetricsServiceImpl(
            MeterRegistry meterRegistry,
            PerformanceMetricsCollector performanceCollector,
            BusinessMetricsCollector businessCollector) {
        this.meterRegistry = meterRegistry;
        this.performanceCollector = performanceCollector;
        this.businessCollector = businessCollector;
        this.objectMapper = new ObjectMapper(); // Create a new ObjectMapper instance
        
        logger.info("MetricsService initialized with collectors and registry");
    }
    
    @Override
    public Map<String, Object> collectPerformanceMetrics() {
        logger.debug("Collecting performance metrics");
        Map<String, Object> metrics = performanceCollector.collectMetrics();
        
        // Add timestamp to metrics
        metrics.put("timestamp", LocalDateTime.now().format(DATE_FORMATTER));
        
        return metrics;
    }
    
    @Override
    public Map<String, Object> collectBusinessMetrics() {
        logger.debug("Collecting business metrics");
        Map<String, Object> metrics = businessCollector.collectMetrics();
        
        // Add timestamp to metrics
        metrics.put("timestamp", LocalDateTime.now().format(DATE_FORMATTER));
        
        return metrics;
    }
    
    @Override
    public Map<String, Object> aggregateMetrics(String timeRange) {
        logger.debug("Aggregating metrics for time range: {}", timeRange);
        Map<String, Object> aggregatedMetrics = new HashMap<>();
        
        try {
            // Validate time range format
            validateTimeRange(timeRange);
            
            // Get metrics from collectors
            Map<String, Object> performanceMetrics = performanceCollector.collectMetrics();
            Map<String, Object> businessMetrics = businessCollector.collectMetricsInRange(timeRange);
            
            // Combine metrics with appropriate prefixes
            performanceMetrics.forEach((key, value) -> 
                aggregatedMetrics.put("performance." + key, value));
                
            businessMetrics.forEach((key, value) -> 
                aggregatedMetrics.put("business." + key, value));
                
            // Add aggregation metadata
            aggregatedMetrics.put("aggregation.timeRange", timeRange);
            aggregatedMetrics.put("aggregation.timestamp", LocalDateTime.now().format(DATE_FORMATTER));
            
            // TODO: Implement actual time-based aggregation using a time-series database
            aggregatedMetrics.put("aggregation.note", 
                "Future enhancement: Replace with actual time-series aggregation");
                
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid time range format: {}", timeRange, e);
            aggregatedMetrics.put("error", "Invalid time range format: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error aggregating metrics", e);
            aggregatedMetrics.put("error", "Failed to aggregate metrics: " + e.getMessage());
        }
        
        return aggregatedMetrics;
    }
    
    @Override
    public String exportMetrics(String format) {
        logger.debug("Exporting metrics in format: {}", format);
        
        try {
            // Get all metrics
            Map<String, Object> allMetrics = new HashMap<>();
            allMetrics.putAll(collectPerformanceMetrics());
            allMetrics.putAll(collectBusinessMetrics());
            
            // Format-specific export logic
            switch (format.toLowerCase()) {
                case "json":
                    return exportAsJson(allMetrics);
                case "prometheus":
                    return exportAsPrometheus(allMetrics);
                case "csv":
                    return exportAsCsv(allMetrics);
                default:
                    throw new IllegalArgumentException("Unsupported format: " + format);
            }
        } catch (Exception e) {
            logger.error("Error exporting metrics in format: {}", format, e);
            return "Error exporting metrics: " + e.getMessage();
        }
    }
    
    /**
     * Validates that the time range is in the expected format.
     * 
     * @param timeRange The time range to validate
     * @throws IllegalArgumentException if the time range format is invalid
     */
    private void validateTimeRange(String timeRange) {
        // Simple validation for common time range formats: 1h, 24h, 7d, 30d, etc.
        if (!timeRange.matches("\\d+[hHdDwWmM]")) {
            throw new IllegalArgumentException(
                "Time range must be in format <number><unit> where unit is h (hours), " +
                "d (days), w (weeks), or m (months). Examples: 1h, 24h, 7d, 1w, 1m");
        }
    }
    
    /**
     * Exports metrics in JSON format.
     * 
     * @param metrics The metrics to export
     * @return JSON string representation of the metrics
     */
    private String exportAsJson(Map<String, Object> metrics) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(metrics);
        } catch (Exception e) {
            logger.error("Error serializing metrics to JSON", e);
            throw new RuntimeException("Failed to serialize metrics to JSON", e);
        }
    }
    
    /**
     * Exports metrics in Prometheus format.
     * 
     * @param metrics The metrics to export
     * @return Prometheus text format representation of the metrics
     */
    private String exportAsPrometheus(Map<String, Object> metrics) {
        StringBuilder sb = new StringBuilder();
        
        metrics.forEach((key, value) -> {
            if (value instanceof Number) {
                // Replace dots with underscores for Prometheus compatibility
                String promKey = key.replace(".", "_");
                sb.append(promKey).append(" ").append(value).append("\n");
            }
            // Skip non-numeric values as Prometheus only supports numeric metrics
        });
        
        // Add timestamp info as a special metric
        sb.append("metrics_export_timestamp_seconds ")
          .append(System.currentTimeMillis() / 1000.0)
          .append("\n");
          
        return sb.toString();
    }
    
    /**
     * Exports metrics in CSV format.
     * 
     * @param metrics The metrics to export
     * @return CSV representation of the metrics
     */
    private String exportAsCsv(Map<String, Object> metrics) {
        StringBuilder sb = new StringBuilder();
        
        // Add header
        sb.append("metric_name,metric_value\n");
        
        // Add each metric as a row
        metrics.forEach((key, value) -> 
            sb.append(escapeCsv(key)).append(",").append(escapeCsv(value.toString())).append("\n"));
            
        return sb.toString();
    }
    
    /**
     * Escapes a value for CSV output.
     * 
     * @param value The value to escape
     * @return The escaped value
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        
        // If the value contains a comma, quote, or newline, wrap it in quotes and escape any quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        
        return value;
    }
    
    /**
     * For backwards compatibility with existing code that may expect
     * these method names from the previous interface.
     */
    
    public Map<String, Object> getPerformanceMetrics() {
        return collectPerformanceMetrics();
    }
    
    public Map<String, Object> getBusinessMetrics() {
        return collectBusinessMetrics();
    }
    
    public Map<String, Object> getSystemMetrics() {
        // For backward compatibility
        Map<String, Object> metrics = new HashMap<>();
        
        // Add JVM metrics from MeterRegistry
        meterRegistry.find("jvm.memory.used").gauges()
            .forEach(gauge -> metrics.put("jvm.memory.used", gauge.value()));
            
        meterRegistry.find("jvm.memory.max").gauges()
            .forEach(gauge -> metrics.put("jvm.memory.max", gauge.value()));
            
        meterRegistry.find("system.cpu.usage").gauges()
            .forEach(gauge -> metrics.put("system.cpu.usage", gauge.value() * 100 + "%"));
            
        // Add system load from Runtime
        metrics.put("system.load.average", 
            String.format("%.2f", ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage()));
            
        metrics.put("jvm.threads.active", 
            String.valueOf(Thread.activeCount()));
            
        return metrics;
    }
    
    public String resetMetrics() {
        // Reset functionality would need to be implemented in the collectors
        logger.info("Reset metrics requested - not implemented");
        return "Reset metrics operation is not supported in this implementation.";
    }
}
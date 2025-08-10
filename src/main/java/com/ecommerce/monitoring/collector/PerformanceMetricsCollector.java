package com.ecommerce.monitoring.collector;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Service responsible for collecting and managing performance metrics.
 * Captures response times, request counts, error rates, and other performance indicators.
 * Provides methods to record metrics and generate performance reports.
 */
@Service
public class PerformanceMetricsCollector {

    private final MeterRegistry meterRegistry;
    private final Counter requestCounter;
    private final Timer responseTimeTimer;
    
    // Track endpoint-specific metrics
    private final Map<String, Counter> endpointCounters = new ConcurrentHashMap<>();
    private final Map<String, Timer> endpointTimers = new ConcurrentHashMap<>();
    private final Map<String, Counter> errorCounters = new ConcurrentHashMap<>();
    
    /**
     * Creates a new performance metrics collector with the specified meter registry.
     *
     * @param meterRegistry The registry used to create and manage metrics
     */
    @Autowired
    public PerformanceMetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialize global metrics
        this.requestCounter = Counter.builder("app.requests.total")
                .description("Total number of requests processed")
                .register(meterRegistry);
                
        this.responseTimeTimer = Timer.builder("app.requests.duration")
                .description("Request processing time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .publishPercentileHistogram()
                .register(meterRegistry);
    }
    
    /**
     * Records a request to the specified endpoint and its response time.
     * Updates both global and endpoint-specific metrics.
     *
     * @param endpoint The API endpoint that was accessed
     * @param responseTime The response time in milliseconds
     */
    public void recordRequest(String endpoint, long responseTime) {
        // Increment global request counter
        requestCounter.increment();
        
        // Record global response time
        responseTimeTimer.record(responseTime, TimeUnit.MILLISECONDS);
        
        // Get or create endpoint-specific counter
        Counter endpointCounter = endpointCounters.computeIfAbsent(endpoint, key ->
                Counter.builder("app.requests.endpoint")
                       .tag("endpoint", key)
                       .description("Request count for endpoint")
                       .register(meterRegistry));
        endpointCounter.increment();
        
        // Get or create endpoint-specific timer
        Timer endpointTimer = endpointTimers.computeIfAbsent(endpoint, key ->
                Timer.builder("app.requests.endpoint.duration")
                     .tag("endpoint", key)
                     .description("Request duration for endpoint")
                     .publishPercentiles(0.5, 0.95, 0.99)
                     .register(meterRegistry));
        endpointTimer.record(responseTime, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Records an error occurrence for a specific endpoint and error type.
     * Tracks both endpoint-specific and error-type-specific counts.
     *
     * @param endpoint The API endpoint where the error occurred
     * @param errorType The type/classification of the error
     */
    public void recordError(String endpoint, String errorType) {
        // Create a composite key for the endpoint and error type
        String errorKey = endpoint + ":" + errorType;
        
        // Get or create error counter for this combination
        Counter errorCounter = errorCounters.computeIfAbsent(errorKey, key ->
                Counter.builder("app.errors")
                       .tag("endpoint", endpoint)
                       .tag("type", errorType)
                       .description("Error count by endpoint and type")
                       .register(meterRegistry));
        errorCounter.increment();
    }
    
    /**
     * Generates a comprehensive performance report with metrics such as
     * total requests, average response time, error rates, and endpoint-specific statistics.
     *
     * @return A map containing various performance metrics
     */
    public Map<String, Object> getPerformanceReport() {
        Map<String, Object> report = new HashMap<>();
        
        // Add global metrics
        report.put("totalRequests", requestCounter.count());
        
        // Calculate global metrics
        Map<String, Object> timing = new HashMap<>();
        timing.put("mean", responseTimeTimer.mean(TimeUnit.MILLISECONDS));
        timing.put("max", responseTimeTimer.max(TimeUnit.MILLISECONDS));
        timing.put("p50", responseTimeTimer.percentile(0.5, TimeUnit.MILLISECONDS));
        timing.put("p95", responseTimeTimer.percentile(0.95, TimeUnit.MILLISECONDS));
        timing.put("p99", responseTimeTimer.percentile(0.99, TimeUnit.MILLISECONDS));
        report.put("responseTime", timing);
        
        // Add endpoint-specific metrics
        Map<String, Object> endpointStats = new HashMap<>();
        
        endpointCounters.forEach((endpoint, counter) -> {
            Map<String, Object> endpointData = new HashMap<>();
            endpointData.put("requests", counter.count());
            
            // Add timing data if available
            Timer timer = endpointTimers.get(endpoint);
            if (timer != null) {
                Map<String, Object> endpointTiming = new HashMap<>();
                endpointTiming.put("mean", timer.mean(TimeUnit.MILLISECONDS));
                endpointTiming.put("max", timer.max(TimeUnit.MILLISECONDS));
                endpointTiming.put("p95", timer.percentile(0.95, TimeUnit.MILLISECONDS));
                endpointData.put("timing", endpointTiming);
            }
            
            // Count errors for this endpoint
            long errorCount = errorCounters.keySet().stream()
                    .filter(key -> key.startsWith(endpoint + ":"))
                    .mapToLong(key -> errorCounters.get(key).count())
                    .sum();
            endpointData.put("errors", errorCount);
            
            // Calculate error rate
            double requestCount = counter.count();
            double errorRate = requestCount > 0 ? (errorCount / requestCount) * 100.0 : 0.0;
            endpointData.put("errorRate", errorRate);
            
            endpointStats.put(endpoint, endpointData);
        });
        
        report.put("endpoints", endpointStats);
        
        // Add error metrics by type
        Map<String, Long> errorsByType = new HashMap<>();
        Map<String, Map<String, Long>> errorsByEndpoint = new HashMap<>();
        
        errorCounters.forEach((key, counter) -> {
            String[] parts = key.split(":", 2);
            if (parts.length == 2) {
                String endpoint = parts[0];
                String type = parts[1];
                
                // Count by error type
                errorsByType.merge(type, (long) counter.count(), Long::sum);
                
                // Count by endpoint and error type
                errorsByEndpoint.computeIfAbsent(endpoint, k -> new HashMap<>())
                         .put(type, (long) counter.count());
            }
        });
        
        report.put("errorsByType", errorsByType);
        report.put("errorsByEndpoint", errorsByEndpoint);
        
        // TODO: Add throughput calculation (requests per minute/second)
        // FIXME: Percentile calculations may have performance impact under high load
        
        return report;
    }
}
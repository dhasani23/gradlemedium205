package com.ecommerce.monitoring.collector;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Collector for business metrics such as order volumes, user registrations, and revenue tracking.
 * This service integrates with Micrometer to expose business KPIs through Prometheus or other
 * monitoring systems.
 */
@Service
public class BusinessMetricsCollector {
    
    private final MeterRegistry meterRegistry;
    private final Counter orderCounter;
    private final AtomicReference<Number> revenueValue = new AtomicReference<>(0.0);
    private final AtomicInteger userRegistrationsCount = new AtomicInteger(0);
    private final Counter userRegistrationsCounter;
    private final Map<String, Counter> productCategoryCounters = new HashMap<>();
    
    // Gauge reference needs to be stored to prevent garbage collection
    private final Gauge revenueGauge;
    
    /**
     * Creates a new BusinessMetricsCollector with the specified meter registry.
     * Initializes all required metrics.
     * 
     * @param meterRegistry The Micrometer registry for business metrics
     */
    @Autowired
    public BusinessMetricsCollector(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialize order counter
        this.orderCounter = Counter.builder("business.orders.total")
                .description("Total number of orders processed")
                .register(meterRegistry);
        
        // Initialize user registrations counter
        this.userRegistrationsCounter = Counter.builder("business.users.registrations")
                .description("Total number of user registrations")
                .register(meterRegistry);
        
        // Initialize revenue gauge
        this.revenueGauge = Gauge.builder("business.revenue.total", revenueValue, AtomicReference::get)
                .description("Total revenue tracked")
                .baseUnit("USD")
                .register(meterRegistry);
    }
    
    /**
     * Records a new order and its value.
     * Increments the order counter and updates the revenue.
     * 
     * @param orderValue The monetary value of the order
     */
    public void recordOrder(BigDecimal orderValue) {
        if (orderValue == null) {
            // FIXME: Consider logging a warning for null order values
            return;
        }
        
        // Increment order counter
        orderCounter.increment();
        
        // Update revenue
        updateRevenue(orderValue);
        
        // TODO: Add additional metrics like average order value
    }
    
    /**
     * Records a new user registration.
     * Increments the user registrations counter.
     */
    public void recordUserRegistration() {
        userRegistrationsCounter.increment();
        userRegistrationsCount.incrementAndGet();
    }
    
    /**
     * Updates the total revenue metric with the given amount.
     * 
     * @param amount The amount to add to the revenue
     */
    public void updateRevenue(BigDecimal amount) {
        if (amount == null) {
            return;
        }
        
        // Update the atomic reference with the new value
        revenueValue.updateAndGet(current -> {
            double currentValue = current.doubleValue();
            return currentValue + amount.doubleValue();
        });
    }
    
    /**
     * Generates a comprehensive business metrics report.
     * 
     * @return A map containing all business metrics and their values
     */
    public Map<String, Object> getBusinessReport() {
        Map<String, Object> report = new HashMap<>();
        
        // Add order metrics
        report.put("totalOrders", orderCounter.count());
        
        // Add revenue metrics
        report.put("totalRevenue", revenueValue.get());
        
        // Add user metrics
        report.put("userRegistrations", userRegistrationsCount.get());
        
        // TODO: Add conversion rates, retention metrics, etc.
        
        // Add additional business KPIs
        if (orderCounter.count() > 0 && userRegistrationsCount.get() > 0) {
            double conversionRate = (orderCounter.count() / userRegistrationsCount.get()) * 100.0;
            report.put("estimatedConversionRate", conversionRate);
        }
        
        return report;
    }
    
    /**
     * Records a product category sale for more detailed analytics.
     * Creates new counters for categories dynamically as needed.
     * 
     * @param category The product category
     */
    public void recordProductCategorySale(String category) {
        if (category == null || category.isEmpty()) {
            return;
        }
        
        // Get or create counter for this category
        Counter counter = productCategoryCounters.computeIfAbsent(category, 
            cat -> Counter.builder("business.products.category")
                .tag("category", cat)
                .description("Sales by product category")
                .register(meterRegistry));
                
        counter.increment();
    }
    
    /**
     * Resets volatile metrics that don't need to persist across application restarts.
     * Note: Does not reset the Micrometer counters which are persistent.
     */
    public void resetVolatileMetrics() {
        // Reset atomic values
        userRegistrationsCount.set(0);
        
        // FIXME: Consider whether resetting revenue is appropriate
        // revenueValue.set(0.0);
    }
}
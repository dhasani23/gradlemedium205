package com.ecommerce.monitoring.aspect;

import com.ecommerce.monitoring.service.impl.MetricsServiceImpl;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;

/**
 * Aspect for automatically capturing metrics from controller methods.
 * This class uses Spring AOP to intercept controller method calls and record
 * performance metrics like response time and request counts.
 */
@Aspect
@Component
public class MetricsAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsAspect.class);
    
    private final MetricsServiceImpl metricsService;
    
    @Autowired
    public MetricsAspect(MetricsServiceImpl metricsService) {
        this.metricsService = metricsService;
    }
    
    /**
     * Pointcut that matches all REST controllers in the application
     */
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void restControllerPointcut() {
        // Pointcut definition
    }
    
    /**
     * Pointcut that matches all public methods in REST controllers
     */
    @Pointcut("execution(public * *(..))")
    public void publicMethodPointcut() {
        // Pointcut definition
    }
    
    /**
     * Pointcut that excludes the metrics controller itself to avoid recursion
     */
    @Pointcut("!within(com.ecommerce.monitoring.MetricsController)")
    public void notMetricsController() {
        // Pointcut definition
    }
    
    /**
     * Around advice that measures execution time and records metrics for all
     * REST controller public methods except those in the metrics controller
     */
    @Around("restControllerPointcut() && publicMethodPointcut() && notMetricsController()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        // Get the HTTP request if available
        HttpServletRequest request = null;
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                request = attributes.getRequest();
            }
        } catch (Exception e) {
            logger.warn("Could not get request attributes", e);
        }
        
        // Get method signature for metrics
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        // Increment total request count
        metricsService.incrementPerformanceMetric("http.requests.total", 1);
        
        // If we have request info, record endpoint-specific metrics
        if (request != null) {
            String endpoint = request.getMethod() + " " + request.getRequestURI();
            metricsService.incrementPerformanceMetric("endpoint." + endpoint.replaceAll("[^a-zA-Z0-9.]", "_"), 1);
        }
        
        // Track active requests
        metricsService.incrementPerformanceMetric("http.requests.active", 1);
        
        long startTime = System.currentTimeMillis();
        Object result;
        
        try {
            // Execute the actual method
            result = joinPoint.proceed();
            
            // Record execution time
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Update average response time using a simple rolling average
            // This is a simplified approach, a more sophisticated calculation could be implemented
            long currentAvg = metricsService.getPerformanceMetrics().getOrDefault("http.response.time.avg.ms", 0L) instanceof Long ?
                    (Long) metricsService.getPerformanceMetrics().getOrDefault("http.response.time.avg.ms", 0L) : 0L;
            
            long currentCount = metricsService.getPerformanceMetrics().getOrDefault("http.requests.total", 0L) instanceof Long ?
                    (Long) metricsService.getPerformanceMetrics().getOrDefault("http.requests.total", 0L) : 0L;
            
            // Simple moving average calculation
            if (currentCount > 0) {
                long newAvg = ((currentAvg * (currentCount - 1)) + executionTime) / currentCount;
                metricsService.incrementPerformanceMetric("http.response.time.avg.ms", newAvg - currentAvg);
            } else {
                metricsService.incrementPerformanceMetric("http.response.time.avg.ms", executionTime);
            }
            
            // Record method-specific metrics
            String metricKey = "method." + className + "." + methodName + ".time.ms";
            metricsService.incrementPerformanceMetric(metricKey, executionTime);
            
            // For very slow methods, log them specifically
            if (executionTime > 1000) { // More than 1 second
                logger.warn("Slow method execution: {}:{} took {} ms with args: {}", 
                        className, methodName, executionTime, Arrays.toString(joinPoint.getArgs()));
                metricsService.incrementPerformanceMetric("http.slow.requests", 1);
            }
            
            return result;
            
        } catch (Exception e) {
            // Record error metrics
            metricsService.incrementPerformanceMetric("http.errors.count", 1);
            
            // Record specific error type metrics
            String errorType = e.getClass().getSimpleName();
            metricsService.incrementPerformanceMetric("errors." + errorType, 1);
            
            throw e;
        } finally {
            // Decrement active requests
            metricsService.incrementPerformanceMetric("http.requests.active", -1);
        }
    }
}
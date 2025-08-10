package com.ecommerce.monitoring.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Configuration class for the monitoring module.
 * Enables component scanning and aspect-oriented programming features
 * needed for the metrics collection functionality.
 */
@Configuration
@EnableAspectJAutoProxy
@ComponentScan("com.ecommerce.monitoring")
public class MetricsConfig {
    // Configuration is handled via annotations
    // Additional beans can be defined here if needed
}
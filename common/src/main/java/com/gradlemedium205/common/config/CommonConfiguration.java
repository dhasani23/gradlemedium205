package com.gradlemedium205.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import javax.validation.Validator;
import java.time.format.DateTimeFormatter;

/**
 * Spring configuration class providing common beans and configuration for shared components
 * including JSON serialization, validation, task execution, and date formatting.
 * 
 * This configuration is shared across all modules and provides consistent behavior
 * for common operations such as JSON serialization/deserialization, bean validation,
 * asynchronous processing, and date/time formatting.
 */
@Configuration
public class CommonConfiguration {
    
    /**
     * Creates and configures Jackson ObjectMapper bean for JSON operations.
     * 
     * The ObjectMapper is configured with:
     * - JavaTimeModule for proper handling of Java 8 date/time types
     * - Disabled serialization of dates as timestamps (uses ISO-8601 format instead)
     * - Default pretty printing disabled for production use
     * 
     * @return configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Register JavaTimeModule for proper handling of Java 8 date/time classes
        objectMapper.registerModule(new JavaTimeModule());
        
        // Disable serialization of dates as timestamps (use ISO-8601 format instead)
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // FIXME: Consider enabling other features like FAIL_ON_UNKNOWN_PROPERTIES based on requirements
        
        return objectMapper;
    }
    
    /**
     * Creates JSR-303 Validator bean for validation operations.
     * 
     * This validator can be used to validate beans based on JSR-303 validation annotations
     * like @NotNull, @Size, @Min, etc.
     * 
     * @return configured Validator instance
     */
    @Bean
    public Validator validator() {
        return new LocalValidatorFactoryBean();
    }
    
    /**
     * Creates TaskExecutor bean for asynchronous operations.
     * 
     * The task executor is configured with:
     * - Core pool size of 5 threads
     * - Max pool size of 10 threads
     * - Queue capacity of 25 tasks
     * - Thread name prefix for easy identification in logs
     * 
     * @return configured TaskExecutor instance
     */
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("app-async-");
        
        // TODO: Configure rejection policy based on application requirements
        
        return executor;
    }
    
    /**
     * Creates DateTimeFormatter bean for consistent date formatting.
     * 
     * This formatter uses ISO-8601 format (yyyy-MM-dd'T'HH:mm:ss.SSSXXX) which is
     * the standard for API communication and storage.
     * 
     * @return configured DateTimeFormatter instance
     */
    @Bean
    public DateTimeFormatter dateTimeFormatter() {
        // Using ISO_OFFSET_DATE_TIME format (yyyy-MM-dd'T'HH:mm:ss.SSSXXX)
        return DateTimeFormatter.ISO_OFFSET_DATE_TIME;
        
        // TODO: If custom date format is needed, replace with DateTimeFormatter.ofPattern("custom-pattern")
    }
}
package com.ecommerce.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurerSupport;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.CacheOperationInvocationContext;
import org.springframework.cache.interceptor.CacheResolver;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.cache.interceptor.SimpleCacheResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Configuration for application-wide caching strategies and cache management.
 * This class provides centralized cache configuration and customization.
 */
@Configuration
@EnableCaching
public class CachingConfig extends CachingConfigurerSupport {

    // Predefined cache names used throughout the application
    private static final String PRODUCT_CACHE = "products";
    private static final String USER_CACHE = "users";
    private static final String ORDER_CACHE = "orders";
    private static final String CATEGORY_CACHE = "categories";
    
    /**
     * Configures cache manager for the application.
     * Currently using simple in-memory caching with ConcurrentMapCacheManager,
     * but can be replaced with more robust solutions like Caffeine, EhCache, or Redis.
     *
     * @return configured CacheManager instance
     */
    @Bean
    @Override
    public CacheManager cacheManager() {
        // Create cache manager with predefined caches
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        cacheManager.setCacheNames(Arrays.asList(
            PRODUCT_CACHE, 
            USER_CACHE, 
            ORDER_CACHE, 
            CATEGORY_CACHE
        ));
        
        // TODO: Consider implementing more robust caching solution for production
        // such as Redis, Caffeine, or EhCache
        
        return cacheManager;
    }
    
    /**
     * Configures cache resolver for dynamic cache selection.
     * This resolver provides the ability to dynamically determine which cache to use
     * at runtime based on method context and arguments.
     *
     * @return configured CacheResolver instance
     */
    @Bean
    @Override
    public CacheResolver cacheResolver() {
        // Use the default cache resolver with our cache manager
        return new SimpleCacheResolver(cacheManager());
    }
    
    /**
     * Configures error handler for cache operations.
     * This handler determines how cache-related errors are processed.
     * Current implementation logs errors but allows execution to continue.
     *
     * @return configured CacheErrorHandler instance
     */
    @Bean
    @Override
    public CacheErrorHandler cacheErrorHandler() {
        // FIXME: Implement more robust error handling with fallback mechanisms
        // Current implementation uses default error handler which logs but doesn't recover
        return new SimpleCacheErrorHandler();
    }
    
    /**
     * Custom key generator for cache entries.
     * Creates cache keys based on class name, method name, and parameter values.
     *
     * @return custom KeyGenerator for cache keys
     */
    @Bean
    @Override
    public KeyGenerator keyGenerator() {
        return new KeyGenerator() {
            @Override
            public Object generate(Object target, Method method, Object... params) {
                StringBuilder sb = new StringBuilder();
                sb.append(target.getClass().getSimpleName());
                sb.append(".");
                sb.append(method.getName());
                
                if (params.length > 0) {
                    sb.append("#");
                    for (Object param : params) {
                        if (param != null) {
                            sb.append(param.toString());
                        } else {
                            sb.append("NULL");
                        }
                        sb.append("_");
                    }
                    // Remove the trailing underscore
                    if (sb.charAt(sb.length() - 1) == '_') {
                        sb.deleteCharAt(sb.length() - 1);
                    }
                }
                
                return sb.toString();
            }
        };
    }
    
    /**
     * Factory method that creates a specialized cache resolver for user data.
     * This demonstrates how to create context-specific cache resolvers.
     *
     * @return CacheResolver specifically for user-related caching
     */
    @Bean
    public CacheResolver userCacheResolver() {
        return new SimpleCacheResolver(cacheManager()) {
            @Override
            protected Collection<String> getCacheNames(CacheOperationInvocationContext<?> context) {
                // For methods containing "user" in their name, use the user cache
                if (context.getMethod().getName().toLowerCase().contains("user")) {
                    return Collections.singleton(USER_CACHE);
                }
                return super.getCacheNames(context);
            }
        };
    }
    
    /**
     * Factory method that creates a specialized cache resolver for product data.
     * 
     * @return CacheResolver specifically for product-related caching
     */
    @Bean
    public CacheResolver productCacheResolver() {
        return new SimpleCacheResolver(cacheManager()) {
            @Override
            protected Collection<String> getCacheNames(CacheOperationInvocationContext<?> context) {
                // For methods containing "product" in their name, use the product cache
                if (context.getMethod().getName().toLowerCase().contains("product")) {
                    return Collections.singleton(PRODUCT_CACHE);
                }
                return super.getCacheNames(context);
            }
        };
    }
}
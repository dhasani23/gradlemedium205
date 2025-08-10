package com.gradlemedium205.productcatalog.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gradlemedium205.productcatalog.mapper.CategoryMapper;
import com.gradlemedium205.productcatalog.mapper.InventoryMapper;
import com.gradlemedium205.productcatalog.mapper.PriceMapper;
import com.gradlemedium205.productcatalog.mapper.ProductMapper;
import com.gradlemedium205.productcatalog.util.ProductUtils;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration class for ProductCatalog module settings and bean definitions.
 * This class defines beans required by the Product Catalog module including mappers,
 * utilities, and common dependencies like RestTemplate and ObjectMapper.
 */
@Configuration
public class ProductCatalogConfig {

    /**
     * Creates a ProductMapper bean for mapping between Product entities and DTOs.
     *
     * @return a new ProductMapper instance
     */
    @Bean
    public ProductMapper productMapper() {
        return new ProductMapper();
    }

    /**
     * Creates a CategoryMapper bean for mapping between Category entities and DTOs.
     *
     * @return a new CategoryMapper instance
     */
    @Bean
    public CategoryMapper categoryMapper() {
        return new CategoryMapper();
    }

    /**
     * Creates an InventoryMapper bean for mapping between Inventory entities and DTOs.
     *
     * @return a new InventoryMapper instance
     */
    @Bean
    public InventoryMapper inventoryMapper() {
        return new InventoryMapper();
    }

    /**
     * Creates a PriceMapper bean for mapping between Price entities and DTOs.
     *
     * @return a new PriceMapper instance
     */
    @Bean
    public PriceMapper priceMapper() {
        return new PriceMapper();
    }

    /**
     * Creates a ProductUtils bean for use across the module.
     * Note: This creates an instance despite ProductUtils being a utility class,
     * to allow for easier mocking in tests.
     *
     * @return a new ProductUtils instance
     * 
     * TODO: Consider refactoring to have an interface for ProductUtils to better support testing
     */
    @Bean
    public ProductUtils productUtils() {
        return new ProductUtils();
    }

    /**
     * Creates a RestTemplate bean configured with appropriate timeout settings
     * and message converters.
     *
     * @return a configured RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate(clientHttpRequestFactory());
        
        // Configure message converters
        List<HttpMessageConverter<?>> messageConverters = new ArrayList<>();
        MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();
        jsonConverter.setObjectMapper(objectMapper());
        messageConverters.add(jsonConverter);
        
        restTemplate.setMessageConverters(messageConverters);
        
        return restTemplate;
    }
    
    /**
     * Creates a ClientHttpRequestFactory with appropriate timeout settings.
     * 
     * @return configured ClientHttpRequestFactory
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        return factory;
    }

    /**
     * Creates an ObjectMapper bean configured with appropriate modules and settings
     * for handling date/time values and other serialization features.
     *
     * @return a configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // FIXME: Add more appropriate ObjectMapper configurations for handling 
        // specific serialization needs of the product catalog module
        
        return objectMapper;
    }
}
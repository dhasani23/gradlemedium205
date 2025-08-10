package com.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class for RestTemplate setup.
 * This provides a properly configured RestTemplate instance for use throughout the application.
 */
@Configuration
public class RestTemplateConfig {

    /**
     * Creates and configures a RestTemplate bean with appropriate timeouts and error handling.
     * 
     * @return a configured RestTemplate bean
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate(clientHttpRequestFactory());
    }

    /**
     * Creates a ClientHttpRequestFactory with proper timeout configurations
     * 
     * @return configured ClientHttpRequestFactory
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        
        // Setting timeouts for API gateway requests
        factory.setConnectTimeout(3000); // 3 seconds connection timeout
        factory.setReadTimeout(5000);    // 5 seconds read timeout
        
        return factory;
    }
}
package com.gradlemedium205.awsintegration.config;

import com.amazonaws.services.sns.AmazonSNS;
import com.gradlemedium205.awsintegration.service.SnsPublisher;
import com.gradlemedium205.awsintegration.service.impl.SnsPublisherImpl;

/**
 * Configuration class for SNS-specific beans.
 */
public class SnsConfiguration {

    private final AwsConfiguration awsConfiguration;

    /**
     * Constructor with AWS configuration.
     * 
     * @param awsConfiguration AWS configuration
     */
    public SnsConfiguration(AwsConfiguration awsConfiguration) {
        this.awsConfiguration = awsConfiguration;
    }

    /**
     * Creates an SNS client.
     * 
     * @return Amazon SNS client
     */
    public AmazonSNS snsClient() {
        return awsConfiguration.snsClient();
    }

    /**
     * Creates an SNS publisher.
     * 
     * @return SNS publisher implementation
     */
    public SnsPublisher snsPublisher() {
        return new SnsPublisherImpl(snsClient(), awsConfiguration.awsProperties());
    }
}
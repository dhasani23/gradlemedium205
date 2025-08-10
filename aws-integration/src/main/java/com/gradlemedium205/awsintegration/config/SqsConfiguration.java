package com.gradlemedium205.awsintegration.config;

import com.amazonaws.services.sqs.AmazonSQS;
import com.gradlemedium205.awsintegration.service.SqsConsumer;
import com.gradlemedium205.awsintegration.service.SqsProducer;
import com.gradlemedium205.awsintegration.service.impl.SqsConsumerImpl;
import com.gradlemedium205.awsintegration.service.impl.SqsProducerImpl;

/**
 * Configuration class for SQS-specific beans.
 */
public class SqsConfiguration {

    private final AwsConfiguration awsConfiguration;

    /**
     * Constructor with AWS configuration.
     * 
     * @param awsConfiguration AWS configuration
     */
    public SqsConfiguration(AwsConfiguration awsConfiguration) {
        this.awsConfiguration = awsConfiguration;
    }

    /**
     * Creates an SQS client.
     * 
     * @return Amazon SQS client
     */
    public AmazonSQS sqsClient() {
        return awsConfiguration.sqsClient();
    }

    /**
     * Creates an SQS producer.
     * 
     * @return SQS producer implementation
     */
    public SqsProducer sqsProducer() {
        return new SqsProducerImpl(sqsClient());
    }

    /**
     * Creates an SQS consumer.
     * 
     * @return SQS consumer implementation
     */
    public SqsConsumer sqsConsumer() {
        return new SqsConsumerImpl(sqsClient());
    }
}
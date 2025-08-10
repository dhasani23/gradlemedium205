package com.gradlemedium205.awsintegration.service.impl;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.*;
import com.gradlemedium205.awsintegration.config.AwsProperties;
import com.gradlemedium205.awsintegration.dto.NotificationDto;
import com.gradlemedium205.awsintegration.exception.SnsException;
import com.gradlemedium205.awsintegration.service.SnsPublisher;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Implementation of SNS publisher service for sending notifications and messages to SNS topics.
 */
public class SnsPublisherImpl implements SnsPublisher {

    private static final String ARN_PATTERN = "^arn:aws:sns:[a-z0-9-]+:[0-9]{12}:[a-zA-Z0-9-_]+$";
    private static final Pattern ARN_REGEX = Pattern.compile(ARN_PATTERN);
    
    private final AmazonSNS amazonSNS;
    private final AwsProperties awsProperties;
    
    /**
     * Constructor with SNS client and AWS properties.
     * 
     * @param amazonSNS      The Amazon SNS client
     * @param awsProperties  AWS configuration properties
     */
    public SnsPublisherImpl(AmazonSNS amazonSNS, AwsProperties awsProperties) {
        this.amazonSNS = amazonSNS;
        this.awsProperties = awsProperties;
        System.out.println("Initialized SNS Publisher with region: " + awsProperties.getRegion());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String publishMessage(String topicArn, String message) {
        System.out.println("Publishing message to topic ARN: " + topicArn);
        validateTopicArn(topicArn);
        
        try {
            PublishRequest publishRequest = new PublishRequest()
                .withTopicArn(topicArn)
                .withMessage(message);
            
            PublishResult result = amazonSNS.publish(publishRequest);
            System.out.println("Successfully published message to SNS topic: " + topicArn + ", Message ID: " + result.getMessageId());
            return result.getMessageId();
        } catch (Exception e) {
            handleSnsException(e, "publish message to topic " + topicArn);
            return null; // This line will never be reached as handleSnsException always throws an exception
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String publishNotification(NotificationDto notification) {
        if (notification == null || !notification.isValid()) {
            throw new SnsException("Invalid notification object");
        }
        
        System.out.println("Publishing notification with subject: " + notification.getSubject() + " to ARN: " + notification.getTargetArn());
        validateTopicArn(notification.getTargetArn());
        
        try {
            // Convert notification attributes to MessageAttributeValue objects
            Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
            if (notification.getMessageAttributes() != null) {
                for (Map.Entry<String, String> entry : notification.getMessageAttributes().entrySet()) {
                    messageAttributes.put(entry.getKey(), 
                            new MessageAttributeValue()
                                .withDataType("String")
                                .withStringValue(entry.getValue()));
                }
            }
            
            // Add standard attributes
            messageAttributes.put("notificationId", 
                    new MessageAttributeValue()
                        .withDataType("String")
                        .withStringValue(notification.getId()));
            
            messageAttributes.put("timestamp", 
                    new MessageAttributeValue()
                        .withDataType("Number")
                        .withStringValue(notification.getTimestamp().toString()));
            
            PublishRequest publishRequest = new PublishRequest()
                .withTopicArn(notification.getTargetArn())
                .withSubject(notification.getSubject())
                .withMessage(notification.getMessage())
                .withMessageAttributes(messageAttributes);
            
            PublishResult result = amazonSNS.publish(publishRequest);
            System.out.println("Successfully published notification to SNS topic: " + notification.getTargetArn() + ", Message ID: " + result.getMessageId());
            return result.getMessageId();
        } catch (Exception e) {
            handleSnsException(e, "publish notification to topic " + notification.getTargetArn());
            return null; // This line will never be reached as handleSnsException always throws an exception
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String publishMessageWithAttributes(String topicArn, String message, 
            Map<String, MessageAttributeValue> messageAttributes) {
        System.out.println("Publishing message with attributes to topic ARN: " + topicArn);
        validateTopicArn(topicArn);
        
        if (messageAttributes == null || messageAttributes.isEmpty()) {
            System.out.println("No message attributes provided, falling back to standard publish");
            return publishMessage(topicArn, message);
        }
        
        try {
            PublishRequest publishRequest = new PublishRequest()
                .withTopicArn(topicArn)
                .withMessage(message)
                .withMessageAttributes(messageAttributes);
            
            PublishResult result = amazonSNS.publish(publishRequest);
            System.out.println("Successfully published message with attributes to SNS topic: " + topicArn + ", Message ID: " + result.getMessageId());
            return result.getMessageId();
        } catch (Exception e) {
            handleSnsException(e, "publish message with attributes to topic " + topicArn);
            return null; // This line will never be reached as handleSnsException always throws an exception
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String publishToEndpoint(String endpointArn, String message) {
        System.out.println("Publishing message to endpoint ARN: " + endpointArn);
        // Endpoint ARNs have a different format than topic ARNs, but we still validate it's not empty
        if (endpointArn == null || endpointArn.isEmpty()) {
            throw new SnsException("Endpoint ARN cannot be null or empty");
        }
        
        try {
            PublishRequest publishRequest = new PublishRequest()
                .withTargetArn(endpointArn)
                .withMessage(message);
            
            PublishResult result = amazonSNS.publish(publishRequest);
            System.out.println("Successfully published message to SNS endpoint: " + endpointArn + ", Message ID: " + result.getMessageId());
            return result.getMessageId();
        } catch (Exception e) {
            handleSnsException(e, "publish message to endpoint " + endpointArn);
            return null; // This line will never be reached as handleSnsException always throws an exception
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String createTopic(String topicName) {
        if (topicName == null || topicName.isEmpty()) {
            throw new SnsException("Topic name cannot be null or empty");
        }
        
        System.out.println("Creating SNS topic: " + topicName);
        try {
            CreateTopicRequest createTopicRequest = new CreateTopicRequest(topicName);
            CreateTopicResult result = amazonSNS.createTopic(createTopicRequest);
            
            String topicArn = result.getTopicArn();
            System.out.println("Successfully created SNS topic: " + topicName + ", ARN: " + topicArn);
            return topicArn;
        } catch (Exception e) {
            handleSnsException(e, "create topic " + topicName);
            return null; // This line will never be reached as handleSnsException always throws an exception
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteTopic(String topicArn) {
        System.out.println("Deleting SNS topic with ARN: " + topicArn);
        validateTopicArn(topicArn);
        
        try {
            DeleteTopicRequest deleteTopicRequest = new DeleteTopicRequest(topicArn);
            amazonSNS.deleteTopic(deleteTopicRequest);
            System.out.println("Successfully deleted SNS topic: " + topicArn);
        } catch (Exception e) {
            handleSnsException(e, "delete topic " + topicArn);
        }
    }

    /**
     * Validate SNS topic ARN format.
     * 
     * @param topicArn The ARN to validate
     * @throws SnsException If the ARN is invalid
     */
    protected void validateTopicArn(String topicArn) {
        if (topicArn == null || topicArn.isEmpty()) {
            throw new SnsException("Topic ARN cannot be null or empty");
        }
        
        // Simple validation of ARN format
        if (!ARN_REGEX.matcher(topicArn).matches()) {
            throw new SnsException("Invalid SNS topic ARN format: " + topicArn);
        }
    }

    /**
     * Handle SNS specific exceptions and convert to SnsException.
     * 
     * @param e         The exception to handle
     * @param operation Description of the operation that failed
     * @throws SnsException Always thrown after logging the error
     */
    protected void handleSnsException(Exception e, String operation) {
        System.err.println("SNS operation failed: " + operation + ": " + e.getMessage());
        
        if (e instanceof AmazonServiceException) {
            AmazonServiceException ase = (AmazonServiceException) e;
            throw new SnsException(
                    "Failed to " + operation + ": " + ase.getErrorMessage(),
                    null,  // We don't have topic ARN in this context
                    ase.getErrorCode(),
                    e
            );
        } else if (e instanceof SnsException) {
            throw (SnsException) e;
        } else {
            throw new SnsException("Failed to " + operation + ": " + e.getMessage(), null, e);
        }
    }
}
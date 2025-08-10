package com.gradlemedium205.awsintegration.service;

import com.amazonaws.services.sns.model.MessageAttributeValue;
import com.gradlemedium205.awsintegration.dto.NotificationDto;

import java.util.Map;

/**
 * SNS message publisher service interface defining methods for publishing notifications 
 * to AWS Simple Notification Service (SNS) topics and endpoints.
 * 
 * This interface provides methods for:
 * - Publishing simple messages to SNS topics
 * - Publishing structured notifications using NotificationDto
 * - Publishing messages with custom attributes
 * - Publishing to specific endpoints
 * - Creating and managing SNS topics
 *
 * @author gradlemedium205
 */
public interface SnsPublisher {

    /**
     * Publish a simple message to an SNS topic.
     *
     * @param topicArn The ARN of the SNS topic to publish to
     * @param message The message content to publish
     * @return The message ID assigned by SNS upon successful publishing
     * @throws com.gradlemedium205.awsintegration.exception.SnsException If there's an issue with publishing the message
     */
    String publishMessage(String topicArn, String message);
    
    /**
     * Publish a notification using a NotificationDto object.
     * The NotificationDto contains the target ARN, subject, message and optional attributes.
     *
     * @param notification The notification object containing all required information
     * @return The message ID assigned by SNS upon successful publishing
     * @throws com.gradlemedium205.awsintegration.exception.SnsException If there's an issue with publishing the notification
     */
    String publishNotification(NotificationDto notification);
    
    /**
     * Publish message with custom attributes to SNS topic.
     * Message attributes provide additional information about the message
     * such as timestamp, message type, or any custom metadata.
     *
     * @param topicArn The ARN of the SNS topic to publish to
     * @param message The message content to publish
     * @param messageAttributes Map of attribute name to MessageAttributeValue pairs
     * @return The message ID assigned by SNS upon successful publishing
     * @throws com.gradlemedium205.awsintegration.exception.SnsException If there's an issue with publishing the message
     */
    String publishMessageWithAttributes(String topicArn, String message, Map<String, MessageAttributeValue> messageAttributes);
    
    /**
     * Publish message to a specific SNS endpoint.
     * This is typically used for direct delivery to specific subscribers
     * such as mobile devices, email addresses, or SMS numbers.
     *
     * @param endpointArn The ARN of the specific endpoint to publish to
     * @param message The message content to publish
     * @return The message ID assigned by SNS upon successful publishing
     * @throws com.gradlemedium205.awsintegration.exception.SnsException If there's an issue with publishing the message
     */
    String publishToEndpoint(String endpointArn, String message);
    
    /**
     * Create a new SNS topic with the given name.
     *
     * @param topicName The name of the topic to create
     * @return The ARN of the newly created topic
     * @throws com.gradlemedium205.awsintegration.exception.SnsException If there's an issue with creating the topic
     */
    String createTopic(String topicName);
    
    /**
     * Delete an SNS topic.
     *
     * @param topicArn The ARN of the topic to delete
     * @throws com.gradlemedium205.awsintegration.exception.SnsException If there's an issue with deleting the topic
     */
    void deleteTopic(String topicArn);
    
    // TODO: Add methods for subscribing endpoints to topics
    
    // TODO: Add methods for managing topic policies and permissions
    
    // FIXME: Consider adding batch publishing capabilities for optimizing throughput
}
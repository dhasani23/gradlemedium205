package com.gradlemedium205.awsintegration.service;

import com.amazonaws.services.sqs.model.MessageAttributeValue;
import com.gradlemedium205.awsintegration.dto.MessageDto;

import java.util.Map;

/**
 * SQS message producer service interface defining methods for sending messages to SQS queues.
 */
public interface SqsProducer {

    /**
     * Send a simple message to an SQS queue.
     * 
     * @param queueName The name of the SQS queue to send the message to
     * @param messageBody The content of the message to send
     * @return The message ID assigned by SQS upon successful delivery
     */
    String sendMessage(String queueName, String messageBody);
    
    /**
     * Send a message with a delay to an SQS queue.
     * 
     * @param queueName The name of the SQS queue to send the message to
     * @param messageBody The content of the message to send
     * @param delaySeconds Delay in seconds before the message becomes visible
     * @return The message ID assigned by SQS upon successful delivery
     */
    String sendMessage(String queueName, String messageBody, int delaySeconds);
    
    /**
     * Send a message with custom attributes to an SQS queue.
     * 
     * @param queueName The name of the SQS queue to send the message to
     * @param messageBody The content of the message to send
     * @param messageAttributes A map of attribute names to MessageAttributeValue objects
     * @return The message ID assigned by SQS upon successful delivery
     */
    String sendMessageWithAttributes(String queueName, String messageBody, Map<String, MessageAttributeValue> messageAttributes);
    
    /**
     * Send a message using MessageDto object to an SQS queue.
     * 
     * @param queueName The name of the SQS queue to send the message to
     * @param message The MessageDto containing message details
     * @return The message ID assigned by SQS upon successful delivery
     */
    String sendMessage(String queueName, MessageDto message);
    
    /**
     * Create a new SQS queue with the specified name.
     * 
     * @param queueName The name to assign to the new SQS queue
     * @return The URL of the newly created queue
     */
    String createQueue(String queueName);
    
    /**
     * Delete an existing SQS queue.
     * 
     * @param queueName The name of the SQS queue to delete
     */
    void deleteQueue(String queueName);
}
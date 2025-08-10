package com.gradlemedium205.awsintegration.service;

import com.gradlemedium205.awsintegration.dto.MessageDto;
import java.util.List;
import java.util.function.Consumer;

/**
 * SQS message consumer service interface defining methods for receiving
 * and processing messages from SQS queues.
 */
public interface SqsConsumer {
    
    /**
     * Receives messages from the specified SQS queue.
     *
     * @param queueName Name of the SQS queue to receive messages from
     * @param maxMessages Maximum number of messages to receive
     * @param waitTimeSeconds Maximum time to wait for messages
     * @return List of received messages as MessageDto objects
     */
    List<MessageDto> receiveMessages(String queueName, int maxMessages, int waitTimeSeconds);
    
    /**
     * Deletes a message from the SQS queue.
     *
     * @param message The message to delete
     */
    void deleteMessage(MessageDto message);
    
    /**
     * Changes the visibility timeout for a message in the SQS queue.
     *
     * @param message The message to change visibility for
     * @param visibilityTimeoutSeconds New visibility timeout in seconds
     */
    void changeMessageVisibility(MessageDto message, int visibilityTimeoutSeconds);
    
    /**
     * Consumes messages from a queue with a handler function, optionally deleting them after processing.
     * 
     * @param queueName Name of the queue to consume from
     * @param maxMessages Maximum number of messages to consume
     * @param waitTimeSeconds Maximum time to wait for messages
     * @param messageHandler Handler function to process each message
     * @param autoDelete Whether to automatically delete messages after processing
     */
    void consumeMessages(String queueName, int maxMessages, int waitTimeSeconds, 
                         Consumer<MessageDto> messageHandler, boolean autoDelete);
    
    /**
     * Purges all messages from an SQS queue.
     *
     * @param queueName Name of the SQS queue to purge
     */
    void purgeQueue(String queueName);
}
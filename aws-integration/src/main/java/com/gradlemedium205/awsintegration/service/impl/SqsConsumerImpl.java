package com.gradlemedium205.awsintegration.service.impl;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.*;
import com.gradlemedium205.awsintegration.dto.MessageDto;
import com.gradlemedium205.awsintegration.exception.SqsException;
import com.gradlemedium205.awsintegration.service.SqsConsumer;

import java.util.*;
import java.util.function.Consumer;

/**
 * Implementation of SQS consumer service for receiving messages from SQS queues.
 */
public class SqsConsumerImpl implements SqsConsumer {

    private final AmazonSQS amazonSQS;
    private final Map<String, String> queueUrlCache = new HashMap<>();

    /**
     * Constructor with SQS client.
     * 
     * @param amazonSQS The Amazon SQS client
     */
    public SqsConsumerImpl(AmazonSQS amazonSQS) {
        this.amazonSQS = amazonSQS;
        System.out.println("Initialized SQS Consumer");
    }

    @Override
    public List<MessageDto> receiveMessages(String queueName, int maxMessages, int waitTimeSeconds) {
        if (queueName == null || queueName.isEmpty()) {
            throw new SqsException("Queue name cannot be null or empty");
        }
        
        try {
            String queueUrl = getQueueUrl(queueName);
            
            ReceiveMessageRequest receiveMessageRequest = new ReceiveMessageRequest()
                .withQueueUrl(queueUrl)
                .withMaxNumberOfMessages(maxMessages)
                .withWaitTimeSeconds(waitTimeSeconds)
                .withAttributeNames(Collections.singletonList("All"))
                .withMessageAttributeNames(Collections.singletonList("All"));
                
            List<Message> messages = amazonSQS.receiveMessage(receiveMessageRequest).getMessages();
            System.out.println("Received " + messages.size() + " messages from queue: " + queueName);
            
            List<MessageDto> result = new ArrayList<>(messages.size());
            for (Message message : messages) {
                result.add(convertToMessageDto(message, queueUrl));
            }
            
            return result;
        } catch (Exception e) {
            throw new SqsException("Failed to receive messages from queue: " + queueName, e);
        }
    }

    @Override
    public void deleteMessage(MessageDto message) {
        if (message == null || message.getReceiptHandle() == null) {
            throw new SqsException("Message or receipt handle cannot be null");
        }
        
        try {
            DeleteMessageRequest deleteMessageRequest = new DeleteMessageRequest()
                .withQueueUrl(message.getQueueUrl())
                .withReceiptHandle(message.getReceiptHandle());
                
            amazonSQS.deleteMessage(deleteMessageRequest);
            System.out.println("Successfully deleted message: " + message.getMessageId() + " from queue");
        } catch (Exception e) {
            throw new SqsException("Failed to delete message: " + message.getMessageId(), e);
        }
    }

    @Override
    public void consumeMessages(String queueName, int maxMessages, int waitTimeSeconds, 
                                Consumer<MessageDto> messageHandler, boolean autoDelete) {
        if (messageHandler == null) {
            throw new SqsException("Message handler cannot be null");
        }
        
        List<MessageDto> messages = receiveMessages(queueName, maxMessages, waitTimeSeconds);
        
        for (MessageDto message : messages) {
            try {
                messageHandler.accept(message);
                
                if (autoDelete) {
                    deleteMessage(message);
                }
            } catch (Exception e) {
                System.err.println("Error processing message: " + message.getMessageId() + " - " + e.getMessage());
                // Allow processing to continue with other messages
            }
        }
    }

    @Override
    public void changeMessageVisibility(MessageDto message, int visibilityTimeoutSeconds) {
        if (message == null || message.getReceiptHandle() == null) {
            throw new SqsException("Message or receipt handle cannot be null");
        }
        
        if (visibilityTimeoutSeconds < 0 || visibilityTimeoutSeconds > 43200) {
            throw new SqsException("Visibility timeout must be between 0 and 43200 seconds (12 hours)");
        }
        
        try {
            ChangeMessageVisibilityRequest request = new ChangeMessageVisibilityRequest()
                .withQueueUrl(message.getQueueUrl())
                .withReceiptHandle(message.getReceiptHandle())
                .withVisibilityTimeout(visibilityTimeoutSeconds);
                
            amazonSQS.changeMessageVisibility(request);
            System.out.println("Changed visibility timeout to " + visibilityTimeoutSeconds + " seconds for message: " + message.getMessageId());
        } catch (Exception e) {
            throw new SqsException("Failed to change visibility for message: " + message.getMessageId(), e);
        }
    }
    
    @Override
    public void purgeQueue(String queueName) {
        if (queueName == null || queueName.isEmpty()) {
            throw new SqsException("Queue name cannot be null or empty");
        }
        
        try {
            String queueUrl = getQueueUrl(queueName);
            PurgeQueueRequest purgeQueueRequest = new PurgeQueueRequest(queueUrl);
            amazonSQS.purgeQueue(purgeQueueRequest);
            System.out.println("Successfully purged queue: " + queueName);
        } catch (Exception e) {
            throw new SqsException("Failed to purge queue: " + queueName, e);
        }
    }

    /**
     * Gets the URL for an SQS queue, caching the result to avoid repeated lookups.
     * 
     * @param queueName The name of the queue
     * @return The queue URL
     * @throws SqsException if the queue cannot be found
     */
    private String getQueueUrl(String queueName) {
        if (queueUrlCache.containsKey(queueName)) {
            return queueUrlCache.get(queueName);
        }
        
        try {
            GetQueueUrlRequest getQueueUrlRequest = new GetQueueUrlRequest(queueName);
            String queueUrl = amazonSQS.getQueueUrl(getQueueUrlRequest).getQueueUrl();
            queueUrlCache.put(queueName, queueUrl);
            return queueUrl;
        } catch (QueueDoesNotExistException e) {
            throw new SqsException("Queue does not exist: " + queueName, e);
        } catch (Exception e) {
            throw new SqsException("Failed to get URL for queue: " + queueName, e);
        }
    }

    /**
     * Converts an SQS Message to a MessageDto.
     * 
     * @param message  The SQS message
     * @param queueUrl The queue URL
     * @return A MessageDto representing the message
     */
    private MessageDto convertToMessageDto(Message message, String queueUrl) {
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(message.getMessageId());
        messageDto.setMessageBody(message.getBody());
        messageDto.setReceiptHandle(message.getReceiptHandle());
        messageDto.setQueueUrl(queueUrl);
        
        // Convert message attributes
        if (message.getMessageAttributes() != null) {
            Map<String, String> attributes = new HashMap<>();
            
            for (Map.Entry<String, MessageAttributeValue> entry : message.getMessageAttributes().entrySet()) {
                if ("String".equals(entry.getValue().getDataType())) {
                    attributes.put(entry.getKey(), entry.getValue().getStringValue());
                } else if ("Number".equals(entry.getValue().getDataType())) {
                    attributes.put(entry.getKey(), entry.getValue().getStringValue());
                } else if ("Binary".equals(entry.getValue().getDataType())) {
                    // Skip binary attributes for now
                    System.out.println("Skipping binary attribute: " + entry.getKey());
                }
            }
            
            messageDto.setAttributes(attributes);
        }
        
        return messageDto;
    }
}
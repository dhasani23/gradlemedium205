package com.gradlemedium205.awsintegration.service.impl;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.*;
import com.gradlemedium205.awsintegration.dto.MessageDto;
import com.gradlemedium205.awsintegration.exception.SqsException;
import com.gradlemedium205.awsintegration.service.SqsProducer;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of SQS producer service for sending messages to SQS queues.
 */
public class SqsProducerImpl implements SqsProducer {

    private final AmazonSQS amazonSQS;
    private final Map<String, String> queueUrlCache = new HashMap<>();

    /**
     * Constructor with SQS client.
     * 
     * @param amazonSQS The Amazon SQS client
     */
    public SqsProducerImpl(AmazonSQS amazonSQS) {
        this.amazonSQS = amazonSQS;
        System.out.println("Initialized SQS Producer");
    }

    @Override
    public String sendMessage(String queueName, String messageBody) {
        if (queueName == null || queueName.isEmpty()) {
            throw new SqsException("Queue name cannot be null or empty");
        }
        
        if (messageBody == null) {
            throw new SqsException("Message body cannot be null");
        }
        
        try {
            String queueUrl = getQueueUrl(queueName);
            
            SendMessageRequest sendMessageRequest = new SendMessageRequest()
                .withQueueUrl(queueUrl)
                .withMessageBody(messageBody);
                
            SendMessageResult result = amazonSQS.sendMessage(sendMessageRequest);
            System.out.println("Successfully sent message to queue: " + queueName + ", Message ID: " + result.getMessageId());
            return result.getMessageId();
        } catch (Exception e) {
            throw new SqsException("Failed to send message to queue: " + queueName, e);
        }
    }

    @Override
    public String sendMessage(String queueName, String messageBody, int delaySeconds) {
        if (delaySeconds < 0 || delaySeconds > 900) {
            throw new SqsException("Delay seconds must be between 0 and 900 seconds (15 minutes)");
        }
        
        try {
            String queueUrl = getQueueUrl(queueName);
            
            SendMessageRequest sendMessageRequest = new SendMessageRequest()
                .withQueueUrl(queueUrl)
                .withMessageBody(messageBody)
                .withDelaySeconds(delaySeconds);
                
            SendMessageResult result = amazonSQS.sendMessage(sendMessageRequest);
            System.out.println("Successfully sent delayed message to queue: " + queueName + 
                ", Message ID: " + result.getMessageId() + ", Delay: " + delaySeconds + " seconds");
            return result.getMessageId();
        } catch (Exception e) {
            throw new SqsException("Failed to send delayed message to queue: " + queueName, e);
        }
    }

    @Override
    public String sendMessageWithAttributes(String queueName, String messageBody, 
                                         Map<String, MessageAttributeValue> messageAttributes) {
        if (messageAttributes == null || messageAttributes.isEmpty()) {
            return sendMessage(queueName, messageBody);
        }
        
        try {
            String queueUrl = getQueueUrl(queueName);
            
            SendMessageRequest sendMessageRequest = new SendMessageRequest()
                .withQueueUrl(queueUrl)
                .withMessageBody(messageBody)
                .withMessageAttributes(messageAttributes);
                
            SendMessageResult result = amazonSQS.sendMessage(sendMessageRequest);
            System.out.println("Successfully sent message with attributes to queue: " + queueName + 
                ", Message ID: " + result.getMessageId());
            return result.getMessageId();
        } catch (Exception e) {
            throw new SqsException("Failed to send message with attributes to queue: " + queueName, e);
        }
    }

    @Override
    public String sendMessage(String queueName, MessageDto message) {
        if (message == null) {
            throw new SqsException("Message cannot be null");
        }
        
        try {
            String queueUrl = getQueueUrl(queueName);
            message.setQueueUrl(queueUrl);
            
            // Convert attributes to MessageAttributeValue map
            Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
            if (message.getAttributes() != null) {
                for (Map.Entry<String, String> entry : message.getAttributes().entrySet()) {
                    messageAttributes.put(entry.getKey(), 
                            new MessageAttributeValue()
                                .withDataType("String")
                                .withStringValue(entry.getValue()));
                }
            }
            
            SendMessageRequest sendMessageRequest = new SendMessageRequest()
                .withQueueUrl(queueUrl)
                .withMessageBody(message.getMessageBody())
                .withMessageAttributes(messageAttributes);
            
            // Set delay if specified
            if (message.getDelaySeconds() != null && message.getDelaySeconds() > 0) {
                sendMessageRequest.withDelaySeconds(message.getDelaySeconds());
            }
                
            SendMessageResult result = amazonSQS.sendMessage(sendMessageRequest);
            message.setMessageId(result.getMessageId());
            
            System.out.println("Successfully sent message to queue: " + queueName + ", Message ID: " + result.getMessageId());
            return result.getMessageId();
        } catch (Exception e) {
            throw new SqsException("Failed to send message to queue: " + queueName, e);
        }
    }

    @Override
    public String createQueue(String queueName) {
        if (queueName == null || queueName.isEmpty()) {
            throw new SqsException("Queue name cannot be null or empty");
        }
        
        try {
            CreateQueueRequest createQueueRequest = new CreateQueueRequest(queueName);
            CreateQueueResult result = amazonSQS.createQueue(createQueueRequest);
            
            String queueUrl = result.getQueueUrl();
            queueUrlCache.put(queueName, queueUrl);
            
            System.out.println("Successfully created queue: " + queueName + ", URL: " + queueUrl);
            return queueUrl;
        } catch (Exception e) {
            throw new SqsException("Failed to create queue: " + queueName, e);
        }
    }

    @Override
    public void deleteQueue(String queueName) {
        if (queueName == null || queueName.isEmpty()) {
            throw new SqsException("Queue name cannot be null or empty");
        }
        
        try {
            String queueUrl = getQueueUrl(queueName);
            amazonSQS.deleteQueue(new DeleteQueueRequest(queueUrl));
            
            // Remove from cache
            queueUrlCache.remove(queueName);
            
            System.out.println("Successfully deleted queue: " + queueName);
        } catch (Exception e) {
            throw new SqsException("Failed to delete queue: " + queueName, e);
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
}
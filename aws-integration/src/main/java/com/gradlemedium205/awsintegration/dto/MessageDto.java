package com.gradlemedium205.awsintegration.dto;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Data transfer object for messages being sent through SNS or SQS services.
 */
public class MessageDto {

    /** Unique identifier for the message */
    private String id;
    
    /** Content of the message */
    private String content;
    
    /** Message body */
    private String messageBody;
    
    /** Queue URL where the message is located */
    private String queueUrl;
    
    /** Receipt handle for deleting messages */
    private String receiptHandle;
    
    /** Message ID assigned by AWS */
    private String messageId;
    
    /** Delay seconds for delayed message delivery */
    private Integer delaySeconds;
    
    /** Timestamp when the message was created (in milliseconds since epoch) */
    private Long timestamp;
    
    /** Type of the message (e.g., notification, order, etc.) */
    private String messageType;
    
    /** Additional attributes for the message */
    private Map<String, String> attributes;

    /**
     * Default constructor.
     * Initializes a new message with default values:
     * - Random UUID for id
     * - Current timestamp
     * - Empty attributes map
     */
    public MessageDto() {
        this.id = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
        this.attributes = new HashMap<>();
    }

    /**
     * Constructor with content and message type.
     * 
     * @param content The content of the message
     * @param messageType The type of the message
     */
    public MessageDto(String content, String messageType) {
        this(); // Call default constructor for common initialization
        this.content = content;
        this.messageBody = content; // For compatibility
        this.messageType = messageType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
        if (this.messageBody == null) {
            this.messageBody = content;
        }
    }
    
    public String getMessageBody() {
        return messageBody != null ? messageBody : content;
    }
    
    public void setMessageBody(String messageBody) {
        this.messageBody = messageBody;
        if (this.content == null) {
            this.content = messageBody;
        }
    }
    
    public String getQueueUrl() {
        return queueUrl;
    }
    
    public void setQueueUrl(String queueUrl) {
        this.queueUrl = queueUrl;
    }
    
    public String getReceiptHandle() {
        return receiptHandle;
    }
    
    public void setReceiptHandle(String receiptHandle) {
        this.receiptHandle = receiptHandle;
    }
    
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    
    public Integer getDelaySeconds() {
        return delaySeconds;
    }
    
    public void setDelaySeconds(Integer delaySeconds) {
        this.delaySeconds = delaySeconds;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes != null ? attributes : new HashMap<>();
    }
    
    public MessageDto addAttribute(String key, String value) {
        if (this.attributes == null) {
            this.attributes = new HashMap<>();
        }
        this.attributes.put(key, value);
        return this;
    }
    
    @Override
    public String toString() {
        return "MessageDto{" +
                "id='" + id + '\'' +
                ", messageId='" + messageId + '\'' +
                ", messageType='" + messageType + '\'' +
                ", content='" + (content != null ? (content.length() > 50 ? content.substring(0, 47) + "..." : content) : "null") + '\'' +
                ", timestamp=" + timestamp +
                ", attributeCount=" + (attributes != null ? attributes.size() : 0) +
                '}';
    }
}
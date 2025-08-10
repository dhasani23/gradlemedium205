package com.ecommerce.common.exception;

/**
 * Exception thrown when a requested resource cannot be found.
 * This exception is used to indicate that a resource requested by the client
 * could not be found in the system, typically resulting in a 404 HTTP response.
 */
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    private String resourceType;
    private Object resourceId;
    
    /**
     * Constructs a new resource not found exception with the specified detail message.
     *
     * @param message the detail message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new resource not found exception with a formatted message
     * including the resource type and ID.
     *
     * @param resourceType the type of resource that was not found
     * @param resourceId the ID of the resource that was not found
     */
    public ResourceNotFoundException(String resourceType, Object resourceId) {
        super(String.format("%s with id %s not found", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }
    
    /**
     * Constructs a new resource not found exception with a custom message,
     * resource type, and resource ID.
     *
     * @param message the detail message
     * @param resourceType the type of resource that was not found
     * @param resourceId the ID of the resource that was not found
     */
    public ResourceNotFoundException(String message, String resourceType, Object resourceId) {
        super(message);
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }
    
    /**
     * @return the type of resource that was not found
     */
    public String getResourceType() {
        return resourceType;
    }
    
    /**
     * @param resourceType the resource type to set
     */
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }
    
    /**
     * @return the ID of the resource that was not found
     */
    public Object getResourceId() {
        return resourceId;
    }
    
    /**
     * @param resourceId the resource ID to set
     */
    public void setResourceId(Object resourceId) {
        this.resourceId = resourceId;
    }
}
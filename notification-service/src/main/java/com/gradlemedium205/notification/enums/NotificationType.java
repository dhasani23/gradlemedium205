package com.gradlemedium205.notification.enums;

/**
 * Enumeration defining different types of notifications that can be sent
 * across the application. Each notification type has specific handling
 * and templating requirements.
 * 
 * @since 1.0
 */
public enum NotificationType {
    
    /**
     * Notification sent to confirm a customer's order.
     * This notification type typically includes order details, payment confirmation,
     * and estimated delivery information.
     */
    ORDER_CONFIRMATION,
    
    /**
     * Notification sent to update customers on shipping status.
     * This includes shipping confirmations, tracking information updates,
     * and delivery notifications.
     */
    SHIPPING_UPDATE,
    
    /**
     * Promotional notifications for marketing purposes.
     * These include special offers, discounts, new product announcements, 
     * and other marketing communications.
     * 
     * TODO: Add support for promotional categories to better filter notifications
     */
    PROMOTIONAL,
    
    /**
     * System alerts for critical information.
     * These notifications inform users about system status, maintenance windows,
     * security alerts, and other important system-related information.
     * 
     * FIXME: Current implementation doesn't properly prioritize system alerts over other notifications
     */
    SYSTEM_ALERT;
    
    /**
     * Determines if the notification type is considered critical and should be
     * delivered with high priority.
     * 
     * @return true if the notification is critical, false otherwise
     */
    public boolean isCritical() {
        return this == SYSTEM_ALERT || this == ORDER_CONFIRMATION;
    }
    
    /**
     * Checks if the notification type is related to orders or shipping.
     * 
     * @return true if the notification relates to order processing
     */
    public boolean isOrderRelated() {
        return this == ORDER_CONFIRMATION || this == SHIPPING_UPDATE;
    }
    
    /**
     * Determines if the notification type is for marketing purposes.
     * This helps with filtering for users who opt out of marketing communications.
     * 
     * @return true if the notification is promotional in nature
     */
    public boolean isMarketing() {
        return this == PROMOTIONAL;
    }
    
    /**
     * Returns a user-friendly display name for the notification type.
     * 
     * @return A formatted display name
     */
    public String getDisplayName() {
        switch (this) {
            case ORDER_CONFIRMATION:
                return "Order Confirmation";
            case SHIPPING_UPDATE:
                return "Shipping Update";
            case PROMOTIONAL:
                return "Promotional Message";
            case SYSTEM_ALERT:
                return "System Alert";
            default:
                // This should never happen since we're covering all enum values
                throw new IllegalStateException("Unknown notification type: " + this.name());
        }
    }
}
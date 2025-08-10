package com.gradlemedium205.orderprocessing.enums;

/**
 * Enumeration defining possible order statuses throughout the order lifecycle
 */
public enum OrderStatus {
    CREATED,
    PAYMENT_PENDING,
    PAYMENT_COMPLETED,
    PAYMENT_FAILED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REFUNDED,
    RETURNED
}
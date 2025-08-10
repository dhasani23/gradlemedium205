package com.gradlemedium205.orderprocessing.enums;

/**
 * Enumeration defining possible payment statuses during payment processing
 */
public enum PaymentStatus {
    PENDING,
    AUTHORIZED,
    CAPTURED,
    FAILED,
    REFUNDED,
    CANCELLED,
    CHARGEBACK
}
package com.gradlemedium205.orderprocessing.enums;

/**
 * Enumeration defining possible shipping statuses during order fulfillment
 */
public enum ShippingStatus {
    PENDING,
    PROCESSING,
    READY_FOR_PICKUP,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    FAILED,
    RETURNED
}
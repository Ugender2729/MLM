package com.example.demo.entity.enums;

/**
 * Delivery Status for Orders
 * Tracks the physical delivery status of products after payment confirmation
 */
public enum DeliveryStatus {
    PENDING,      // Order confirmed but not yet processed for shipping
    CONFIRMED,    // Order confirmed and ready for processing
    PROCESSING,   // Order is being prepared for shipment
    SHIPPED,      // Order has been shipped
    DELIVERED,    // Order has been delivered to customer
    CANCELLED     // Order was cancelled
}


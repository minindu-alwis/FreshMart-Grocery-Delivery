package com.freshmart.model;

import java.time.LocalDateTime;

/**
 * A message shown in the customer's "Notifications" tab. One is created by the
 * customer notification observer each time an order changes status.
 */
public record K2703093_Notification(long notificationId, String customerNic, String orderId,
                                   K2703093_OrderStatus status, String message, LocalDateTime createdAt) {
}

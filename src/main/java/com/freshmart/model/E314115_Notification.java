package com.freshmart.model;

import java.time.LocalDateTime;

/**
 * A message shown in the customer's "Notifications" tab. One is created by the
 * customer notification observer each time an order changes status.
 */
public record E314115_Notification(long notificationId, String customerNic, String orderId,
                                   E314115_OrderStatus status, String message, LocalDateTime createdAt) {
}

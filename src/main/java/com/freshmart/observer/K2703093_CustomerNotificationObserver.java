package com.freshmart.observer;

import com.freshmart.model.K2703093_Notification;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.repository.K2703093_NotificationRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Concrete observer that saves an in-app notification for the customer who
 * owns the order. The customer sees it in the "Notifications" tab the next
 * time they look, even if the change happened while they were logged out.
 */
public class K2703093_CustomerNotificationObserver implements K2703093_OrderObserver {

    private final K2703093_NotificationRepository notificationRepository;
    private final Clock clock;

    public K2703093_CustomerNotificationObserver(K2703093_NotificationRepository notificationRepository, Clock clock) {
        this.notificationRepository = notificationRepository;
        this.clock = clock;
    }

    @Override
    public void onOrderStatusChanged(K2703093_Order order, K2703093_OrderStatus previousStatus,
                                     K2703093_OrderStatus newStatus) {
        K2703093_Notification notification = new K2703093_Notification(0,
                order.getCustomer().getNic(), order.getOrderId(), newStatus,
                K2703093_StatusMessageWriter.messageFor(order, newStatus), LocalDateTime.now(clock));
        notificationRepository.save(notification);
    }
}

package com.freshmart.observer;

import com.freshmart.model.E314115_Notification;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;
import com.freshmart.repository.E314115_NotificationRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Concrete observer that saves an in-app notification for the customer who
 * owns the order. The customer sees it in the "Notifications" tab the next
 * time they look, even if the change happened while they were logged out.
 */
public class E314115_CustomerNotificationObserver implements E314115_OrderObserver {

    private final E314115_NotificationRepository notificationRepository;
    private final Clock clock;

    public E314115_CustomerNotificationObserver(E314115_NotificationRepository notificationRepository, Clock clock) {
        this.notificationRepository = notificationRepository;
        this.clock = clock;
    }

    @Override
    public void onOrderStatusChanged(E314115_Order order, E314115_OrderStatus previousStatus,
                                     E314115_OrderStatus newStatus) {
        E314115_Notification notification = new E314115_Notification(0,
                order.getCustomer().getNic(), order.getOrderId(), newStatus,
                E314115_StatusMessageWriter.messageFor(order, newStatus), LocalDateTime.now(clock));
        notificationRepository.save(notification);
    }
}

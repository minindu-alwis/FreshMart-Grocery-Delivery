package com.freshmart.observer;

import com.freshmart.model.K2703093_EmailMessage;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.service.K2703093_EmailOutbox;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Concrete observer that e-mails the customer about every status change.
 * Sending is simulated through the outbox (assumption A9); swapping in a real
 * SMTP sender would only change the outbox, not the order or the states.
 */
public class K2703093_EmailNotificationObserver implements K2703093_OrderObserver {

    private final K2703093_EmailOutbox outbox;
    private final Clock clock;

    public K2703093_EmailNotificationObserver(K2703093_EmailOutbox outbox, Clock clock) {
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    public void onOrderStatusChanged(K2703093_Order order, K2703093_OrderStatus previousStatus,
                                     K2703093_OrderStatus newStatus) {
        String greeting = "Dear " + order.getCustomer().getFullName() + ",\n\n";
        String body = greeting + K2703093_StatusMessageWriter.messageFor(order, newStatus)
                + "\n\nFreshMart Customer Care";
        outbox.send(new K2703093_EmailMessage(order.getCustomer().getEmailAddress(),
                K2703093_StatusMessageWriter.subjectFor(order, newStatus), body, LocalDateTime.now(clock)));
    }
}

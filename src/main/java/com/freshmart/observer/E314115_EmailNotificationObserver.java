package com.freshmart.observer;

import com.freshmart.model.E314115_EmailMessage;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;
import com.freshmart.service.E314115_EmailOutbox;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Concrete observer that e-mails the customer about every status change.
 * Sending is simulated through the outbox (assumption A9); swapping in a real
 * SMTP sender would only change the outbox, not the order or the states.
 */
public class E314115_EmailNotificationObserver implements E314115_OrderObserver {

    private final E314115_EmailOutbox outbox;
    private final Clock clock;

    public E314115_EmailNotificationObserver(E314115_EmailOutbox outbox, Clock clock) {
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    public void onOrderStatusChanged(E314115_Order order, E314115_OrderStatus previousStatus,
                                     E314115_OrderStatus newStatus) {
        String greeting = "Dear " + order.getCustomer().getFullName() + ",\n\n";
        String body = greeting + E314115_StatusMessageWriter.messageFor(order, newStatus)
                + "\n\nFreshMart Customer Care";
        outbox.send(new E314115_EmailMessage(order.getCustomer().getEmailAddress(),
                E314115_StatusMessageWriter.subjectFor(order, newStatus), body, LocalDateTime.now(clock)));
    }
}

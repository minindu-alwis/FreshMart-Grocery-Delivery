package com.freshmart.observer;

import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Writes the customer-facing sentence for each status. Both concrete observers
 * use it, so the in-app message and the e-mail always say the same thing.
 */
public final class K2703093_StatusMessageWriter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEE dd MMM yyyy", Locale.ENGLISH);

    private K2703093_StatusMessageWriter() {
    }

    public static String messageFor(K2703093_Order order, K2703093_OrderStatus newStatus) {
        String id = order.getOrderId();
        return switch (newStatus) {
            case PLACED -> "Your order " + id + " has been placed. Delivery is booked for "
                    + order.getDeliveryDate().format(DATE_FORMAT) + ", " + order.getTimeSlot() + ".";
            case PACKED -> "Your order " + id + " has been packed and is waiting for a rider. "
                    + "You can still cancel it until it goes out for delivery.";
            case OUT_FOR_DELIVERY -> "Your order " + id + " is out for delivery to "
                    + order.getCustomer().getDeliveryAddress() + ". It can no longer be cancelled.";
            case DELIVERED -> "Your order " + id + " has been delivered. Thank you for shopping with FreshMart!";
            case CANCELLED -> "Your order " + id + " has been cancelled. The items were returned to stock "
                    + "and nothing is payable.";
        };
    }

    public static String subjectFor(K2703093_Order order, K2703093_OrderStatus newStatus) {
        return "FreshMart order " + order.getOrderId() + ": " + newStatus.getDisplayName();
    }
}

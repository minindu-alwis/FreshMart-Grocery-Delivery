package com.freshmart.model;

/**
 * The names of the order statuses, used for storing an order and for display.
 * The behaviour of each status lives in its State class (package
 * com.freshmart.state); this enum is only the label that is saved in the
 * database. "Packed" is an assumed intermediate status (assumption A7).
 */
public enum K2703093_OrderStatus {

    PLACED("Placed"),
    PACKED("Packed"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    K2703093_OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}

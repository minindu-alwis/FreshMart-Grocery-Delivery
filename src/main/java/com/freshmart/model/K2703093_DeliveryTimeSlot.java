package com.freshmart.model;

/**
 * Delivery windows a customer can choose from. The case study says a time slot
 * must be chosen but does not list them, so three four-hour windows are
 * assumed (assumption A6).
 */
public enum K2703093_DeliveryTimeSlot {

    MORNING("Morning (08:00 - 12:00)"),
    AFTERNOON("Afternoon (12:00 - 16:00)"),
    EVENING("Evening (16:00 - 20:00)");

    private final String displayName;

    K2703093_DeliveryTimeSlot(String displayName) {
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

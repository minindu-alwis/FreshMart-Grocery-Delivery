package com.freshmart.state;

import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;

/**
 * State pattern: one implementation per stage of the order lifecycle.
 *
 * Each state knows which actions are allowed while the order is in that stage
 * and which state comes next. The order simply forwards the request to its
 * current state, so the lifecycle rules (including "cancel only before Out for
 * Delivery") are written once, inside the states, and nowhere else.
 */
public interface K2703093_OrderState {

    /** The status label this state stands for (saved in the database). */
    K2703093_OrderStatus getStatus();

    /** Moves the order on to the next stage, or refuses if there is none. */
    void advance(K2703093_Order order);

    /** Cancels the order, or refuses if it is too late. */
    void cancel(K2703093_Order order);

    boolean canAdvance();

    boolean canCancel();

    /** Button text for the administrator's "next step", e.g. "Mark as Packed". */
    String nextActionLabel();

    /**
     * Gives back the state object for a stored status. Used when orders are
     * loaded from the database. The states hold no data, so one shared
     * instance of each is enough.
     */
    static K2703093_OrderState forStatus(K2703093_OrderStatus status) {
        return switch (status) {
            case PLACED -> K2703093_PlacedState.INSTANCE;
            case PACKED -> K2703093_PackedState.INSTANCE;
            case OUT_FOR_DELIVERY -> K2703093_OutForDeliveryState.INSTANCE;
            case DELIVERED -> K2703093_DeliveredState.INSTANCE;
            case CANCELLED -> K2703093_CancelledState.INSTANCE;
        };
    }
}

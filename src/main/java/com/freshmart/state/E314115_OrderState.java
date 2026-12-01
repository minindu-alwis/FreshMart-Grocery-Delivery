package com.freshmart.state;

import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;

/**
 * State pattern: one implementation per stage of the order lifecycle.
 *
 * Each state knows which actions are allowed while the order is in that stage
 * and which state comes next. The order simply forwards the request to its
 * current state, so the lifecycle rules (including "cancel only before Out for
 * Delivery") are written once, inside the states, and nowhere else.
 */
public interface E314115_OrderState {

    /** The status label this state stands for (saved in the database). */
    E314115_OrderStatus getStatus();

    /** Moves the order on to the next stage, or refuses if there is none. */
    void advance(E314115_Order order);

    /** Cancels the order, or refuses if it is too late. */
    void cancel(E314115_Order order);

    boolean canAdvance();

    boolean canCancel();

    /** Button text for the administrator's "next step", e.g. "Mark as Packed". */
    String nextActionLabel();

    /**
     * Gives back the state object for a stored status. Used when orders are
     * loaded from the database. The states hold no data, so one shared
     * instance of each is enough.
     */
    static E314115_OrderState forStatus(E314115_OrderStatus status) {
        return switch (status) {
            case PLACED -> E314115_PlacedState.INSTANCE;
            case PACKED -> E314115_PackedState.INSTANCE;
            case OUT_FOR_DELIVERY -> E314115_OutForDeliveryState.INSTANCE;
            case DELIVERED -> E314115_DeliveredState.INSTANCE;
            case CANCELLED -> E314115_CancelledState.INSTANCE;
        };
    }
}

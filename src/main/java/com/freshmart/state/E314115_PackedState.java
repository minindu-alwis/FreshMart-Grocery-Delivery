package com.freshmart.state;

import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;

/**
 * The items have been picked and packed but have not left the store yet, so
 * the customer may still cancel (the cut-off is Out for Delivery).
 */
public final class E314115_PackedState extends E314115_AbstractOrderState {

    public static final E314115_PackedState INSTANCE = new E314115_PackedState();

    private E314115_PackedState() {
    }

    @Override
    public E314115_OrderStatus getStatus() {
        return E314115_OrderStatus.PACKED;
    }

    @Override
    public void advance(E314115_Order order) {
        order.changeState(E314115_OutForDeliveryState.INSTANCE);
    }

    @Override
    public void cancel(E314115_Order order) {
        order.changeState(E314115_CancelledState.INSTANCE);
    }

    @Override
    public boolean canAdvance() {
        return true;
    }

    @Override
    public boolean canCancel() {
        return true;
    }

    @Override
    public String nextActionLabel() {
        return "Send Out for Delivery";
    }
}

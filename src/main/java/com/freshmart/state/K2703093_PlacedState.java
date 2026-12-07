package com.freshmart.state;

import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;

/** The order has been accepted and is waiting to be packed. It can still be cancelled. */
public final class K2703093_PlacedState extends K2703093_AbstractOrderState {

    public static final K2703093_PlacedState INSTANCE = new K2703093_PlacedState();

    private K2703093_PlacedState() {
    }

    @Override
    public K2703093_OrderStatus getStatus() {
        return K2703093_OrderStatus.PLACED;
    }

    @Override
    public void advance(K2703093_Order order) {
        order.changeState(K2703093_PackedState.INSTANCE);
    }

    @Override
    public void cancel(K2703093_Order order) {
        order.changeState(K2703093_CancelledState.INSTANCE);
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
        return "Mark as Packed";
    }
}

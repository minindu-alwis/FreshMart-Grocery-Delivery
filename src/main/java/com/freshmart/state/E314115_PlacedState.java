package com.freshmart.state;

import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;

/** The order has been accepted and is waiting to be packed. It can still be cancelled. */
public final class E314115_PlacedState extends E314115_AbstractOrderState {

    public static final E314115_PlacedState INSTANCE = new E314115_PlacedState();

    private E314115_PlacedState() {
    }

    @Override
    public E314115_OrderStatus getStatus() {
        return E314115_OrderStatus.PLACED;
    }

    @Override
    public void advance(E314115_Order order) {
        order.changeState(E314115_PackedState.INSTANCE);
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
        return "Mark as Packed";
    }
}

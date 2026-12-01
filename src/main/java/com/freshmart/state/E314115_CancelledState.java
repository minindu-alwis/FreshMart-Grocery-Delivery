package com.freshmart.state;

import com.freshmart.exception.E314115_InvalidStateTransitionException;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;

/** Final state: the order was cancelled before it went out for delivery. */
public final class E314115_CancelledState extends E314115_AbstractOrderState {

    public static final E314115_CancelledState INSTANCE = new E314115_CancelledState();

    private E314115_CancelledState() {
    }

    @Override
    public E314115_OrderStatus getStatus() {
        return E314115_OrderStatus.CANCELLED;
    }

    @Override
    public void cancel(E314115_Order order) {
        throw new E314115_InvalidStateTransitionException("Order " + order.getOrderId()
                + " has already been cancelled.");
    }
}

package com.freshmart.state;

import com.freshmart.exception.K2703093_InvalidStateTransitionException;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;

/** Final state: the order was cancelled before it went out for delivery. */
public final class K2703093_CancelledState extends K2703093_AbstractOrderState {

    public static final K2703093_CancelledState INSTANCE = new K2703093_CancelledState();

    private K2703093_CancelledState() {
    }

    @Override
    public K2703093_OrderStatus getStatus() {
        return K2703093_OrderStatus.CANCELLED;
    }

    @Override
    public void cancel(K2703093_Order order) {
        throw new K2703093_InvalidStateTransitionException("Order " + order.getOrderId()
                + " has already been cancelled.");
    }
}

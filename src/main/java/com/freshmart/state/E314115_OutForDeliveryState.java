package com.freshmart.state;

import com.freshmart.exception.E314115_InvalidStateTransitionException;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;

/**
 * The rider has left with the order. From here on the order can only be
 * delivered: cancellation is refused, which is the case-study rule
 * "customers can cancel orders only before the order status changes to
 * Out for Delivery".
 */
public final class E314115_OutForDeliveryState extends E314115_AbstractOrderState {

    public static final E314115_OutForDeliveryState INSTANCE = new E314115_OutForDeliveryState();

    private E314115_OutForDeliveryState() {
    }

    @Override
    public E314115_OrderStatus getStatus() {
        return E314115_OrderStatus.OUT_FOR_DELIVERY;
    }

    @Override
    public void advance(E314115_Order order) {
        order.changeState(E314115_DeliveredState.INSTANCE);
    }

    @Override
    public void cancel(E314115_Order order) {
        throw new E314115_InvalidStateTransitionException("Order " + order.getOrderId()
                + " is already Out for Delivery, so it can no longer be cancelled.");
    }

    @Override
    public boolean canAdvance() {
        return true;
    }

    @Override
    public String nextActionLabel() {
        return "Mark as Delivered";
    }
}

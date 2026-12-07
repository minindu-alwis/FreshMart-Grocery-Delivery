package com.freshmart.state;

import com.freshmart.exception.K2703093_InvalidStateTransitionException;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;

/**
 * The rider has left with the order. From here on the order can only be
 * delivered: cancellation is refused, which is the case-study rule
 * "customers can cancel orders only before the order status changes to
 * Out for Delivery".
 */
public final class K2703093_OutForDeliveryState extends K2703093_AbstractOrderState {

    public static final K2703093_OutForDeliveryState INSTANCE = new K2703093_OutForDeliveryState();

    private K2703093_OutForDeliveryState() {
    }

    @Override
    public K2703093_OrderStatus getStatus() {
        return K2703093_OrderStatus.OUT_FOR_DELIVERY;
    }

    @Override
    public void advance(K2703093_Order order) {
        order.changeState(K2703093_DeliveredState.INSTANCE);
    }

    @Override
    public void cancel(K2703093_Order order) {
        throw new K2703093_InvalidStateTransitionException("Order " + order.getOrderId()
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

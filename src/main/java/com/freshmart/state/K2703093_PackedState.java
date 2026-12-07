package com.freshmart.state;

import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;

/**
 * The items have been picked and packed but have not left the store yet, so
 * the customer may still cancel (the cut-off is Out for Delivery).
 */
public final class K2703093_PackedState extends K2703093_AbstractOrderState {

    public static final K2703093_PackedState INSTANCE = new K2703093_PackedState();

    private K2703093_PackedState() {
    }

    @Override
    public K2703093_OrderStatus getStatus() {
        return K2703093_OrderStatus.PACKED;
    }

    @Override
    public void advance(K2703093_Order order) {
        order.changeState(K2703093_OutForDeliveryState.INSTANCE);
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
        return "Send Out for Delivery";
    }
}

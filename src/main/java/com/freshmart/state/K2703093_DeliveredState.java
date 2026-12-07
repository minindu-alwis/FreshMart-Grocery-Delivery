package com.freshmart.state;

import com.freshmart.model.K2703093_OrderStatus;

/** Final state: the customer has received the order. Nothing more can happen. */
public final class K2703093_DeliveredState extends K2703093_AbstractOrderState {

    public static final K2703093_DeliveredState INSTANCE = new K2703093_DeliveredState();

    private K2703093_DeliveredState() {
    }

    @Override
    public K2703093_OrderStatus getStatus() {
        return K2703093_OrderStatus.DELIVERED;
    }
}

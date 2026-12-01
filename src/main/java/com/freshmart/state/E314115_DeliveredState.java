package com.freshmart.state;

import com.freshmart.model.E314115_OrderStatus;

/** Final state: the customer has received the order. Nothing more can happen. */
public final class E314115_DeliveredState extends E314115_AbstractOrderState {

    public static final E314115_DeliveredState INSTANCE = new E314115_DeliveredState();

    private E314115_DeliveredState() {
    }

    @Override
    public E314115_OrderStatus getStatus() {
        return E314115_OrderStatus.DELIVERED;
    }
}

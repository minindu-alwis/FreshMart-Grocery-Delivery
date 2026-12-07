package com.freshmart.observer;

import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;

/**
 * Observer pattern: anything that wants to hear about order status changes
 * implements this interface and is attached to the order.
 */
public interface K2703093_OrderObserver {

    /**
     * Called by the order straight after its status changes.
     *
     * @param order          the order that changed
     * @param previousStatus the old status, or null when the order has just been placed
     * @param newStatus      the status the order is in now
     */
    void onOrderStatusChanged(K2703093_Order order, K2703093_OrderStatus previousStatus,
                              K2703093_OrderStatus newStatus);
}

package com.freshmart.observer;

import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;

/**
 * Observer pattern: anything that wants to hear about order status changes
 * implements this interface and is attached to the order.
 */
public interface E314115_OrderObserver {

    /**
     * Called by the order straight after its status changes.
     *
     * @param order          the order that changed
     * @param previousStatus the old status, or null when the order has just been placed
     * @param newStatus      the status the order is in now
     */
    void onOrderStatusChanged(E314115_Order order, E314115_OrderStatus previousStatus,
                              E314115_OrderStatus newStatus);
}

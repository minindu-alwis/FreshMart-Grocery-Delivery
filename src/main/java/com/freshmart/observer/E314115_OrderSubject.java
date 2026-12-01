package com.freshmart.observer;

import com.freshmart.model.E314115_OrderStatus;

/**
 * Observer pattern: the subject side. The order implements it, so observers
 * can be added or removed without the order knowing what they do.
 */
public interface E314115_OrderSubject {

    void attach(E314115_OrderObserver observer);

    void detach(E314115_OrderObserver observer);

    void notifyObservers(E314115_OrderStatus previousStatus, E314115_OrderStatus newStatus);
}

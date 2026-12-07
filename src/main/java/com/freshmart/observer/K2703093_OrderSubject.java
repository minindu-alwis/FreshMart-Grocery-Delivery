package com.freshmart.observer;

import com.freshmart.model.K2703093_OrderStatus;

/**
 * Observer pattern: the subject side. The order implements it, so observers
 * can be added or removed without the order knowing what they do.
 */
public interface K2703093_OrderSubject {

    void attach(K2703093_OrderObserver observer);

    void detach(K2703093_OrderObserver observer);

    void notifyObservers(K2703093_OrderStatus previousStatus, K2703093_OrderStatus newStatus);
}

package com.freshmart.state;

import com.freshmart.exception.K2703093_InvalidStateTransitionException;
import com.freshmart.model.K2703093_Order;

/**
 * Shared default behaviour for the states: every action is refused unless a
 * concrete state overrides it. This means a new state is "safe by default" -
 * it can only do what it explicitly allows.
 */
public abstract class K2703093_AbstractOrderState implements K2703093_OrderState {

    @Override
    public void advance(K2703093_Order order) {
        throw new K2703093_InvalidStateTransitionException("Order " + order.getOrderId() + " is "
                + getStatus().getDisplayName() + " and cannot move to another stage.");
    }

    @Override
    public void cancel(K2703093_Order order) {
        throw new K2703093_InvalidStateTransitionException("Order " + order.getOrderId() + " is "
                + getStatus().getDisplayName() + " and can no longer be cancelled.");
    }

    @Override
    public boolean canAdvance() {
        return false;
    }

    @Override
    public boolean canCancel() {
        return false;
    }

    @Override
    public String nextActionLabel() {
        return "No further steps";
    }

    @Override
    public String toString() {
        return getStatus().getDisplayName();
    }
}

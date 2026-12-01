package com.freshmart.state;

import com.freshmart.exception.E314115_InvalidStateTransitionException;
import com.freshmart.model.E314115_Order;

/**
 * Shared default behaviour for the states: every action is refused unless a
 * concrete state overrides it. This means a new state is "safe by default" -
 * it can only do what it explicitly allows.
 */
public abstract class E314115_AbstractOrderState implements E314115_OrderState {

    @Override
    public void advance(E314115_Order order) {
        throw new E314115_InvalidStateTransitionException("Order " + order.getOrderId() + " is "
                + getStatus().getDisplayName() + " and cannot move to another stage.");
    }

    @Override
    public void cancel(E314115_Order order) {
        throw new E314115_InvalidStateTransitionException("Order " + order.getOrderId() + " is "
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

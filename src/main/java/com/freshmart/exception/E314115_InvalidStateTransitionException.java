package com.freshmart.exception;

/**
 * Thrown by an order state when an action is not allowed in that state,
 * for example cancelling an order that is already Out for Delivery.
 */
public class E314115_InvalidStateTransitionException extends E314115_FreshMartException {

    public E314115_InvalidStateTransitionException(String message) {
        super(message);
    }
}

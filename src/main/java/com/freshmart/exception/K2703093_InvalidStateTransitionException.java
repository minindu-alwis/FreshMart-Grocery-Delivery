package com.freshmart.exception;

/**
 * Thrown by an order state when an action is not allowed in that state,
 * for example cancelling an order that is already Out for Delivery.
 */
public class K2703093_InvalidStateTransitionException extends K2703093_FreshMartException {

    public K2703093_InvalidStateTransitionException(String message) {
        super(message);
    }
}

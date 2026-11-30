package com.freshmart.exception;

/**
 * Base class for every problem the application reports to the user.
 * The user interface catches this one type and shows its message, so each
 * subclass only has to carry a clear, friendly sentence.
 */
public class E314115_FreshMartException extends RuntimeException {

    public E314115_FreshMartException(String message) {
        super(message);
    }

    public E314115_FreshMartException(String message, Throwable cause) {
        super(message, cause);
    }
}

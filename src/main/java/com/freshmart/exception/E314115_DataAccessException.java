package com.freshmart.exception;

/** Wraps SQL errors so that JDBC details never leak into the user interface. */
public class E314115_DataAccessException extends E314115_FreshMartException {

    public E314115_DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

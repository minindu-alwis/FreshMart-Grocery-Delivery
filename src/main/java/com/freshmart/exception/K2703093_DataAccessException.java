package com.freshmart.exception;

/** Wraps SQL errors so that JDBC details never leak into the user interface. */
public class K2703093_DataAccessException extends K2703093_FreshMartException {

    public K2703093_DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

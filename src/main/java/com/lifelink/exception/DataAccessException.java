package com.lifelink.exception;

/** Wraps low-level SQL/IO problems into a friendly message for the UI. */
public class DataAccessException extends LifeLinkException {
    public DataAccessException(String message, Throwable cause) {
        super(message + (cause != null && cause.getMessage() != null ? "\nDetails: " + cause.getMessage() : ""), cause);
    }
}

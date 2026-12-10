package com.lifelink.exception;

/** Thrown when form input is missing or malformed. */
public class ValidationException extends LifeLinkException {
    public ValidationException(String message) {
        super(message);
    }
}

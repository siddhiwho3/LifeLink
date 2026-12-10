package com.lifelink.exception;

/** Thrown when a user tries to use a feature their role does not permit. */
public class UnauthorizedAccessException extends LifeLinkException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}

package com.lifelink.exception;

/** Thrown when a username, e-mail or phone number is already registered. */
public class DuplicateDonorException extends LifeLinkException {
    public DuplicateDonorException(String message) {
        super(message);
    }
}

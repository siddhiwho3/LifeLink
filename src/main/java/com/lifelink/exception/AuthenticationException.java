package com.lifelink.exception;

/** Thrown when login fails. The message is deliberately generic. */
public class AuthenticationException extends LifeLinkException {
    public AuthenticationException(String message) {
        super(message);
    }
}

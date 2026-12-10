package com.lifelink.exception;

/**
 * Base checked exception for every business-rule failure in LIFE-LINK.
 * The UI catches this single type and shows the message to the user.
 */
public class LifeLinkException extends Exception {
    public LifeLinkException(String message) {
        super(message);
    }

    public LifeLinkException(String message, Throwable cause) {
        super(message, cause);
    }
}

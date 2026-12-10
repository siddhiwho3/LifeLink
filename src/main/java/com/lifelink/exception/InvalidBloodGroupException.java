package com.lifelink.exception;

/** Thrown when text cannot be parsed into one of the eight ABO/Rh groups. */
public class InvalidBloodGroupException extends LifeLinkException {
    public InvalidBloodGroupException(String message) {
        super(message);
    }
}

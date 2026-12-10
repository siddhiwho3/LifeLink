package com.lifelink.exception;

/** Thrown when a donation record breaks a rule (bad date, volume, inactive donor...). */
public class InvalidDonationException extends LifeLinkException {
    public InvalidDonationException(String message) {
        super(message);
    }
}

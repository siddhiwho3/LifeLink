package com.lifelink.interfaces;

/** Anything that can log in to the system. Implemented by the abstract User class. */
public interface Authenticatable {

    /** Verifies a raw password against the stored salted hash. */
    boolean authenticate(String rawPassword);

    String getUsername();

    boolean isActive();
}

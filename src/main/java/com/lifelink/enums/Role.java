package com.lifelink.enums;

/** The three user roles of the platform. */
public enum Role {
    ADMIN("Administrator"),
    STAFF("Blood Bank / Hospital Staff"),
    DONOR("Donor");

    private final String label;

    Role(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}

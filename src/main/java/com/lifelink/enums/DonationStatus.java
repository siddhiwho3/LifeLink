package com.lifelink.enums;

/** Status of a donation record. */
public enum DonationStatus {
    SCHEDULED("Scheduled"),
    COMPLETED("Completed"),
    DEFERRED("Deferred"),
    CANCELLED("Cancelled");

    private final String label;

    DonationStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}

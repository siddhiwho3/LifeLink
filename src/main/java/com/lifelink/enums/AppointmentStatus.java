package com.lifelink.enums;

/** Status of a donation appointment. */
public enum AppointmentStatus {
    SCHEDULED("Scheduled"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    MISSED("Missed");

    private final String label;

    AppointmentStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}

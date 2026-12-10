package com.lifelink.enums;

/** Urgency of an emergency request. Lower priority number = processed first. */
public enum UrgencyLevel {
    CRITICAL("Critical", 1),
    HIGH("High", 2),
    NORMAL("Normal", 3);

    private final String label;
    private final int priority;

    UrgencyLevel(String label, int priority) {
        this.label = label;
        this.priority = priority;
    }

    public String getLabel() { return label; }
    public int getPriority() { return priority; }

    @Override
    public String toString() { return label; }
}

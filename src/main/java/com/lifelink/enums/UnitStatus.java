package com.lifelink.enums;

/** Storage status of a single blood unit in inventory. */
public enum UnitStatus {
    AVAILABLE("Available"),
    RESERVED("Reserved"),
    ALLOCATED("Allocated"),
    EXPIRED("Expired"),
    DISCARDED("Discarded");

    private final String label;

    UnitStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Units that are still physically usable stock. */
    public boolean isUsable() {
        return this == AVAILABLE || this == RESERVED;
    }

    @Override
    public String toString() { return label; }
}

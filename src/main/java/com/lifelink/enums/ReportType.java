package com.lifelink.enums;

public enum ReportType {
    DONATIONS("Total Donations Report"),
    INVENTORY("Blood Inventory Report"),
    WASTAGE("Blood Wastage Report"),
    EMERGENCY_REQUESTS("Emergency Requests Report"),
    DONOR_ACTIVITY("Donor Activity Report"),
    MONTHLY_STATISTICS("Monthly Statistics Report");

    private final String label;

    ReportType(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}

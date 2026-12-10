package com.lifelink.enums;

/**
 * Every screen/permission in the dashboards.
 * Each User subclass returns the list of features it may access (runtime polymorphism),
 * and the sidebar is built from that list.
 */
public enum Feature {
    // Shared
    OVERVIEW("Overview", "home"),
    NOTIFICATIONS("Notifications", "bell"),
    // Donor
    MY_PROFILE("My Profile", "user"),
    DONATION_HISTORY("Donation History", "history"),
    MY_APPOINTMENTS("Appointments", "calendar"),
    DONATION_OPPORTUNITIES("Donation Requests", "drop"),
    BLOOD_BANKS("Blood Banks", "hospital"),
    // Staff
    INVENTORY("Blood Inventory", "box"),
    EMERGENCY_REQUESTS("Emergency Requests", "alert"),
    DONATIONS("Donations", "heart"),
    APPOINTMENTS("Appointments", "calendar"),
    DONOR_DIRECTORY("Available Donors", "users"),
    // Admin
    ANALYTICS("Analytics Dashboard", "chart"),
    MANAGE_DONORS("Manage Donors", "users"),
    MANAGE_FACILITIES("Hospitals & Banks", "hospital"),
    MANAGE_STAFF("Staff Accounts", "shield"),
    SETTINGS("Stock Thresholds", "settings"),
    REPORTS("Reports", "file"),
    AUDIT_LOGS("Audit Logs", "list");

    private final String label;
    private final String icon;

    Feature(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String getLabel() { return label; }
    public String getIcon() { return icon; }
}

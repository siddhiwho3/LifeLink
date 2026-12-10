package com.lifelink.model;

import com.lifelink.enums.Feature;
import com.lifelink.enums.Role;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** System administrator: full access across all blood banks. */
public class Admin extends User {

    private static final List<Feature> FEATURES = Collections.unmodifiableList(Arrays.asList(
            Feature.ANALYTICS, Feature.INVENTORY, Feature.EMERGENCY_REQUESTS, Feature.DONATIONS,
            Feature.APPOINTMENTS, Feature.MANAGE_DONORS, Feature.MANAGE_FACILITIES, Feature.MANAGE_STAFF,
            Feature.SETTINGS, Feature.REPORTS, Feature.AUDIT_LOGS, Feature.NOTIFICATIONS));

    public Admin() {
        super(Role.ADMIN);
    }

    @Override
    public List<Feature> getAccessibleFeatures() {
        return FEATURES;
    }

    @Override
    public String getDashboardTitle() {
        return "Administrator Console";
    }

    /** Overridden: administrators are allowed everything. */
    @Override
    public boolean hasPermission(Feature feature) {
        return true;
    }

    @Override
    public String getRoleDescription() {
        return "System Administrator";
    }
}

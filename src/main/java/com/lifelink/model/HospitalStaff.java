package com.lifelink.model;

import com.lifelink.enums.Feature;
import com.lifelink.enums.Role;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Staff member working at one blood bank. Sees and manages that bank's data. */
public class HospitalStaff extends User {

    private static final List<Feature> FEATURES = Collections.unmodifiableList(Arrays.asList(
            Feature.OVERVIEW, Feature.INVENTORY, Feature.EMERGENCY_REQUESTS, Feature.DONATIONS,
            Feature.APPOINTMENTS, Feature.DONOR_DIRECTORY, Feature.REPORTS, Feature.NOTIFICATIONS));

    private int bankId;
    private String bankName;
    private String designation;

    public HospitalStaff() {
        super(Role.STAFF);
    }

    @Override
    public List<Feature> getAccessibleFeatures() {
        return FEATURES;
    }

    @Override
    public String getDashboardTitle() {
        return bankName != null ? bankName : "Blood Bank Dashboard";
    }

    @Override
    public String getRoleDescription() {
        return (designation != null ? designation : "Staff") + (bankName != null ? " · " + bankName : "");
    }

    public int getBankId() { return bankId; }
    public void setBankId(int bankId) { this.bankId = bankId; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
}

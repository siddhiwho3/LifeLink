package com.lifelink.ui.dashboard;

import com.lifelink.enums.Feature;
import com.lifelink.ui.dashboard.admin.AuditLogPanel;
import com.lifelink.ui.dashboard.admin.FacilitiesPanel;
import com.lifelink.ui.dashboard.admin.ManageDonorsPanel;
import com.lifelink.ui.dashboard.admin.StaffAccountsPanel;
import com.lifelink.ui.dashboard.admin.ThresholdsPanel;
import com.lifelink.ui.dashboard.donor.BloodBanksPanel;
import com.lifelink.ui.dashboard.donor.DonationHistoryPanel;
import com.lifelink.ui.dashboard.donor.DonationRequestsPanel;
import com.lifelink.ui.dashboard.donor.DonorAppointmentsPanel;
import com.lifelink.ui.dashboard.donor.DonorOverviewPanel;
import com.lifelink.ui.dashboard.donor.DonorProfilePanel;
import com.lifelink.ui.dashboard.shared.AnalyticsPanel;
import com.lifelink.ui.dashboard.shared.AppointmentsPanel;
import com.lifelink.ui.dashboard.shared.DonationsPanel;
import com.lifelink.ui.dashboard.shared.DonorDirectoryPanel;
import com.lifelink.ui.dashboard.shared.EmergencyRequestsPanel;
import com.lifelink.ui.dashboard.shared.InventoryPanel;
import com.lifelink.ui.dashboard.shared.NotificationsPanel;
import com.lifelink.ui.dashboard.shared.ReportsPanel;
import com.lifelink.model.Donor;

/** Creates the screen for each Feature (screens are created lazily, on first use). */
public final class PanelFactory {

    private PanelFactory() { }

    public static BasePanel create(Feature f, DashboardShell shell) {
        switch (f) {
            case OVERVIEW:
                return shell.getUser() instanceof Donor ? new DonorOverviewPanel(shell) : new AnalyticsPanel(shell);
            case ANALYTICS:              return new AnalyticsPanel(shell);
            case MY_PROFILE:             return new DonorProfilePanel(shell);
            case DONATION_HISTORY:       return new DonationHistoryPanel(shell);
            case MY_APPOINTMENTS:        return new DonorAppointmentsPanel(shell);
            case DONATION_OPPORTUNITIES: return new DonationRequestsPanel(shell);
            case BLOOD_BANKS:            return new BloodBanksPanel(shell);
            case INVENTORY:              return new InventoryPanel(shell);
            case EMERGENCY_REQUESTS:     return new EmergencyRequestsPanel(shell);
            case DONATIONS:              return new DonationsPanel(shell);
            case APPOINTMENTS:           return new AppointmentsPanel(shell);
            case DONOR_DIRECTORY:        return new DonorDirectoryPanel(shell);
            case NOTIFICATIONS:          return new NotificationsPanel(shell);
            case REPORTS:                return new ReportsPanel(shell);
            case MANAGE_DONORS:          return new ManageDonorsPanel(shell);
            case MANAGE_FACILITIES:      return new FacilitiesPanel(shell);
            case MANAGE_STAFF:           return new StaffAccountsPanel(shell);
            case SETTINGS:               return new ThresholdsPanel(shell);
            case AUDIT_LOGS:             return new AuditLogPanel(shell);
            default:
                throw new IllegalArgumentException("No screen for " + f);
        }
    }
}

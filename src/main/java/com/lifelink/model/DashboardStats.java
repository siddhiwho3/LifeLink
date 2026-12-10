package com.lifelink.model;

/** Numbers shown on the home page and dashboards (always loaded from the database). */
public class DashboardStats {

    private int totalDonors;
    private int availableUnits;
    private int successfulDonations;
    private int activeRequests;
    private int completedRequests;
    private int totalHospitals;
    private int totalBanks;
    private int expiringUnits;
    private int expiredOrDiscardedUnits;

    public int getTotalDonors() { return totalDonors; }
    public void setTotalDonors(int totalDonors) { this.totalDonors = totalDonors; }

    public int getAvailableUnits() { return availableUnits; }
    public void setAvailableUnits(int availableUnits) { this.availableUnits = availableUnits; }

    public int getSuccessfulDonations() { return successfulDonations; }
    public void setSuccessfulDonations(int successfulDonations) { this.successfulDonations = successfulDonations; }

    public int getActiveRequests() { return activeRequests; }
    public void setActiveRequests(int activeRequests) { this.activeRequests = activeRequests; }

    public int getCompletedRequests() { return completedRequests; }
    public void setCompletedRequests(int completedRequests) { this.completedRequests = completedRequests; }

    public int getTotalHospitals() { return totalHospitals; }
    public void setTotalHospitals(int totalHospitals) { this.totalHospitals = totalHospitals; }

    public int getTotalBanks() { return totalBanks; }
    public void setTotalBanks(int totalBanks) { this.totalBanks = totalBanks; }

    public int getExpiringUnits() { return expiringUnits; }
    public void setExpiringUnits(int expiringUnits) { this.expiringUnits = expiringUnits; }

    public int getExpiredOrDiscardedUnits() { return expiredOrDiscardedUnits; }
    public void setExpiredOrDiscardedUnits(int v) { this.expiredOrDiscardedUnits = v; }
}

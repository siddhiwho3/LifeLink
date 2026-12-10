package com.lifelink.database;

import com.lifelink.model.DashboardStats;
import com.lifelink.utilities.AppConfig;

import java.sql.SQLException;

/** Aggregate numbers for the home page and dashboards (never hard-coded). */
public class StatsDAO {

    /** bankId null = whole platform. */
    public DashboardStats load(Integer bankId) throws SQLException {
        DashboardStats s = new DashboardStats();
        String bankFilter = bankId != null ? " AND bank_id = " + bankId.intValue() : "";  // int, not user text
        s.setTotalDonors(DBHelper.queryInt(
                "SELECT COUNT(*) FROM donors d JOIN users u ON u.user_id = d.user_id WHERE u.is_active = 1"));
        s.setAvailableUnits(DBHelper.queryInt(
                "SELECT COUNT(*) FROM blood_inventory WHERE status = 'AVAILABLE' AND expiry_date >= CURDATE()" + bankFilter));
        s.setSuccessfulDonations(DBHelper.queryInt(
                "SELECT COUNT(*) FROM donations WHERE status = 'COMPLETED'" + bankFilter));
        s.setActiveRequests(DBHelper.queryInt(
                "SELECT COUNT(*) FROM blood_requests WHERE status IN ('PENDING','PROCESSING')"));
        s.setCompletedRequests(DBHelper.queryInt(
                "SELECT COUNT(*) FROM blood_requests WHERE status = 'FULFILLED'"));
        s.setTotalHospitals(DBHelper.queryInt("SELECT COUNT(*) FROM hospitals"));
        s.setTotalBanks(DBHelper.queryInt("SELECT COUNT(*) FROM blood_banks WHERE is_active = 1"));
        s.setExpiringUnits(DBHelper.queryInt(
                "SELECT COUNT(*) FROM blood_inventory WHERE status IN ('AVAILABLE','RESERVED') AND expiry_date >= CURDATE() "
              + "AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY)" + bankFilter, AppConfig.EXPIRY_ALERT_DAYS));
        s.setExpiredOrDiscardedUnits(DBHelper.queryInt(
                "SELECT COUNT(*) FROM blood_inventory WHERE status IN ('EXPIRED','DISCARDED')" + bankFilter));
        return s;
    }
}

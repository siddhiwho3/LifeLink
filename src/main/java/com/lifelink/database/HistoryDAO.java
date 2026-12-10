package com.lifelink.database;

import com.lifelink.model.DonationHistoryEntry;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Data access for donation_history (the donor activity timeline). */
public class HistoryDAO {

    private DonationHistoryEntry map(ResultSet rs) throws SQLException {
        DonationHistoryEntry e = new DonationHistoryEntry();
        e.setHistoryId(rs.getInt("history_id"));
        e.setDonorId(rs.getInt("donor_id"));
        e.setDonationId(DBHelper.getNullableInt(rs, "donation_id"));
        e.setEventType(rs.getString("event_type"));
        e.setEventTime(DBHelper.getDateTime(rs, "event_time"));
        e.setDescription(rs.getString("description"));
        return e;
    }

    public void insert(Connection c, int donorId, Integer donationId, String type, String description) throws SQLException {
        DBHelper.update(c, "INSERT INTO donation_history (donor_id, donation_id, event_type, description) VALUES (?,?,?,?)",
                donorId, donationId, type, description);
    }

    public void insert(int donorId, Integer donationId, String type, String description) throws SQLException {
        DBHelper.update("INSERT INTO donation_history (donor_id, donation_id, event_type, description) VALUES (?,?,?,?)",
                donorId, donationId, type, description);
    }

    public List<DonationHistoryEntry> findByDonor(int donorId) throws SQLException {
        return DBHelper.query("SELECT * FROM donation_history WHERE donor_id = ? ORDER BY event_time DESC, history_id DESC",
                this::map, donorId);
    }
}

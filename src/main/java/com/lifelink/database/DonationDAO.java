package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.DonationStatus;
import com.lifelink.model.Donation;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Data access for donations. */
public class DonationDAO {

    private static final String SELECT =
            "SELECT dn.*, u.full_name AS donor_name, d.blood_group, b.name AS bank_name, i.unit_code "
          + "FROM donations dn "
          + "JOIN donors d ON d.donor_id = dn.donor_id "
          + "JOIN users u ON u.user_id = d.user_id "
          + "JOIN blood_banks b ON b.bank_id = dn.bank_id "
          + "LEFT JOIN blood_inventory i ON i.donation_id = dn.donation_id ";

    private Donation map(ResultSet rs) throws SQLException {
        Donation d = new Donation();
        d.setDonationId(rs.getInt("donation_id"));
        d.setDonorId(rs.getInt("donor_id"));
        d.setDonorName(rs.getString("donor_name"));
        d.setBloodGroup(DBHelper.getBloodGroup(rs, "blood_group"));
        d.setBankId(rs.getInt("bank_id"));
        d.setBankName(rs.getString("bank_name"));
        d.setAppointmentId(DBHelper.getNullableInt(rs, "appointment_id"));
        d.setDonationDate(DBHelper.getDate(rs, "donation_date"));
        d.setVolumeMl(rs.getInt("volume_ml"));
        d.setStatus(DBHelper.getEnum(rs, "status", DonationStatus.class));
        d.setReceiptNo(rs.getString("receipt_no"));
        d.setNotes(rs.getString("notes"));
        d.setRecordedBy(DBHelper.getNullableInt(rs, "recorded_by"));
        d.setUnitCode(rs.getString("unit_code"));
        return d;
    }

    /** Inserts the donation and assigns receipt number RCPT-YYYY-000123. */
    public int insert(Connection c, Donation d) throws SQLException {
        int id = DBHelper.insert(c,
                "INSERT INTO donations (donor_id, bank_id, appointment_id, donation_date, volume_ml, status, notes, recorded_by) "
              + "VALUES (?,?,?,?,?,?,?,?)",
                d.getDonorId(), d.getBankId(), d.getAppointmentId(), d.getDonationDate(), d.getVolumeMl(),
                d.getStatus(), d.getNotes(), d.getRecordedBy());
        String receipt = String.format("RCPT-%d-%06d", d.getDonationDate().getYear(), id);
        DBHelper.update(c, "UPDATE donations SET receipt_no = ? WHERE donation_id = ?", receipt, id);
        d.setDonationId(id);
        d.setReceiptNo(receipt);
        return id;
    }

    public Donation findById(int id) throws SQLException {
        return DBHelper.queryOne(SELECT + "WHERE dn.donation_id = ?", this::map, id);
    }

    /** Flexible search; null arguments mean "all". */
    public List<Donation> find(Integer bankId, Integer donorId, LocalDate from, LocalDate to, BloodGroup group)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (bankId != null) { sql.append("AND dn.bank_id = ? "); params.add(bankId); }
        if (donorId != null) { sql.append("AND dn.donor_id = ? "); params.add(donorId); }
        if (from != null) { sql.append("AND dn.donation_date >= ? "); params.add(from); }
        if (to != null) { sql.append("AND dn.donation_date <= ? "); params.add(to); }
        if (group != null) { sql.append("AND d.blood_group = ? "); params.add(group); }
        sql.append("ORDER BY dn.donation_date DESC, dn.donation_id DESC");
        return DBHelper.query(sql.toString(), this::map, params.toArray());
    }

    public int countCompleted(Integer bankId) throws SQLException {
        return bankId == null
                ? DBHelper.queryInt("SELECT COUNT(*) FROM donations WHERE status = 'COMPLETED'")
                : DBHelper.queryInt("SELECT COUNT(*) FROM donations WHERE status = 'COMPLETED' AND bank_id = ?", bankId);
    }

    /** Completed donations per month (YYYY-MM). */
    public Map<String, Integer> monthlyCounts(LocalDate from, LocalDate to, Integer bankId, BloodGroup group)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT DATE_FORMAT(dn.donation_date, '%Y-%m') AS ym, COUNT(*) AS cnt FROM donations dn "
              + "JOIN donors d ON d.donor_id = dn.donor_id "
              + "WHERE dn.status = 'COMPLETED' AND dn.donation_date BETWEEN ? AND ? ");
        List<Object> params = new ArrayList<>();
        params.add(from); params.add(to);
        if (bankId != null) { sql.append("AND dn.bank_id = ? "); params.add(bankId); }
        if (group != null) { sql.append("AND d.blood_group = ? "); params.add(group); }
        sql.append("GROUP BY ym ORDER BY ym");
        Map<String, Integer> map = new LinkedHashMap<>();
        DBHelper.query(sql.toString(), rs -> {
            map.put(rs.getString("ym"), rs.getInt("cnt"));
            return null;
        }, params.toArray());
        return map;
    }

    /** Per-donor activity in a period: name, group, city, count, last date. */
    public List<String[]> donorActivity(LocalDate from, LocalDate to) throws SQLException {
        return DBHelper.query(
                "SELECT d.donor_id, u.full_name, d.blood_group, d.city, d.is_available, "
              + "  SUM(CASE WHEN dn.status = 'COMPLETED' AND dn.donation_date BETWEEN ? AND ? THEN 1 ELSE 0 END) AS period_cnt, "
              + "  SUM(CASE WHEN dn.status = 'COMPLETED' THEN 1 ELSE 0 END) AS total_cnt, "
              + "  MAX(CASE WHEN dn.status = 'COMPLETED' THEN dn.donation_date END) AS last_date "
              + "FROM donors d JOIN users u ON u.user_id = d.user_id "
              + "LEFT JOIN donations dn ON dn.donor_id = d.donor_id "
              + "GROUP BY d.donor_id, u.full_name, d.blood_group, d.city, d.is_available "
              + "ORDER BY period_cnt DESC, total_cnt DESC, u.full_name",
                rs -> new String[]{
                        "D-" + rs.getInt("donor_id"), rs.getString("full_name"), rs.getString("blood_group"),
                        rs.getString("city"), rs.getBoolean("is_available") ? "Yes" : "No",
                        String.valueOf(rs.getInt("period_cnt")), String.valueOf(rs.getInt("total_cnt")),
                        rs.getDate("last_date") == null ? "—" : rs.getDate("last_date").toString()
                }, from, to);
    }
}

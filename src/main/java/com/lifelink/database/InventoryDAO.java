package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.UnitStatus;
import com.lifelink.model.BloodUnit;
import com.lifelink.model.MatchResult;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Data access for blood_inventory. */
public class InventoryDAO {

    private static final String SELECT =
            "SELECT i.*, b.name AS bank_name FROM blood_inventory i JOIN blood_banks b ON b.bank_id = i.bank_id ";

    BloodUnit map(ResultSet rs) throws SQLException {
        BloodUnit u = new BloodUnit();
        u.setUnitId(rs.getInt("unit_id"));
        u.setUnitCode(rs.getString("unit_code"));
        u.setBankId(rs.getInt("bank_id"));
        u.setBankName(rs.getString("bank_name"));
        u.setBloodGroup(DBHelper.getBloodGroup(rs, "blood_group"));
        u.setVolumeMl(rs.getInt("volume_ml"));
        u.setCollectionDate(DBHelper.getDate(rs, "collection_date"));
        u.setExpiryDate(DBHelper.getDate(rs, "expiry_date"));
        u.setStatus(DBHelper.getEnum(rs, "status", UnitStatus.class));
        u.setStorageLocation(rs.getString("storage_location"));
        u.setDonationId(DBHelper.getNullableInt(rs, "donation_id"));
        u.setRequestId(DBHelper.getNullableInt(rs, "request_id"));
        u.setDiscardReason(rs.getString("discard_reason"));
        return u;
    }

    /** Flexible search; any argument may be null to mean "all". */
    public List<BloodUnit> find(Integer bankId, BloodGroup group, UnitStatus status, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (bankId != null) { sql.append("AND i.bank_id = ? "); params.add(bankId); }
        if (group != null)  { sql.append("AND i.blood_group = ? "); params.add(group); }
        if (status != null) { sql.append("AND i.status = ? "); params.add(status); }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (i.unit_code LIKE ? OR i.storage_location LIKE ? OR b.name LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        sql.append("ORDER BY FIELD(i.status,'AVAILABLE','RESERVED','ALLOCATED','EXPIRED','DISCARDED'), i.expiry_date");
        return DBHelper.query(sql.toString(), this::map, params.toArray());
    }

    public BloodUnit findById(int unitId) throws SQLException {
        return DBHelper.queryOne(SELECT + "WHERE i.unit_id = ?", this::map, unitId);
    }

    /** Inserts a unit and gives it a readable code like BU-2026-00042. */
    public int insert(Connection c, BloodUnit u) throws SQLException {
        String tempCode = "TMP-" + System.nanoTime();
        int id = DBHelper.insert(c,
                "INSERT INTO blood_inventory (unit_code, bank_id, blood_group, volume_ml, collection_date, expiry_date, "
              + "status, storage_location, donation_id) VALUES (?,?,?,?,?,?,?,?,?)",
                tempCode, u.getBankId(), u.getBloodGroup(), u.getVolumeMl(), u.getCollectionDate(), u.getExpiryDate(),
                u.getStatus(), u.getStorageLocation(), u.getDonationId());
        String code = String.format("BU-%d-%05d", u.getCollectionDate().getYear(), id);
        DBHelper.update(c, "UPDATE blood_inventory SET unit_code = ? WHERE unit_id = ?", code, id);
        u.setUnitId(id);
        u.setUnitCode(code);
        return id;
    }

    public void update(BloodUnit u) throws SQLException {
        DBHelper.update(
                "UPDATE blood_inventory SET blood_group = ?, volume_ml = ?, collection_date = ?, expiry_date = ?, "
              + "status = ?, storage_location = ?, status_changed_on = CURDATE() WHERE unit_id = ?",
                u.getBloodGroup(), u.getVolumeMl(), u.getCollectionDate(), u.getExpiryDate(),
                u.getStatus(), u.getStorageLocation(), u.getUnitId());
    }

    public int discard(int unitId, String reason) throws SQLException {
        return DBHelper.update(
                "UPDATE blood_inventory SET status = 'DISCARDED', discard_reason = ?, status_changed_on = CURDATE() "
              + "WHERE unit_id = ? AND status IN ('AVAILABLE','RESERVED','EXPIRED')",
                reason, unitId);
    }

    /** Bulk-marks units past their expiry date. */
    public int markExpired() throws SQLException {
        return DBHelper.update(
                "UPDATE blood_inventory SET status = 'EXPIRED', status_changed_on = CURDATE() "
              + "WHERE status IN ('AVAILABLE','RESERVED') AND expiry_date < CURDATE()");
    }

    /** AVAILABLE, non-expired units per group (optionally for one bank). */
    public Map<BloodGroup, Integer> countAvailableByGroup(Integer bankId) throws SQLException {
        Map<BloodGroup, Integer> map = new EnumMap<>(BloodGroup.class);
        for (BloodGroup g : BloodGroup.values()) map.put(g, 0);
        String sql = "SELECT blood_group, COUNT(*) AS cnt FROM blood_inventory WHERE status = 'AVAILABLE' "
                   + "AND expiry_date >= CURDATE() " + (bankId != null ? "AND bank_id = ? " : "") + "GROUP BY blood_group";
        Object[] params = bankId != null ? new Object[]{bankId} : new Object[0];
        DBHelper.query(sql, rs -> {
            map.put(DBHelper.getBloodGroup(rs, "blood_group"), rs.getInt("cnt"));
            return null;
        }, params);
        return map;
    }

    public Map<UnitStatus, Integer> countByStatus(Integer bankId, BloodGroup group) throws SQLException {
        Map<UnitStatus, Integer> map = new EnumMap<>(UnitStatus.class);
        for (UnitStatus s : UnitStatus.values()) map.put(s, 0);
        StringBuilder sql = new StringBuilder("SELECT status, COUNT(*) AS cnt FROM blood_inventory WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (bankId != null) { sql.append("AND bank_id = ? "); params.add(bankId); }
        if (group != null) { sql.append("AND blood_group = ? "); params.add(group); }
        sql.append("GROUP BY status");
        DBHelper.query(sql.toString(), rs -> {
            map.put(UnitStatus.valueOf(rs.getString("status")), rs.getInt("cnt"));
            return null;
        }, params.toArray());
        return map;
    }

    public List<BloodUnit> findExpiring(int withinDays, Integer bankId) throws SQLException {
        String sql = SELECT + "WHERE i.status IN ('AVAILABLE','RESERVED') AND i.expiry_date >= CURDATE() "
                + "AND i.expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                + (bankId != null ? "AND i.bank_id = ? " : "") + "ORDER BY i.expiry_date";
        return bankId != null
                ? DBHelper.query(sql, this::map, withinDays, bankId)
                : DBHelper.query(sql, this::map, withinDays);
    }

    /**
     * Locks (SELECT ... FOR UPDATE) up to 'limit' available compatible units at one bank.
     * Exact blood-group matches first, then first-expiring-first-out (FEFO) to reduce wastage.
     */
    public List<BloodUnit> lockCompatibleUnits(Connection c, int bankId, List<BloodGroup> groups, int limit)
            throws SQLException {
        StringBuilder in = new StringBuilder();
        StringBuilder field = new StringBuilder();
        List<Object> params = new ArrayList<>();
        params.add(bankId);
        for (int i = 0; i < groups.size(); i++) {
            in.append(i == 0 ? "?" : ",?");
            params.add(groups.get(i));
        }
        for (BloodGroup g : groups) {
            field.append(",?");
            params.add(g);
        }
        params.add(limit);
        String sql = SELECT + "WHERE i.bank_id = ? AND i.status = 'AVAILABLE' AND i.expiry_date >= CURDATE() "
                + "AND i.blood_group IN (" + in + ") "
                + "ORDER BY FIELD(i.blood_group" + field + "), i.expiry_date LIMIT ? FOR UPDATE";
        return DBHelper.query(c, sql, this::map, params.toArray());
    }

    public void allocate(Connection c, int unitId, int requestId) throws SQLException {
        DBHelper.update(c,
                "UPDATE blood_inventory SET status = 'ALLOCATED', request_id = ?, status_changed_on = CURDATE() WHERE unit_id = ?",
                requestId, unitId);
    }

    /** Smart matching: per bank, available units of the given compatible groups. */
    public List<MatchResult> findAvailabilityByBank(BloodGroup recipient) throws SQLException {
        List<BloodGroup> groups = recipient.compatibleDonorGroups();
        StringBuilder in = new StringBuilder();
        for (int i = 0; i < groups.size(); i++) in.append(i == 0 ? "?" : ",?");
        String sql = "SELECT b.bank_id, b.name, b.city, b.phone, i.blood_group, COUNT(*) AS cnt "
                + "FROM blood_inventory i JOIN blood_banks b ON b.bank_id = i.bank_id "
                + "WHERE b.is_active = 1 AND i.status = 'AVAILABLE' AND i.expiry_date >= CURDATE() "
                + "AND i.blood_group IN (" + in + ") GROUP BY b.bank_id, b.name, b.city, b.phone, i.blood_group";
        Map<Integer, MatchResult> byBank = new LinkedHashMap<>();
        DBHelper.query(sql, rs -> {
            int bankId = rs.getInt("bank_id");
            MatchResult m = byBank.get(bankId);
            if (m == null) {
                m = new MatchResult(bankId, rs.getString("name"), rs.getString("city"), rs.getString("phone"));
                byBank.put(bankId, m);
            }
            BloodGroup g = DBHelper.getBloodGroup(rs, "blood_group");
            m.addUnits(g, rs.getInt("cnt"), g == recipient);
            return null;
        }, groups.toArray());
        return new ArrayList<>(byBank.values());
    }

    /** Units that became EXPIRED or DISCARDED, per month (YYYY-MM), for wastage charts. */
    public Map<String, Integer> wastageByMonth(LocalDate from, LocalDate to, Integer bankId, BloodGroup group)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT DATE_FORMAT(COALESCE(status_changed_on, expiry_date), '%Y-%m') AS ym, COUNT(*) AS cnt "
              + "FROM blood_inventory WHERE status IN ('EXPIRED','DISCARDED') "
              + "AND COALESCE(status_changed_on, expiry_date) BETWEEN ? AND ? ");
        List<Object> params = new ArrayList<>();
        params.add(from); params.add(to);
        if (bankId != null) { sql.append("AND bank_id = ? "); params.add(bankId); }
        if (group != null) { sql.append("AND blood_group = ? "); params.add(group); }
        sql.append("GROUP BY ym ORDER BY ym");
        Map<String, Integer> map = new LinkedHashMap<>();
        DBHelper.query(sql.toString(), rs -> {
            map.put(rs.getString("ym"), rs.getInt("cnt"));
            return null;
        }, params.toArray());
        return map;
    }

    /** Wasted units (expired or discarded) whose status changed within the period. */
    public List<BloodUnit> findWasted(LocalDate from, LocalDate to, Integer bankId) throws SQLException {
        String sql = SELECT + "WHERE i.status IN ('EXPIRED','DISCARDED') "
                + "AND COALESCE(i.status_changed_on, i.expiry_date) BETWEEN ? AND ? "
                + (bankId != null ? "AND i.bank_id = ? " : "") + "ORDER BY i.expiry_date DESC";
        return bankId != null ? DBHelper.query(sql, this::map, from, to, bankId)
                              : DBHelper.query(sql, this::map, from, to);
    }
}

package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.model.BloodRequest;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Data access for blood_requests. */
public class RequestDAO {

    private BloodRequest map(ResultSet rs) throws SQLException {
        BloodRequest r = new BloodRequest();
        r.setRequestId(rs.getInt("request_id"));
        r.setRequestCode(rs.getString("request_code"));
        r.setPatientRef(rs.getString("patient_ref"));
        r.setBloodGroup(DBHelper.getBloodGroup(rs, "blood_group"));
        r.setUnitsRequired(rs.getInt("units_required"));
        r.setUnitsAllocated(rs.getInt("units_allocated"));
        r.setHospitalId(DBHelper.getNullableInt(rs, "hospital_id"));
        r.setHospitalName(rs.getString("hospital_name"));
        r.setCity(rs.getString("city"));
        r.setContactName(rs.getString("contact_name"));
        r.setContactPhone(rs.getString("contact_phone"));
        r.setRequiredDate(DBHelper.getDate(rs, "required_date"));
        r.setUrgency(DBHelper.getEnum(rs, "urgency", UrgencyLevel.class));
        r.setStatus(DBHelper.getEnum(rs, "status", RequestStatus.class));
        r.setCreatedBy(DBHelper.getNullableInt(rs, "created_by"));
        r.setNotes(rs.getString("notes"));
        r.setCreatedAt(DBHelper.getDateTime(rs, "created_at"));
        r.setUpdatedAt(DBHelper.getDateTime(rs, "updated_at"));
        return r;
    }

    /** Inserts and assigns a code like ER-2026-0007. */
    public int insert(BloodRequest r) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            int id = DBHelper.insert(c,
                    "INSERT INTO blood_requests (patient_ref, blood_group, units_required, hospital_id, hospital_name, city, "
                  + "contact_name, contact_phone, required_date, urgency, status, created_by, notes) "
                  + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    r.getPatientRef(), r.getBloodGroup(), r.getUnitsRequired(), r.getHospitalId(), r.getHospitalName(),
                    r.getCity(), r.getContactName(), r.getContactPhone(), r.getRequiredDate(), r.getUrgency(),
                    r.getStatus(), r.getCreatedBy(), r.getNotes());
            String code = String.format("ER-%d-%04d", LocalDate.now().getYear(), id);
            DBHelper.update(c, "UPDATE blood_requests SET request_code = ? WHERE request_id = ?", code, id);
            r.setRequestId(id);
            r.setRequestCode(code);
            return id;
        }
    }

    public BloodRequest findById(int id) throws SQLException {
        return DBHelper.queryOne("SELECT * FROM blood_requests WHERE request_id = ?", this::map, id);
    }

    /** Row-locking read inside a transaction. */
    public BloodRequest lockById(Connection c, int id) throws SQLException {
        return DBHelper.queryOne(c, "SELECT * FROM blood_requests WHERE request_id = ? FOR UPDATE", this::map, id);
    }

    public List<BloodRequest> findActive() throws SQLException {
        return DBHelper.query("SELECT * FROM blood_requests WHERE status IN ('PENDING','PROCESSING')", this::map);
    }

    /** Flexible search; null arguments mean "all". Dates filter on created_at. */
    public List<BloodRequest> find(RequestStatus status, UrgencyLevel urgency, BloodGroup group,
                                   LocalDate from, LocalDate to, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM blood_requests WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (status != null) { sql.append("AND status = ? "); params.add(status); }
        if (urgency != null) { sql.append("AND urgency = ? "); params.add(urgency); }
        if (group != null) { sql.append("AND blood_group = ? "); params.add(group); }
        if (from != null) { sql.append("AND DATE(created_at) >= ? "); params.add(from); }
        if (to != null) { sql.append("AND DATE(created_at) <= ? "); params.add(to); }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (request_code LIKE ? OR hospital_name LIKE ? OR city LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        sql.append("ORDER BY created_at DESC");
        return DBHelper.query(sql.toString(), this::map, params.toArray());
    }

    public int updateStatus(int id, RequestStatus status) throws SQLException {
        return DBHelper.update("UPDATE blood_requests SET status = ? WHERE request_id = ?", status, id);
    }

    public void updateAllocation(Connection c, int id, int unitsAllocated, RequestStatus status) throws SQLException {
        DBHelper.update(c, "UPDATE blood_requests SET units_allocated = ?, status = ? WHERE request_id = ?",
                unitsAllocated, status, id);
    }

    public int countByStatus(RequestStatus... statuses) throws SQLException {
        StringBuilder in = new StringBuilder();
        for (int i = 0; i < statuses.length; i++) in.append(i == 0 ? "?" : ",?");
        return DBHelper.queryInt("SELECT COUNT(*) FROM blood_requests WHERE status IN (" + in + ")", (Object[]) statuses);
    }

    public Map<UrgencyLevel, Integer> countByUrgency(LocalDate from, LocalDate to, BloodGroup group) throws SQLException {
        Map<UrgencyLevel, Integer> map = new EnumMap<>(UrgencyLevel.class);
        for (UrgencyLevel u : UrgencyLevel.values()) map.put(u, 0);
        StringBuilder sql = new StringBuilder(
                "SELECT urgency, COUNT(*) AS cnt FROM blood_requests WHERE DATE(created_at) BETWEEN ? AND ? ");
        List<Object> params = new ArrayList<>();
        params.add(from); params.add(to);
        if (group != null) { sql.append("AND blood_group = ? "); params.add(group); }
        sql.append("GROUP BY urgency");
        DBHelper.query(sql.toString(), rs -> {
            map.put(UrgencyLevel.valueOf(rs.getString("urgency")), rs.getInt("cnt"));
            return null;
        }, params.toArray());
        return map;
    }
}

package com.lifelink.database;

import com.lifelink.model.AuditLog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Data access for audit_logs. */
public class AuditDAO {

    private AuditLog map(ResultSet rs) throws SQLException {
        AuditLog a = new AuditLog();
        a.setLogId(rs.getInt("log_id"));
        a.setUserId(DBHelper.getNullableInt(rs, "user_id"));
        a.setUsername(rs.getString("username"));
        a.setAction(rs.getString("action"));
        a.setEntity(rs.getString("entity"));
        a.setEntityId(DBHelper.getNullableInt(rs, "entity_id"));
        a.setDetails(rs.getString("details"));
        a.setCreatedAt(DBHelper.getDateTime(rs, "created_at"));
        return a;
    }

    public void insert(Integer userId, String action, String entity, Integer entityId, String details) throws SQLException {
        String d = details != null && details.length() > 500 ? details.substring(0, 497) + "..." : details;
        DBHelper.update("INSERT INTO audit_logs (user_id, action, entity, entity_id, details) VALUES (?,?,?,?,?)",
                userId, action, entity, entityId, d);
    }

    public List<AuditLog> find(LocalDate from, LocalDate to, String keyword, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT a.*, COALESCE(u.username, 'system') AS username FROM audit_logs a "
              + "LEFT JOIN users u ON u.user_id = a.user_id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (from != null) { sql.append("AND DATE(a.created_at) >= ? "); params.add(from); }
        if (to != null) { sql.append("AND DATE(a.created_at) <= ? "); params.add(to); }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (a.action LIKE ? OR a.entity LIKE ? OR a.details LIKE ? OR u.username LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like); params.add(like); params.add(like); params.add(like);
        }
        sql.append("ORDER BY a.created_at DESC, a.log_id DESC LIMIT ?");
        params.add(limit);
        return DBHelper.query(sql.toString(), this::map, params.toArray());
    }
}

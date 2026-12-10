package com.lifelink.service;

import com.lifelink.database.AuditDAO;
import com.lifelink.exception.DataAccessException;
import com.lifelink.model.AuditLog;
import com.lifelink.utilities.Session;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Records important actions (who did what, when) in audit_logs. */
public class AuditService {

    private final AuditDAO dao = new AuditDAO();

    /**
     * Writes an audit entry for the current user. Auditing must never break the
     * main operation, so failures are only printed to the console.
     */
    public void log(String action, String entity, Integer entityId, String details) {
        try {
            dao.insert(Session.currentUserIdOrNull(), action, entity, entityId, details);
        } catch (SQLException e) {
            System.err.println("[Audit] could not record " + action + ": " + e.getMessage());
        }
    }

    /** Audit entry for automatic background actions (no user attached). */
    public void logSystem(String action, String entity, Integer entityId, String details) {
        try {
            dao.insert(null, action, entity, entityId, details);
        } catch (SQLException e) {
            System.err.println("[Audit] could not record " + action + ": " + e.getMessage());
        }
    }

    public List<AuditLog> search(LocalDate from, LocalDate to, String keyword) throws DataAccessException {
        try {
            return dao.find(from, to, keyword, 1000);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load audit logs.", e);
        }
    }
}

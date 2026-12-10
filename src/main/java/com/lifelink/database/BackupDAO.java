package com.lifelink.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads whole tables for CSV backups. Table names come from a fixed whitelist. */
public class BackupDAO {

    public static final String[] TABLES = {
            "users", "hospitals", "blood_banks", "hospital_staff", "donors", "appointments", "donations",
            "blood_requests", "blood_inventory", "donation_history", "notifications", "audit_logs", "stock_thresholds"
    };

    /** Returns header row followed by data rows. */
    public List<String[]> dumpTable(String table) throws SQLException {
        boolean allowed = false;
        for (String t : TABLES) if (t.equals(table)) allowed = true;
        if (!allowed) throw new SQLException("Table not allowed: " + table);

        List<String[]> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM " + table);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            String[] header = new String[n];
            for (int i = 0; i < n; i++) header[i] = md.getColumnLabel(i + 1);
            rows.add(header);
            while (rs.next()) {
                String[] r = new String[n];
                for (int i = 0; i < n; i++) {
                    String col = header[i];
                    // never write password hashes into a plain backup file
                    r[i] = "password_hash".equals(col) ? "[REDACTED]" : rs.getString(i + 1);
                }
                rows.add(r);
            }
        }
        return rows;
    }
}

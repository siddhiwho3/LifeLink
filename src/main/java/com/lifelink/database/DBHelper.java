package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.exception.LifeLinkException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Small GENERIC JDBC helper so DAOs don't repeat boiler-plate.
 * Every query uses a PreparedStatement — user input is never concatenated into SQL,
 * which prevents SQL injection.
 */
public final class DBHelper {

    /** Work executed inside a single database transaction. */
    @FunctionalInterface
    public interface TransactionWork<T> {
        T execute(Connection connection) throws SQLException, LifeLinkException;
    }

    private DBHelper() { }

    // ---------- parameter binding ----------

    static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            int idx = i + 1;
            if (p == null) {
                ps.setObject(idx, null);
            } else if (p instanceof BloodGroup) {
                ps.setString(idx, ((BloodGroup) p).getLabel());     // stored as 'A+', 'O-' ...
            } else if (p instanceof Enum) {
                ps.setString(idx, ((Enum<?>) p).name());
            } else if (p instanceof LocalDate) {
                ps.setDate(idx, java.sql.Date.valueOf((LocalDate) p));
            } else if (p instanceof LocalDateTime) {
                ps.setTimestamp(idx, java.sql.Timestamp.valueOf((LocalDateTime) p));
            } else if (p instanceof Boolean) {
                ps.setBoolean(idx, (Boolean) p);
            } else {
                ps.setObject(idx, p);
            }
        }
    }

    // ---------- queries ----------

    public static <T> List<T> query(Connection c, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        List<T> list = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapper.map(rs));
                }
            }
        }
        return list;
    }

    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            return query(c, sql, mapper, params);
        }
    }

    public static <T> T queryOne(Connection c, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        List<T> list = query(c, sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    /** For "SELECT COUNT(*) ..." / "SELECT SUM(...)" style queries. */
    public static int queryInt(String sql, Object... params) throws SQLException {
        Integer v = queryOne(sql, rs -> rs.getInt(1), params);
        return v == null ? 0 : v;
    }

    // ---------- updates ----------

    public static int update(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    public static int update(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            return update(c, sql, params);
        }
    }

    /** Executes an INSERT and returns the generated AUTO_INCREMENT key. */
    public static int insert(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insert did not return a generated key.");
    }

    public static int insert(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            return insert(c, sql, params);
        }
    }

    // ---------- transactions ----------

    /**
     * Runs the work inside a transaction: commit on success, rollback on any failure.
     */
    public static <T> T inTransaction(TransactionWork<T> work) throws SQLException, LifeLinkException {
        try (Connection c = DBConnection.getConnection()) {
            boolean oldAutoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                T result = work.execute(c);
                c.commit();
                return result;
            } catch (SQLException | LifeLinkException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(oldAutoCommit);
            }
        }
    }

    // ---------- null-safe column readers ----------

    public static Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int v = rs.getInt(column);
        return rs.wasNull() ? null : v;
    }

    public static LocalDate getDate(ResultSet rs, String column) throws SQLException {
        java.sql.Date d = rs.getDate(column);
        return d == null ? null : d.toLocalDate();
    }

    public static LocalDateTime getDateTime(ResultSet rs, String column) throws SQLException {
        java.sql.Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toLocalDateTime();
    }

    public static BloodGroup getBloodGroup(ResultSet rs, String column) throws SQLException {
        String label = rs.getString(column);
        if (label == null) return null;
        for (BloodGroup g : BloodGroup.values()) {
            if (g.getLabel().equals(label)) return g;
        }
        return null;
    }

    public static <E extends Enum<E>> E getEnum(ResultSet rs, String column, Class<E> type) throws SQLException {
        String v = rs.getString(column);
        return v == null ? null : Enum.valueOf(type, v);
    }
}

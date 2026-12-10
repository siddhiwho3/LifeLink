package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.NotificationType;
import com.lifelink.enums.Role;
import com.lifelink.model.Notification;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Data access for in-app notifications. */
public class NotificationDAO {

    private Notification map(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getInt("notification_id"));
        n.setUserId(rs.getInt("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setType(NotificationType.valueOf(rs.getString("type")));
        n.setRead(rs.getBoolean("is_read"));
        n.setCreatedAt(DBHelper.getDateTime(rs, "created_at"));
        return n;
    }

    public void insert(int userId, String title, String message, NotificationType type) throws SQLException {
        DBHelper.update("INSERT INTO notifications (user_id, title, message, type) VALUES (?,?,?,?)",
                userId, title, message, type);
    }

    /** One notification for every active user with the given role. Returns rows inserted. */
    public int insertForRole(Role role, String title, String message, NotificationType type) throws SQLException {
        return DBHelper.update(
                "INSERT INTO notifications (user_id, title, message, type) "
              + "SELECT user_id, ?, ?, ? FROM users WHERE role = ? AND is_active = 1",
                title, message, type, role);
    }

    /** Notifies staff of one particular bank. */
    public int insertForBankStaff(int bankId, String title, String message, NotificationType type) throws SQLException {
        return DBHelper.update(
                "INSERT INTO notifications (user_id, title, message, type) "
              + "SELECT u.user_id, ?, ?, ? FROM users u JOIN hospital_staff s ON s.user_id = u.user_id "
              + "WHERE s.bank_id = ? AND u.is_active = 1",
                title, message, type, bankId);
    }

    /** Notifies available, consenting donors of the given groups (optionally in one city). */
    public int insertForDonors(List<BloodGroup> groups, String city, String title, String message,
                               NotificationType type) throws SQLException {
        StringBuilder in = new StringBuilder();
        List<Object> params = new ArrayList<>();
        params.add(title); params.add(message); params.add(type);
        for (int i = 0; i < groups.size(); i++) {
            in.append(i == 0 ? "?" : ",?");
            params.add(groups.get(i));
        }
        String sql = "INSERT INTO notifications (user_id, title, message, type) "
                + "SELECT u.user_id, ?, ?, ? FROM users u JOIN donors d ON d.user_id = u.user_id "
                + "WHERE u.is_active = 1 AND d.is_available = 1 AND d.contact_consent = 1 "
                + "AND d.blood_group IN (" + in + ") ";
        if (city != null) {
            sql += "AND LOWER(d.city) = LOWER(?)";
            params.add(city);
        }
        return DBHelper.update(sql, params.toArray());
    }

    public List<Notification> findForUser(int userId, int limit) throws SQLException {
        return DBHelper.query("SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC, notification_id DESC LIMIT ?",
                this::map, userId, limit);
    }

    public int countUnread(int userId) throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0", userId);
    }

    public void markRead(int notificationId) throws SQLException {
        DBHelper.update("UPDATE notifications SET is_read = 1 WHERE notification_id = ?", notificationId);
    }

    public void markAllRead(int userId) throws SQLException {
        DBHelper.update("UPDATE notifications SET is_read = 1 WHERE user_id = ?", userId);
    }

    /** Avoids duplicate alerts: has this user had this exact title today? */
    public boolean existsToday(int userId, String title) throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM notifications WHERE user_id = ? AND title = ? AND DATE(created_at) = CURDATE()",
                userId, title) > 0;
    }
}

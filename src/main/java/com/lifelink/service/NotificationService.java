package com.lifelink.service;

import com.lifelink.database.NotificationDAO;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.NotificationType;
import com.lifelink.enums.Role;
import com.lifelink.exception.DataAccessException;
import com.lifelink.model.Notification;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-app notification system (simulated — nothing is sent by SMS or e-mail).
 * Sending methods never throw: a failed notification must not undo the real action.
 */
public class NotificationService {

    /** Static, thread-safe counter of notifications generated in this run. */
    private static final AtomicInteger GENERATED = new AtomicInteger();

    private final NotificationDAO dao = new NotificationDAO();

    public static int getGeneratedCount() {
        return GENERATED.get();
    }

    public void notifyUser(int userId, String title, String message, NotificationType type) {
        try {
            dao.insert(userId, title, message, type);
            GENERATED.incrementAndGet();
        } catch (SQLException e) {
            System.err.println("[Notify] " + e.getMessage());
        }
    }

    public void notifyRole(Role role, String title, String message, NotificationType type) {
        try {
            GENERATED.addAndGet(dao.insertForRole(role, title, message, type));
        } catch (SQLException e) {
            System.err.println("[Notify] " + e.getMessage());
        }
    }

    public void notifyBankStaff(int bankId, String title, String message, NotificationType type) {
        try {
            GENERATED.addAndGet(dao.insertForBankStaff(bankId, title, message, type));
        } catch (SQLException e) {
            System.err.println("[Notify] " + e.getMessage());
        }
    }

    public int notifyDonors(List<BloodGroup> groups, String city, String title, String message, NotificationType type) {
        try {
            int n = dao.insertForDonors(groups, city, title, message, type);
            GENERATED.addAndGet(n);
            return n;
        } catch (SQLException e) {
            System.err.println("[Notify] " + e.getMessage());
            return 0;
        }
    }

    public List<Notification> getForUser(int userId) throws DataAccessException {
        try {
            return dao.findForUser(userId, 100);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load notifications.", e);
        }
    }

    public int countUnread(int userId) {
        try {
            return dao.countUnread(userId);
        } catch (SQLException e) {
            return 0;
        }
    }

    public void markRead(int notificationId) throws DataAccessException {
        try {
            dao.markRead(notificationId);
        } catch (SQLException e) {
            throw new DataAccessException("Could not update notification.", e);
        }
    }

    public void markAllRead(int userId) throws DataAccessException {
        try {
            dao.markAllRead(userId);
        } catch (SQLException e) {
            throw new DataAccessException("Could not update notifications.", e);
        }
    }
}

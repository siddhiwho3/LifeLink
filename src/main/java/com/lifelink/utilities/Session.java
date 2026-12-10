package com.lifelink.utilities;

import com.lifelink.model.User;

import java.time.LocalDateTime;

/**
 * Holds the logged-in user for the running application.
 * Uses STATIC members because there is exactly one session per desktop app.
 */
public final class Session {

    private static User currentUser;
    private static LocalDateTime loginTime;
    /** Static counter of successful logins since the application started. */
    private static int loginCount = 0;

    private Session() { }

    public static synchronized void start(User user) {
        currentUser = user;
        loginTime = LocalDateTime.now();
        loginCount++;
    }

    public static synchronized void end() {
        currentUser = null;
        loginTime = null;
    }

    public static synchronized User getCurrentUser() { return currentUser; }

    public static synchronized boolean isLoggedIn() { return currentUser != null; }

    public static synchronized LocalDateTime getLoginTime() { return loginTime; }

    public static synchronized int getLoginCount() { return loginCount; }

    public static Integer currentUserIdOrNull() {
        User u = getCurrentUser();
        return u == null ? null : u.getUserId();
    }
}

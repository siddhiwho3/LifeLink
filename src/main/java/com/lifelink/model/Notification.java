package com.lifelink.model;

import com.lifelink.enums.NotificationType;

import java.time.LocalDateTime;

/** An in-app notification (simulated platform feature; no SMS/e-mail is sent). */
public class Notification {

    private int notificationId;
    private int userId;
    private String title;
    private String message;
    private NotificationType type = NotificationType.INFO;
    private boolean read;
    private LocalDateTime createdAt;

    public Notification() { }

    public Notification(int userId, String title, String message, NotificationType type) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

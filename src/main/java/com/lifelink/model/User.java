package com.lifelink.model;

import com.lifelink.enums.Feature;
import com.lifelink.enums.Role;
import com.lifelink.interfaces.Authenticatable;
import com.lifelink.utilities.PasswordUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ABSTRACT parent class of every account (Donor, HospitalStaff, Admin).
 *
 * - Encapsulation: all fields are private with getters/setters.
 * - Abstraction: subclasses must say which features they may access and
 *   what their dashboard is called.
 * - Polymorphism: the UI holds a plain "User" reference and calls
 *   getAccessibleFeatures() / getDashboardTitle(); the subclass version runs.
 */
public abstract class User implements Authenticatable {

    private int userId;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String phone;
    private final Role role;          // fixed for the life of the object
    private boolean active = true;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    protected User(Role role) {
        this.role = role;
    }

    // ----- abstract behaviour each role must define -----

    /** Features (sidebar items / permissions) available to this kind of user. */
    public abstract List<Feature> getAccessibleFeatures();

    /** Heading shown at the top of the dashboard. */
    public abstract String getDashboardTitle();

    // ----- behaviour shared by all users (may be overridden) -----

    public boolean hasPermission(Feature feature) {
        return getAccessibleFeatures().contains(feature);
    }

    /** Short description of the role; overridden by subclasses to add detail. */
    public String getRoleDescription() {
        return role.getLabel();
    }

    @Override
    public boolean authenticate(String rawPassword) {
        return active && PasswordUtil.verifyPassword(rawPassword, passwordHash);
    }

    public String getInitials() {
        if (fullName == null || fullName.trim().isEmpty()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    // ----- getters & setters -----

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    @Override
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Role getRole() { return role; }

    @Override
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    @Override
    public String toString() {
        return fullName + " (" + getRoleDescription() + ")";
    }
}

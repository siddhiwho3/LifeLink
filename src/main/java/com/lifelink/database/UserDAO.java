package com.lifelink.database;

import com.lifelink.enums.Gender;
import com.lifelink.enums.Role;
import com.lifelink.model.Admin;
import com.lifelink.model.Donor;
import com.lifelink.model.HospitalStaff;
import com.lifelink.model.User;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for the users table (+ joined donor / staff profile).
 * mapUser() is a small FACTORY: it builds the correct subclass (Donor, HospitalStaff, Admin)
 * from the role column, and the rest of the program just sees a User reference.
 */
public class UserDAO {

    static final String BASE_SELECT =
            "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.phone, u.role, "
          + "       u.is_active, u.created_at, u.last_login, "
          + "       d.donor_id, d.date_of_birth, d.gender, d.blood_group, d.address, d.city, "
          + "       d.last_donation_date, d.is_available, d.contact_consent, d.eligibility_status, d.screened_on, "
          + "       s.bank_id AS staff_bank_id, s.designation, b.name AS staff_bank_name, "
          + "       (SELECT COUNT(*) FROM donations dn WHERE dn.donor_id = d.donor_id AND dn.status = 'COMPLETED') AS total_donations "
          + "FROM users u "
          + "LEFT JOIN donors d ON d.user_id = u.user_id "
          + "LEFT JOIN hospital_staff s ON s.user_id = u.user_id "
          + "LEFT JOIN blood_banks b ON b.bank_id = s.bank_id ";

    /** Factory + mapper used by UserDAO and DonorDAO. */
    static User mapUser(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        User user;
        switch (role) {
            case DONOR: {
                Donor d = new Donor();
                d.setDonorId(rs.getInt("donor_id"));
                d.setDateOfBirth(DBHelper.getDate(rs, "date_of_birth"));
                String g = rs.getString("gender");
                d.setGender(g == null ? null : Gender.valueOf(g));
                d.setBloodGroup(DBHelper.getBloodGroup(rs, "blood_group"));
                d.setAddress(rs.getString("address"));
                d.setCity(rs.getString("city"));
                d.setLastDonationDate(DBHelper.getDate(rs, "last_donation_date"));
                d.setAvailable(rs.getBoolean("is_available"));
                d.setContactConsent(rs.getBoolean("contact_consent"));
                d.setEligibilityStatus(rs.getString("eligibility_status"));
                d.setScreenedOn(DBHelper.getDate(rs, "screened_on"));
                d.setTotalDonations(rs.getInt("total_donations"));
                user = d;
                break;
            }
            case STAFF: {
                HospitalStaff s = new HospitalStaff();
                s.setBankId(rs.getInt("staff_bank_id"));
                s.setBankName(rs.getString("staff_bank_name"));
                s.setDesignation(rs.getString("designation"));
                user = s;
                break;
            }
            default:
                user = new Admin();
        }
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(DBHelper.getDateTime(rs, "created_at"));
        user.setLastLogin(DBHelper.getDateTime(rs, "last_login"));
        return user;
    }

    public User findByUsernameOrEmail(String login) throws SQLException {
        return DBHelper.queryOne(BASE_SELECT + "WHERE u.username = ? OR u.email = ?",
                UserDAO::mapUser, login.toLowerCase(), login.toLowerCase());
    }

    public User findById(int userId) throws SQLException {
        return DBHelper.queryOne(BASE_SELECT + "WHERE u.user_id = ?", UserDAO::mapUser, userId);
    }

    public List<User> findByRole(Role role) throws SQLException {
        return DBHelper.query(BASE_SELECT + "WHERE u.role = ? ORDER BY u.full_name", UserDAO::mapUser, role);
    }

    public int insertUser(Connection c, User u) throws SQLException {
        return DBHelper.insert(c,
                "INSERT INTO users (username, password_hash, full_name, email, phone, role, is_active) VALUES (?,?,?,?,?,?,?)",
                u.getUsername(), u.getPasswordHash(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.isActive());
    }

    public void updateBasics(Connection c, User u) throws SQLException {
        DBHelper.update(c, "UPDATE users SET full_name = ?, email = ?, phone = ? WHERE user_id = ?",
                u.getFullName(), u.getEmail(), u.getPhone(), u.getUserId());
    }

    public void updatePassword(int userId, String hash) throws SQLException {
        DBHelper.update("UPDATE users SET password_hash = ? WHERE user_id = ?", hash, userId);
    }

    public void setActive(int userId, boolean active) throws SQLException {
        DBHelper.update("UPDATE users SET is_active = ? WHERE user_id = ?", active, userId);
    }

    public void updateLastLogin(int userId) throws SQLException {
        DBHelper.update("UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?", userId);
    }

    public boolean usernameExists(String username) throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM users WHERE username = ?", username) > 0;
    }

    /** excludeUserId lets a user keep their own e-mail when editing a profile. */
    public boolean emailExists(String email, int excludeUserId) throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM users WHERE email = ? AND user_id <> ?", email, excludeUserId) > 0;
    }

    public boolean phoneExists(String phone, int excludeUserId) throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM users WHERE phone = ? AND user_id <> ?", phone, excludeUserId) > 0;
    }

    // ----- staff profile -----

    public void insertStaffProfile(Connection c, int userId, int bankId, String designation) throws SQLException {
        DBHelper.update(c, "INSERT INTO hospital_staff (user_id, bank_id, designation) VALUES (?,?,?)",
                userId, bankId, designation);
    }

    public void updateStaffProfile(Connection c, int userId, int bankId, String designation) throws SQLException {
        DBHelper.update(c, "UPDATE hospital_staff SET bank_id = ?, designation = ? WHERE user_id = ?",
                bankId, designation, userId);
    }
}

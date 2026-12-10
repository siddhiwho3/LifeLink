package com.lifelink.service;

import com.lifelink.database.DBHelper;
import com.lifelink.database.UserDAO;
import com.lifelink.enums.Role;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.DuplicateDonorException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.model.HospitalStaff;
import com.lifelink.model.User;
import com.lifelink.utilities.PasswordUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Administrator management of staff accounts. */
public class StaffService {

    private final UserDAO userDAO = new UserDAO();
    private final AuditService audit = new AuditService();

    public List<HospitalStaff> getStaff() throws DataAccessException {
        try {
            List<HospitalStaff> list = new ArrayList<>();
            for (User u : userDAO.findByRole(Role.STAFF)) list.add((HospitalStaff) u);
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load staff.", e);
        }
    }

    public void createStaff(HospitalStaff s, String rawPassword) throws LifeLinkException {
        try {
            if (userDAO.usernameExists(s.getUsername())) throw new DuplicateDonorException("Username already taken.");
            if (userDAO.emailExists(s.getEmail(), 0)) throw new DuplicateDonorException("E-mail already registered.");
            if (userDAO.phoneExists(s.getPhone(), 0)) throw new DuplicateDonorException("Phone number already registered.");
            s.setPasswordHash(PasswordUtil.hashPassword(rawPassword));
            DBHelper.inTransaction(c -> {
                int id = userDAO.insertUser(c, s);
                s.setUserId(id);
                userDAO.insertStaffProfile(c, id, s.getBankId(), s.getDesignation());
                return id;
            });
        } catch (SQLException e) {
            throw new DataAccessException("Could not create staff account.", e);
        }
        audit.log("CREATE_STAFF", "USER", s.getUserId(), s.getUsername() + " @ bank #" + s.getBankId());
    }

    public void updateStaff(HospitalStaff s) throws LifeLinkException {
        try {
            if (userDAO.emailExists(s.getEmail(), s.getUserId())) throw new DuplicateDonorException("E-mail already registered.");
            if (userDAO.phoneExists(s.getPhone(), s.getUserId())) throw new DuplicateDonorException("Phone number already registered.");
            DBHelper.inTransaction(c -> {
                userDAO.updateBasics(c, s);
                userDAO.updateStaffProfile(c, s.getUserId(), s.getBankId(), s.getDesignation());
                return null;
            });
        } catch (SQLException e) {
            throw new DataAccessException("Could not update staff account.", e);
        }
        audit.log("UPDATE_STAFF", "USER", s.getUserId(), s.getUsername());
    }

    public void setActive(User u, boolean active) throws DataAccessException {
        try {
            userDAO.setActive(u.getUserId(), active);
        } catch (SQLException e) {
            throw new DataAccessException("Could not update account.", e);
        }
        u.setActive(active);
        audit.log(active ? "ACTIVATE_USER" : "DEACTIVATE_USER", "USER", u.getUserId(), u.getUsername());
    }

    public void resetPassword(User u, String newPassword) throws DataAccessException {
        try {
            userDAO.updatePassword(u.getUserId(), PasswordUtil.hashPassword(newPassword));
        } catch (SQLException e) {
            throw new DataAccessException("Could not reset password.", e);
        }
        audit.log("RESET_PASSWORD", "USER", u.getUserId(), u.getUsername());
    }
}

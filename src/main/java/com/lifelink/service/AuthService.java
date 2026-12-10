package com.lifelink.service;

import com.lifelink.database.DBHelper;
import com.lifelink.database.DonorDAO;
import com.lifelink.database.HistoryDAO;
import com.lifelink.database.UserDAO;
import com.lifelink.enums.NotificationType;
import com.lifelink.enums.Role;
import com.lifelink.exception.AuthenticationException;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.DuplicateDonorException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Donor;
import com.lifelink.model.EligibilityQuestionnaire;
import com.lifelink.model.User;
import com.lifelink.utilities.PasswordUtil;
import com.lifelink.utilities.Session;
import com.lifelink.utilities.Validator;

import java.sql.SQLException;
import java.time.LocalDate;

/** Login, logout, donor registration and password changes. */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final AuditService audit = new AuditService();
    private final NotificationService notifications = new NotificationService();

    /**
     * Authenticates and starts the session. Returns the concrete subclass
     * (Donor / HospitalStaff / Admin) behind a User reference.
     */
    public User login(String login, String password) throws LifeLinkException {
        User user;
        try {
            user = userDAO.findByUsernameOrEmail(login.trim());
        } catch (SQLException e) {
            throw new DataAccessException("Could not reach the database.", e);
        }
        if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password.");
        }
        if (!user.isActive()) {
            throw new AuthenticationException("This account has been deactivated. Please contact the administrator.");
        }
        try {
            userDAO.updateLastLogin(user.getUserId());
        } catch (SQLException ignored) {
            // last-login timestamp is non-critical
        }
        Session.start(user);
        audit.log("LOGIN", "USER", user.getUserId(), user.getUsername() + " signed in as " + user.getRole());
        return user;
    }

    public void logout() {
        User u = Session.getCurrentUser();
        if (u != null) {
            audit.log("LOGOUT", "USER", u.getUserId(), u.getUsername() + " signed out");
        }
        Session.end();
    }

    /**
     * Registers a new donor in ONE transaction (users + donors + donation_history).
     * The questionnaire answers are evaluated but never stored.
     */
    public Donor registerDonor(Donor donor, String rawPassword, boolean[] answers) throws LifeLinkException {
        // 1. preliminary eligibility (throws DonorNotEligibleException)
        EligibilityQuestionnaire.evaluate(answers, donor.getAge());

        // 2. duplicates (throws DuplicateDonorException)
        try {
            if (userDAO.usernameExists(donor.getUsername())) {
                throw new DuplicateDonorException("The username '" + donor.getUsername() + "' is already taken.");
            }
            if (userDAO.emailExists(donor.getEmail(), 0)) {
                throw new DuplicateDonorException("An account with this e-mail address already exists.");
            }
            if (userDAO.phoneExists(donor.getPhone(), 0)) {
                throw new DuplicateDonorException("An account with this phone number already exists.");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check for existing accounts.", e);
        }

        // 3. save
        donor.setPasswordHash(PasswordUtil.hashPassword(rawPassword));
        donor.setEligibilityStatus("PRELIM_ELIGIBLE");
        donor.setScreenedOn(LocalDate.now());
        try {
            DBHelper.inTransaction(c -> {
                int userId = userDAO.insertUser(c, donor);
                donor.setUserId(userId);
                int donorId = donorDAO.insert(c, donor);
                donor.setDonorId(donorId);
                historyDAO.insert(c, donorId, null, "REGISTERED",
                        "Registered as a " + donor.getBloodGroup() + " donor after preliminary screening");
                return donorId;
            });
        } catch (SQLException e) {
            throw new DataAccessException("Registration could not be saved.", e);
        }
        audit.log("REGISTER_DONOR", "DONOR", donor.getDonorId(), donor.getFullName() + " (" + donor.getBloodGroup() + ")");
        notifications.notifyRole(Role.ADMIN, "New donor registered",
                donor.getFullName() + " (" + donor.getBloodGroup() + ", " + donor.getCity() + ") joined LIFE-LINK.",
                NotificationType.INFO);
        notifications.notifyUser(donor.getUserId(), "Welcome to LIFE-LINK",
                "Thank you for registering as a donor. You can book a donation appointment from your dashboard. "
              + "Final eligibility is confirmed by medical staff at the blood bank.", NotificationType.SUCCESS);
        return donor;
    }

    public void changePassword(User user, String oldPassword, String newPassword, String confirm) throws LifeLinkException {
        if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            throw new ValidationException("Your current password is incorrect.");
        }
        Validator.validatePassword(newPassword, confirm);
        String hash = PasswordUtil.hashPassword(newPassword);
        try {
            userDAO.updatePassword(user.getUserId(), hash);
        } catch (SQLException e) {
            throw new DataAccessException("Could not update password.", e);
        }
        user.setPasswordHash(hash);
        audit.log("CHANGE_PASSWORD", "USER", user.getUserId(), "Password changed");
    }
}

package com.lifelink.service;

import com.lifelink.database.DBHelper;
import com.lifelink.database.DonorDAO;
import com.lifelink.database.HistoryDAO;
import com.lifelink.database.UserDAO;
import com.lifelink.enums.BloodGroup;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.DuplicateDonorException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.model.Donor;
import com.lifelink.model.DonationHistoryEntry;
import com.lifelink.utilities.StringUtils;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Donor operations.
 * Demonstrates METHOD OVERLOADING: four searchDonors(...) methods with different parameter lists.
 */
public class DonorService {

    private final DonorDAO donorDAO = new DonorDAO();
    private final UserDAO userDAO = new UserDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final AuditService audit = new AuditService();

    // ------------------- overloaded search methods -------------------

    /** Search by blood group. */
    public List<Donor> searchDonors(BloodGroup group) throws DataAccessException {
        try {
            return donorDAO.findByBloodGroup(group);
        } catch (SQLException e) {
            throw new DataAccessException("Donor search failed.", e);
        }
    }

    /** Search by blood group AND location (city). */
    public List<Donor> searchDonors(BloodGroup group, String city) throws DataAccessException {
        if (StringUtils.isBlank(city)) return searchDonors(group);
        try {
            return donorDAO.findByBloodGroupAndCity(group, city);
        } catch (SQLException e) {
            throw new DataAccessException("Donor search failed.", e);
        }
    }

    /** Search by donor ID. Returns null when not found. */
    public Donor searchDonors(int donorId) throws DataAccessException {
        try {
            return donorDAO.findByDonorId(donorId);
        } catch (SQLException e) {
            throw new DataAccessException("Donor search failed.", e);
        }
    }

    /**
     * Free-text search over name, city, e-mail, phone, blood group or "D-12" style ID.
     * Uses an Iterator over the ArrayList and String handling methods.
     */
    public List<Donor> searchDonors(String keyword) throws DataAccessException {
        List<Donor> all = getAllDonors();
        if (StringUtils.isBlank(keyword)) return all;
        String k = keyword.trim();
        String digits = StringUtils.normalizePhone(k);
        List<Donor> matches = new ArrayList<>();
        Iterator<Donor> it = all.iterator();
        while (it.hasNext()) {
            Donor d = it.next();
            boolean hit = StringUtils.containsIgnoreCase(d.getFullName(), k)
                    || StringUtils.containsIgnoreCase(d.getCity(), k)
                    || StringUtils.containsIgnoreCase(d.getEmail(), k)
                    || d.getBloodGroup().getLabel().equalsIgnoreCase(k)
                    || ("D-" + d.getDonorId()).equalsIgnoreCase(k)
                    || (digits.length() >= 4 && d.getPhone() != null && d.getPhone().contains(digits));
            if (hit) matches.add(d);
        }
        return matches;
    }

    // ------------------- other operations -------------------

    public List<Donor> getAllDonors() throws DataAccessException {
        try {
            return donorDAO.findAll();
        } catch (SQLException e) {
            throw new DataAccessException("Could not load donors.", e);
        }
    }

    /**
     * Donors who volunteered to be contacted and whose group is preliminarily compatible with
     * the recipient group. Final compatibility is decided by medical professionals.
     */
    public List<Donor> getContactableDonors(BloodGroup recipientGroup, String city) throws DataAccessException {
        try {
            return donorDAO.findContactable(recipientGroup == null ? null : recipientGroup.compatibleDonorGroups(), city);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load available donors.", e);
        }
    }

    public void updateProfile(Donor donor) throws LifeLinkException {
        try {
            if (userDAO.emailExists(donor.getEmail(), donor.getUserId())) {
                throw new DuplicateDonorException("Another account already uses this e-mail address.");
            }
            if (userDAO.phoneExists(donor.getPhone(), donor.getUserId())) {
                throw new DuplicateDonorException("Another account already uses this phone number.");
            }
            DBHelper.inTransaction(c -> {
                userDAO.updateBasics(c, donor);
                donorDAO.update(c, donor);
                historyDAO.insert(c, donor.getDonorId(), null, "PROFILE_UPDATED", "Profile details updated");
                return null;
            });
        } catch (SQLException e) {
            throw new DataAccessException("Could not save profile.", e);
        }
        audit.log("UPDATE_PROFILE", "DONOR", donor.getDonorId(), "Donor profile updated");
    }

    public void setAvailability(Donor donor, boolean available, boolean consent) throws DataAccessException {
        try {
            donorDAO.setAvailability(donor.getDonorId(), available, consent);
            historyDAO.insert(donor.getDonorId(), null, "AVAILABILITY_CHANGED",
                    (available ? "Marked available" : "Marked unavailable")
                    + (consent ? " · open to contact" : " · not open to contact"));
        } catch (SQLException e) {
            throw new DataAccessException("Could not update availability.", e);
        }
        donor.setAvailable(available);
        donor.setContactConsent(consent);
        audit.log("SET_AVAILABILITY", "DONOR", donor.getDonorId(), "available=" + available + ", consent=" + consent);
    }

    public List<DonationHistoryEntry> getHistory(int donorId) throws DataAccessException {
        try {
            return historyDAO.findByDonor(donorId);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load history.", e);
        }
    }

    /** Admin: activate / deactivate a donor account (soft delete keeps donation records intact). */
    public void setAccountActive(Donor donor, boolean active) throws DataAccessException {
        try {
            userDAO.setActive(donor.getUserId(), active);
        } catch (SQLException e) {
            throw new DataAccessException("Could not update account.", e);
        }
        donor.setActive(active);
        audit.log(active ? "ACTIVATE_DONOR" : "DEACTIVATE_DONOR", "DONOR", donor.getDonorId(), donor.getFullName());
    }
}

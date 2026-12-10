package com.lifelink.database;

import com.lifelink.enums.BloodGroup;
import com.lifelink.model.Donor;
import com.lifelink.model.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** CRUD for donor profiles (joined with users). */
public class DonorDAO {

    private static final String DONOR_SELECT = UserDAO.BASE_SELECT + "WHERE u.role = 'DONOR' ";

    private static List<Donor> toDonors(List<User> users) {
        List<Donor> donors = new ArrayList<>();
        for (User u : users) donors.add((Donor) u);   // safe: query is filtered to DONOR role
        return donors;
    }

    public int insert(Connection c, Donor d) throws SQLException {
        return DBHelper.insert(c,
                "INSERT INTO donors (user_id, date_of_birth, gender, blood_group, address, city, last_donation_date, "
              + "is_available, contact_consent, eligibility_status, screened_on) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                d.getUserId(), d.getDateOfBirth(), d.getGender(), d.getBloodGroup(), d.getAddress(), d.getCity(),
                d.getLastDonationDate(), d.isAvailable(), d.isContactConsent(), d.getEligibilityStatus(), d.getScreenedOn());
    }

    public void update(Connection c, Donor d) throws SQLException {
        DBHelper.update(c,
                "UPDATE donors SET date_of_birth = ?, gender = ?, address = ?, city = ?, last_donation_date = ?, "
              + "is_available = ?, contact_consent = ? WHERE donor_id = ?",
                d.getDateOfBirth(), d.getGender(), d.getAddress(), d.getCity(), d.getLastDonationDate(),
                d.isAvailable(), d.isContactConsent(), d.getDonorId());
    }

    public List<Donor> findAll() throws SQLException {
        return toDonors(DBHelper.query(DONOR_SELECT + "ORDER BY u.full_name", UserDAO::mapUser));
    }

    public Donor findByDonorId(int donorId) throws SQLException {
        User u = DBHelper.queryOne(DONOR_SELECT + "AND d.donor_id = ?", UserDAO::mapUser, donorId);
        return (Donor) u;
    }

    public List<Donor> findByBloodGroup(BloodGroup group) throws SQLException {
        return toDonors(DBHelper.query(DONOR_SELECT + "AND d.blood_group = ? ORDER BY u.full_name",
                UserDAO::mapUser, group));
    }

    public List<Donor> findByBloodGroupAndCity(BloodGroup group, String city) throws SQLException {
        return toDonors(DBHelper.query(DONOR_SELECT + "AND d.blood_group = ? AND LOWER(d.city) = LOWER(?) ORDER BY u.full_name",
                UserDAO::mapUser, group, city.trim()));
    }

    /** Active donors who are available AND consented to be contacted, among the given groups. */
    public List<Donor> findContactable(List<BloodGroup> groups, String city) throws SQLException {
        List<Donor> all = toDonors(DBHelper.query(
                DONOR_SELECT + "AND u.is_active = 1 AND d.is_available = 1 AND d.contact_consent = 1 ORDER BY d.city, u.full_name",
                UserDAO::mapUser));
        List<Donor> result = new ArrayList<>();
        for (Donor d : all) {
            boolean groupOk = groups == null || groups.contains(d.getBloodGroup());
            boolean cityOk = city == null || city.trim().isEmpty() || city.trim().equalsIgnoreCase(d.getCity());
            if (groupOk && cityOk) result.add(d);
        }
        return result;
    }

    public void setAvailability(int donorId, boolean available, boolean consent) throws SQLException {
        DBHelper.update("UPDATE donors SET is_available = ?, contact_consent = ? WHERE donor_id = ?",
                available, consent, donorId);
    }

    public void updateLastDonation(Connection c, int donorId, LocalDate date) throws SQLException {
        DBHelper.update(c,
                "UPDATE donors SET last_donation_date = ? WHERE donor_id = ? AND (last_donation_date IS NULL OR last_donation_date < ?)",
                date, donorId, date);
    }

    public int countActive() throws SQLException {
        return DBHelper.queryInt("SELECT COUNT(*) FROM donors d JOIN users u ON u.user_id = d.user_id WHERE u.is_active = 1");
    }
}

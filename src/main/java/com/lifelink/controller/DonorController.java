package com.lifelink.controller;

import com.lifelink.enums.AppointmentStatus;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.enums.Gender;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.UnauthorizedAccessException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Appointment;
import com.lifelink.model.BloodBank;
import com.lifelink.model.Donor;
import com.lifelink.model.DonationHistoryEntry;
import com.lifelink.service.AppointmentService;
import com.lifelink.service.DonorService;
import com.lifelink.utilities.StringUtils;
import com.lifelink.utilities.Validator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Donor self-service and donor look-ups by staff / admin. */
public class DonorController extends BaseController {

    private final DonorService donorService = new DonorService();
    private final AppointmentService appointmentService = new AppointmentService();

    private Donor requireDonor() throws UnauthorizedAccessException {
        if (!(currentUser() instanceof Donor)) throw new UnauthorizedAccessException("Donor account required.");
        return (Donor) currentUser();
    }

    public Donor reloadCurrentDonor() throws LifeLinkException {
        Donor me = requireDonor();
        Donor fresh = donorService.searchDonors(me.getDonorId());
        if (fresh != null) {
            // keep the session object in sync
            me.setLastDonationDate(fresh.getLastDonationDate());
            me.setTotalDonations(fresh.getTotalDonations());
            me.setAvailable(fresh.isAvailable());
            me.setContactConsent(fresh.isContactConsent());
        }
        return me;
    }

    public void updateProfile(String fullName, String email, String phone, LocalDate dob, Gender gender,
                              String address, String city) throws LifeLinkException {
        Donor me = requireDonor();
        String name = Validator.validateName(fullName, "Full name");
        String mail = Validator.validateEmail(email);
        String ph = Validator.validatePhone(phone);
        Validator.requireNotFuture(dob, "Date of birth");
        Validator.requireSelection(gender, "a gender");
        String addr = Validator.requireText(address, "Address");
        String c = Validator.validateCity(city);
        int age = java.time.Period.between(dob, LocalDate.now()).getYears();
        if (age < 16 || age > 100) throw new ValidationException("Please check the date of birth.");

        // apply to a copy-like update; on failure the session object is restored
        String[] old = {me.getFullName(), me.getEmail(), me.getPhone(), me.getAddress(), me.getCity()};
        LocalDate oldDob = me.getDateOfBirth();
        Gender oldGender = me.getGender();
        me.setFullName(name); me.setEmail(mail); me.setPhone(ph);
        me.setDateOfBirth(dob); me.setGender(gender); me.setAddress(addr); me.setCity(c);
        try {
            donorService.updateProfile(me);
        } catch (LifeLinkException e) {
            me.setFullName(old[0]); me.setEmail(old[1]); me.setPhone(old[2]); me.setAddress(old[3]); me.setCity(old[4]);
            me.setDateOfBirth(oldDob); me.setGender(oldGender);
            throw e;
        }
    }

    public void setAvailability(boolean available, boolean consent) throws LifeLinkException {
        donorService.setAvailability(requireDonor(), available, consent);
    }

    public List<DonationHistoryEntry> myHistory() throws LifeLinkException {
        return donorService.getHistory(requireDonor().getDonorId());
    }

    public List<Appointment> myAppointments() throws LifeLinkException {
        return appointmentService.list(null, requireDonor().getDonorId(), null);
    }

    public Appointment bookAppointment(BloodBank bank, LocalDateTime when, String notes) throws LifeLinkException {
        Donor me = reloadCurrentDonor();
        return appointmentService.book(me, bank, when, StringUtils.isBlank(notes) ? null : notes.trim());
    }

    public void cancelMyAppointment(Appointment a) throws LifeLinkException {
        Donor me = requireDonor();
        if (a.getDonorId() != me.getDonorId()) throw new UnauthorizedAccessException("This is not your appointment.");
        appointmentService.changeStatus(a, AppointmentStatus.CANCELLED);
    }

    // -------- look-ups for staff/admin (overloaded search passes straight through) --------

    public List<Donor> search(String keyword) throws LifeLinkException {
        requirePermission(Feature.MANAGE_DONORS);
        return donorService.searchDonors(keyword);
    }

    public List<Donor> search(BloodGroup group, String city) throws LifeLinkException {
        requirePermission(Feature.MANAGE_DONORS);
        return donorService.searchDonors(group, city);
    }

    /** Used by staff when recording a walk-in donation: find by "D-12" / "12" or keyword. */
    public List<Donor> findForDonation(String text) throws LifeLinkException {
        requirePermission(Feature.DONATIONS);
        String t = StringUtils.trimToEmpty(text);
        String idPart = t.toUpperCase().startsWith("D-") ? t.substring(2) : t;
        if (idPart.matches("\\d{1,9}")) {
            Donor d = donorService.searchDonors(Integer.parseInt(idPart));
            return d == null ? java.util.Collections.<Donor>emptyList() : java.util.Collections.singletonList(d);
        }
        return donorService.searchDonors(t);
    }

    public List<Donor> contactableDonors(BloodGroup recipient, String city) throws LifeLinkException {
        requirePermission(Feature.DONOR_DIRECTORY);
        return donorService.getContactableDonors(recipient, city);
    }

    public void setAccountActive(Donor d, boolean active) throws LifeLinkException {
        requireAdmin();
        donorService.setAccountActive(d, active);
    }

    public List<DonationHistoryEntry> historyOf(Donor d) throws LifeLinkException {
        requirePermission(Feature.MANAGE_DONORS);
        return donorService.getHistory(d.getDonorId());
    }
}

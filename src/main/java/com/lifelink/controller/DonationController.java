package com.lifelink.controller;

import com.lifelink.enums.AppointmentStatus;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.DonationStatus;
import com.lifelink.enums.Feature;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.UnauthorizedAccessException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Appointment;
import com.lifelink.model.Donation;
import com.lifelink.model.Donor;
import com.lifelink.service.AppointmentService;
import com.lifelink.service.DonationService;
import com.lifelink.utilities.Validator;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/** Donations and appointments from the blood bank side, plus donor receipts. */
public class DonationController extends BaseController {

    private final DonationService donationService = new DonationService();
    private final AppointmentService appointmentService = new AppointmentService();

    public Donation record(Donor donor, Integer bankId, LocalDate date, String volumeText, DonationStatus status,
                           String notes, Appointment appointment, String storageLocation, String shelfLifeText)
            throws LifeLinkException {
        requirePermission(Feature.DONATIONS);
        Validator.requireSelection(donor, "a donor");
        Validator.requireSelection(status, "the donation outcome");
        Integer scope = bankScope();
        int bank = scope != null ? scope : (bankId == null ? 0 : bankId);
        if (bank == 0) throw new ValidationException("Please select the blood bank.");
        if (status != DonationStatus.COMPLETED && status != DonationStatus.DEFERRED) {
            throw new ValidationException("Record the visit as Completed or Deferred.");
        }
        Donation d = new Donation();
        d.setDonorId(donor.getDonorId());
        d.setBankId(bank);
        d.setDonationDate(date);
        d.setStatus(status);
        d.setNotes(notes == null || notes.trim().isEmpty() ? null : notes.trim());
        d.setRecordedBy(currentUser().getUserId());
        d.setAppointmentId(appointment == null ? null : appointment.getAppointmentId());
        int shelfLife = 35;
        if (status == DonationStatus.COMPLETED) {
            d.setVolumeMl(Validator.parsePositiveInt(volumeText, "Volume (ml)", 1, 1000));
            shelfLife = Validator.parsePositiveInt(shelfLifeText, "Shelf life (days)", 1, 365);
        }
        return donationService.recordDonation(d, storageLocation, shelfLife);
    }

    public List<Donation> list(LocalDate from, LocalDate to, BloodGroup group) throws LifeLinkException {
        requirePermission(Feature.DONATIONS);
        return donationService.getDonations(bankScope(), null, from, to, group);
    }

    /** Donors can only see their own donations. */
    public List<Donation> myDonations() throws LifeLinkException {
        if (!(currentUser() instanceof Donor)) throw new UnauthorizedAccessException("Donor account required.");
        return donationService.getDonations(null, ((Donor) currentUser()).getDonorId(), null, null, null);
    }

    public String receiptText(Donation d) throws LifeLinkException {
        checkReceiptAccess(d);
        return donationService.generateReceipt(d);
    }

    public File saveReceipt(Donation d, File file) throws LifeLinkException {
        checkReceiptAccess(d);
        return donationService.saveReceipt(d, file);
    }

    private void checkReceiptAccess(Donation d) throws UnauthorizedAccessException {
        if (currentUser() instanceof Donor) {
            if (((Donor) currentUser()).getDonorId() != d.getDonorId()) {
                throw new UnauthorizedAccessException("You can only view your own receipts.");
            }
        } else {
            requirePermission(Feature.DONATIONS);
        }
    }

    public List<Appointment> appointments(AppointmentStatus status) throws LifeLinkException {
        requirePermission(Feature.APPOINTMENTS);
        return appointmentService.list(bankScope(), null, status);
    }

    public void setAppointmentStatus(Appointment a, AppointmentStatus status) throws LifeLinkException {
        requirePermission(Feature.APPOINTMENTS);
        requireBankAccess(a.getBankId());
        appointmentService.changeStatus(a, status);
    }
}

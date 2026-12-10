package com.lifelink.service;

import com.lifelink.database.AppointmentDAO;
import com.lifelink.database.HistoryDAO;
import com.lifelink.enums.AppointmentStatus;
import com.lifelink.enums.NotificationType;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.DonorNotEligibleException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Appointment;
import com.lifelink.model.BloodBank;
import com.lifelink.model.Donor;
import com.lifelink.utilities.DateUtil;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** Scheduling and tracking donation appointments. */
public class AppointmentService {

    public static final int OPEN_HOUR = 8;
    public static final int CLOSE_HOUR = 18;

    private final AppointmentDAO dao = new AppointmentDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final AuditService audit = new AuditService();
    private final NotificationService notifications = new NotificationService();

    public Appointment book(Donor donor, BloodBank bank, LocalDateTime when, String notes) throws LifeLinkException {
        if (bank == null) throw new ValidationException("Please choose a blood bank.");
        if (when == null || when.isBefore(LocalDateTime.now().plusHours(1))) {
            throw new ValidationException("Appointments must be at least one hour from now.");
        }
        if (when.isAfter(LocalDateTime.now().plusDays(90))) {
            throw new ValidationException("Appointments can be booked up to 90 days ahead.");
        }
        if (when.getHour() < OPEN_HOUR || when.getHour() >= CLOSE_HOUR) {
            throw new ValidationException("Blood banks accept appointments between " + OPEN_HOUR + ":00 and " + CLOSE_HOUR + ":00.");
        }
        if (donor.getLastDonationDate() != null && when.toLocalDate().isBefore(donor.getNextReminderDate())) {
            throw new DonorNotEligibleException("Your last recorded donation was on " + DateUtil.format(donor.getLastDonationDate())
                    + ". Please choose a date on or after " + DateUtil.format(donor.getNextReminderDate()) + ".");
        }
        try {
            if (dao.hasScheduledOn(donor.getDonorId(), when.toLocalDate())) {
                throw new ValidationException("You already have an appointment on that day.");
            }
            Appointment a = new Appointment();
            a.setDonorId(donor.getDonorId());
            a.setBankId(bank.getBankId());
            a.setAppointmentTime(when);
            a.setNotes(notes);
            a.setAppointmentId(dao.insert(a));
            historyDAO.insert(donor.getDonorId(), null, "APPOINTMENT_BOOKED",
                    "Appointment at " + bank.getName() + " on " + DateUtil.format(when));
            audit.log("BOOK_APPOINTMENT", "APPOINTMENT", a.getAppointmentId(), donor.getFullName() + " @ " + bank.getName());
            notifications.notifyBankStaff(bank.getBankId(), "New appointment",
                    donor.getFullName() + " (" + donor.getBloodGroup() + ") booked " + DateUtil.format(when) + ".",
                    NotificationType.INFO);
            return a;
        } catch (SQLException e) {
            throw new DataAccessException("Could not book appointment.", e);
        }
    }

    public void changeStatus(Appointment a, AppointmentStatus status) throws LifeLinkException {
        if (a.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new ValidationException("Only scheduled appointments can be changed.");
        }
        try {
            dao.updateStatus(a.getAppointmentId(), status);
            historyDAO.insert(a.getDonorId(), null, "APPOINTMENT_" + status.name(),
                    "Appointment on " + DateUtil.format(a.getAppointmentTime()) + " marked " + status.getLabel());
        } catch (SQLException e) {
            throw new DataAccessException("Could not update appointment.", e);
        }
        a.setStatus(status);
        audit.log("APPOINTMENT_" + status.name(), "APPOINTMENT", a.getAppointmentId(), a.getDonorName());
    }

    public List<Appointment> list(Integer bankId, Integer donorId, AppointmentStatus status) throws DataAccessException {
        try {
            return dao.find(bankId, donorId, status);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load appointments.", e);
        }
    }
}

package com.lifelink.service;

import com.lifelink.database.AppointmentDAO;
import com.lifelink.database.DBHelper;
import com.lifelink.database.DonationDAO;
import com.lifelink.database.DonorDAO;
import com.lifelink.database.HistoryDAO;
import com.lifelink.enums.AppointmentStatus;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.DonationStatus;
import com.lifelink.enums.NotificationType;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.InvalidDonationException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.model.BloodUnit;
import com.lifelink.model.Donation;
import com.lifelink.model.Donor;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.DateUtil;
import com.lifelink.utilities.FileExporter;
import com.lifelink.utilities.StringUtils;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Recording donations, linking them to inventory, and generating receipts. */
public class DonationService {

    private final DonationDAO donationDAO = new DonationDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final AuditService audit = new AuditService();
    private final NotificationService notifications = new NotificationService();

    /**
     * Records a donation in ONE transaction:
     *  1. donations row (+ receipt number)
     *  2. if COMPLETED: new AVAILABLE blood_inventory unit linked to the donation
     *  3. donor's last donation date
     *  4. donation_history entry
     *  5. linked appointment marked COMPLETED
     */
    public Donation recordDonation(Donation d, String storageLocation, int shelfLifeDays) throws LifeLinkException {
        Donor donor;
        try {
            donor = donorDAO.findByDonorId(d.getDonorId());
        } catch (SQLException e) {
            throw new DataAccessException("Could not load donor.", e);
        }
        if (donor == null) throw new InvalidDonationException("Donor not found.");
        if (!donor.isActive()) throw new InvalidDonationException("This donor account is deactivated.");
        if (d.getDonationDate() == null || d.getDonationDate().isAfter(LocalDate.now())) {
            throw new InvalidDonationException("Donation date cannot be empty or in the future.");
        }
        if (d.getDonationDate().isBefore(LocalDate.now().minusDays(30))) {
            throw new InvalidDonationException("Donations older than 30 days cannot be recorded here.");
        }
        if (d.getStatus() == DonationStatus.COMPLETED) {
            if (d.getVolumeMl() < AppConfig.MIN_DONATION_VOLUME_ML || d.getVolumeMl() > AppConfig.MAX_DONATION_VOLUME_ML) {
                throw new InvalidDonationException("Collected volume must be between " + AppConfig.MIN_DONATION_VOLUME_ML
                        + " and " + AppConfig.MAX_DONATION_VOLUME_ML + " ml.");
            }
            if (shelfLifeDays < 1 || shelfLifeDays > 365) {
                throw new InvalidDonationException("Shelf life must be between 1 and 365 days.");
            }
            LocalDate last = donor.getLastDonationDate();
            if (last != null && !d.getDonationDate().isBefore(last)
                    && ChronoUnit.DAYS.between(last, d.getDonationDate()) < AppConfig.DONATION_INTERVAL_DAYS) {
                throw new InvalidDonationException("Records show this donor's last donation on " + DateUtil.format(last)
                        + ". Whole-blood donations are normally spaced at least " + AppConfig.DONATION_INTERVAL_DAYS
                        + " days apart — please check with the medical officer and the date entered.");
            }
        } else {
            d.setVolumeMl(0);
        }
        d.setBloodGroup(donor.getBloodGroup());
        d.setDonorName(donor.getFullName());

        try {
            DBHelper.inTransaction(c -> {
                int donationId = donationDAO.insert(c, d);
                if (d.getStatus() == DonationStatus.COMPLETED) {
                    BloodUnit unit = new BloodUnit(d.getBankId(), donor.getBloodGroup(), d.getVolumeMl(),
                            d.getDonationDate(), d.getDonationDate().plusDays(shelfLifeDays),
                            StringUtils.isBlank(storageLocation) ? "Main refrigerator" : storageLocation.trim());
                    unit.setDonationId(donationId);
                    InventoryManager.getInstance().addUnit(c, unit);
                    d.setUnitCode(unit.getUnitCode());
                    donorDAO.updateLastDonation(c, d.getDonorId(), d.getDonationDate());
                    historyDAO.insert(c, d.getDonorId(), donationId, "DONATION_COMPLETED",
                            d.getVolumeMl() + " ml donated · receipt " + d.getReceiptNo() + " · unit " + unit.getUnitCode());
                } else {
                    historyDAO.insert(c, d.getDonorId(), donationId, "DONATION_" + d.getStatus().name(),
                            "Visit recorded as " + d.getStatus().getLabel()
                          + (StringUtils.isBlank(d.getNotes()) ? "" : " — " + d.getNotes()));
                }
                if (d.getAppointmentId() != null) {
                    appointmentDAO.updateStatus(c, d.getAppointmentId(), AppointmentStatus.COMPLETED);
                }
                return donationId;
            });
        } catch (SQLException e) {
            throw new DataAccessException("Donation could not be recorded (all changes rolled back).", e);
        }

        InventoryManager.getInstance().refreshCache();
        audit.log("RECORD_DONATION", "DONATION", d.getDonationId(),
                d.getReceiptNo() + " · " + donor.getFullName() + " · " + d.getStatus());
        if (d.getStatus() == DonationStatus.COMPLETED) {
            notifications.notifyUser(donor.getUserId(), "Thank you for donating!",
                    "Your donation on " + DateUtil.format(d.getDonationDate()) + " was recorded (receipt " + d.getReceiptNo()
                  + "). You can download your receipt from Donation History.", NotificationType.SUCCESS);
        }
        try {
            Donation full = donationDAO.findById(d.getDonationId());   // includes bank name + unit code
            return full != null ? full : d;
        } catch (SQLException e) {
            return d;
        }
    }

    public List<Donation> getDonations(Integer bankId, Integer donorId, LocalDate from, LocalDate to, BloodGroup group)
            throws DataAccessException {
        try {
            return donationDAO.find(bankId, donorId, from, to, group);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load donations.", e);
        }
    }

    /** Builds a plain-text donation receipt. */
    public String generateReceipt(Donation d) {
        String line = StringUtils.repeat('=', 56);
        String thin = StringUtils.repeat('-', 56);
        StringBuilder sb = new StringBuilder();
        sb.append(line).append('\n');
        sb.append("                 LIFE-LINK DONATION RECEIPT\n");
        sb.append("        Every Drop Counts. Every Donor Matters.\n");
        sb.append(line).append('\n');
        sb.append(StringUtils.padRight("Receipt No:", 20)).append(d.getReceiptNo()).append('\n');
        sb.append(StringUtils.padRight("Date:", 20)).append(DateUtil.format(d.getDonationDate())).append('\n');
        sb.append(StringUtils.padRight("Donor:", 20)).append(d.getDonorName()).append(" (D-").append(d.getDonorId()).append(")\n");
        sb.append(StringUtils.padRight("Blood Group:", 20)).append(d.getBloodGroup()).append('\n');
        sb.append(StringUtils.padRight("Blood Bank:", 20)).append(d.getBankName()).append('\n');
        sb.append(StringUtils.padRight("Status:", 20)).append(d.getStatus()).append('\n');
        if (d.getStatus() == DonationStatus.COMPLETED) {
            sb.append(StringUtils.padRight("Volume:", 20)).append(d.getVolumeMl()).append(" ml\n");
            sb.append(StringUtils.padRight("Unit Code:", 20)).append(d.getUnitCode() == null ? "—" : d.getUnitCode()).append('\n');
        }
        sb.append(thin).append('\n');
        sb.append("Thank you for your generous gift. Your donation helps\n");
        sb.append("hospitals respond when every minute matters.\n");
        sb.append(thin).append('\n');
        sb.append("This receipt is an acknowledgement of a donation record in\n");
        sb.append("an academic demonstration system. It is not a medical\n");
        sb.append("document. Generated: ").append(DateUtil.format(java.time.LocalDateTime.now())).append('\n');
        sb.append(line).append('\n');
        return sb.toString();
    }

    /** Saves a receipt using buffered file output. */
    public File saveReceipt(Donation d, File target) throws DataAccessException {
        try {
            FileExporter.writeText(generateReceipt(d), target);
            return target;
        } catch (IOException e) {
            throw new DataAccessException("Could not save receipt.", e);
        }
    }
}

package com.lifelink.controller;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.AuditLog;
import com.lifelink.model.BloodBank;
import com.lifelink.model.DashboardStats;
import com.lifelink.model.Hospital;
import com.lifelink.model.HospitalStaff;
import com.lifelink.service.AuditService;
import com.lifelink.service.BackupService;
import com.lifelink.service.FacilityService;
import com.lifelink.service.StaffService;
import com.lifelink.service.StatsService;
import com.lifelink.utilities.StringUtils;
import com.lifelink.utilities.Validator;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Administrator-only functions + dashboard data. */
public class AdminController extends BaseController {

    private final FacilityService facilities = new FacilityService();
    private final StaffService staffService = new StaffService();
    private final StatsService stats = new StatsService();
    private final AuditService audit = new AuditService();
    private final BackupService backup = new BackupService();

    // ---------------- dashboard data (admin: all banks, staff: own bank) ----------------

    public DashboardStats dashboardStats() throws LifeLinkException {
        return stats.getStats(bankScope());
    }

    public Map<String, Integer> monthlyDonations(LocalDate from, LocalDate to, BloodGroup g) throws LifeLinkException {
        return stats.monthlyDonations(from, to, bankScope(), g);
    }

    public Map<String, Integer> monthlyWastage(LocalDate from, LocalDate to, BloodGroup g) throws LifeLinkException {
        return stats.monthlyWastage(from, to, bankScope(), g);
    }

    public Map<UrgencyLevel, Integer> requestsByUrgency(LocalDate from, LocalDate to, BloodGroup g) throws LifeLinkException {
        return stats.requestsByUrgency(from, to, g);
    }

    // ---------------- facilities ----------------

    public List<Hospital> hospitals() throws LifeLinkException {
        return facilities.getHospitals();
    }

    public List<BloodBank> banks(boolean activeOnly) throws LifeLinkException {
        return facilities.getBanks(activeOnly);
    }

    public void saveHospital(Hospital h, String name, String address, String city, String phone, String email)
            throws LifeLinkException {
        requireAdmin();
        h.setName(Validator.requireText(name, "Hospital name"));
        h.setAddress(Validator.requireText(address, "Address"));
        h.setCity(Validator.validateCity(city));
        h.setPhone(Validator.validatePhone(phone));
        h.setEmail(StringUtils.isBlank(email) ? null : Validator.validateEmail(email));
        facilities.saveHospital(h);
    }

    public void deleteHospital(Hospital h) throws LifeLinkException {
        requireAdmin();
        facilities.deleteHospital(h);
    }

    public void saveBank(BloodBank b, String name, Hospital hospital, String address, String city, String phone,
                         String email, String license, boolean active) throws LifeLinkException {
        requireAdmin();
        b.setName(Validator.requireText(name, "Blood bank name"));
        b.setHospitalId(hospital == null ? null : hospital.getHospitalId());
        b.setAddress(Validator.requireText(address, "Address"));
        b.setCity(Validator.validateCity(city));
        b.setPhone(Validator.validatePhone(phone));
        b.setEmail(StringUtils.isBlank(email) ? null : Validator.validateEmail(email));
        String lic = Validator.requireText(license, "Licence number").toUpperCase();
        if (!lic.matches("[A-Z0-9/-]{4,40}")) throw new ValidationException("Licence number may contain letters, digits, '/' and '-'.");
        b.setLicenseNo(lic);
        b.setActive(active);
        facilities.saveBank(b);
    }

    // ---------------- staff ----------------

    public List<HospitalStaff> staff() throws LifeLinkException {
        requirePermission(Feature.MANAGE_STAFF);
        return staffService.getStaff();
    }

    public void createStaff(String fullName, String username, String email, String phone, String password,
                            BloodBank bank, String designation) throws LifeLinkException {
        requireAdmin();
        HospitalStaff s = new HospitalStaff();
        s.setFullName(Validator.validateName(fullName, "Full name"));
        s.setUsername(Validator.validateUsername(username));
        s.setEmail(Validator.validateEmail(email));
        s.setPhone(Validator.validatePhone(phone));
        Validator.validatePassword(password, null);
        Validator.requireSelection(bank, "a blood bank");
        s.setBankId(bank.getBankId());
        s.setDesignation(StringUtils.isBlank(designation) ? "Blood Bank Officer" : designation.trim());
        staffService.createStaff(s, password);
    }

    public void updateStaff(HospitalStaff s, String fullName, String email, String phone, BloodBank bank,
                            String designation) throws LifeLinkException {
        requireAdmin();
        s.setFullName(Validator.validateName(fullName, "Full name"));
        s.setEmail(Validator.validateEmail(email));
        s.setPhone(Validator.validatePhone(phone));
        Validator.requireSelection(bank, "a blood bank");
        s.setBankId(bank.getBankId());
        s.setDesignation(StringUtils.isBlank(designation) ? "Blood Bank Officer" : designation.trim());
        staffService.updateStaff(s);
    }

    public void setStaffActive(HospitalStaff s, boolean active) throws LifeLinkException {
        requireAdmin();
        staffService.setActive(s, active);
    }

    public void resetStaffPassword(HospitalStaff s, String newPassword) throws LifeLinkException {
        requireAdmin();
        Validator.validatePassword(newPassword, null);
        staffService.resetPassword(s, newPassword);
    }

    // ---------------- audit / backup ----------------

    public List<AuditLog> auditLogs(LocalDate from, LocalDate to, String keyword) throws LifeLinkException {
        requirePermission(Feature.AUDIT_LOGS);
        return audit.search(from, to, keyword);
    }

    public File backup() throws LifeLinkException {
        requireAdmin();
        return backup.createBackup();
    }
}

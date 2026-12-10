package com.lifelink.controller;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.Hospital;
import com.lifelink.model.MatchResult;
import com.lifelink.service.RequestService;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.StringUtils;
import com.lifelink.utilities.Validator;

import java.time.LocalDate;
import java.util.List;

/** Emergency request submission (public) and processing (staff/admin). */
public class RequestController extends BaseController {

    private final RequestService requestService = new RequestService();

    /** Anyone (even without logging in) may submit a request; it starts as PENDING for staff to verify. */
    public BloodRequest submit(String patientRef, BloodGroup group, String unitsText, Hospital hospital,
                               String hospitalName, String city, String contactName, String contactPhone,
                               LocalDate requiredDate, UrgencyLevel urgency, String notes) throws LifeLinkException {
        BloodRequest r = new BloodRequest();
        String ref = Validator.requireText(patientRef, "Patient reference ID");
        if (!ref.matches("[A-Za-z0-9-]{3,40}")) {
            throw new ValidationException("Patient reference must be 3–40 letters, digits or hyphens. "
                    + "Do not enter medical details — use the hospital's reference number.");
        }
        r.setPatientRef(ref.toUpperCase());
        Validator.requireSelection(group, "the required blood group");
        r.setBloodGroup(group);
        r.setUnitsRequired(Validator.parsePositiveInt(unitsText, "Units required", 1, AppConfig.MAX_UNITS_PER_REQUEST));
        if (hospital != null) {
            r.setHospitalId(hospital.getHospitalId());
            r.setHospitalName(hospital.getName());
            r.setCity(hospital.getCity());
        } else {
            r.setHospitalName(Validator.requireText(hospitalName, "Hospital name"));
            r.setCity(Validator.validateCity(city));
        }
        r.setContactName(Validator.validateName(contactName, "Contact name"));
        r.setContactPhone(Validator.validatePhone(contactPhone));
        Validator.requireNotPast(requiredDate, "Required date");
        if (requiredDate.isAfter(LocalDate.now().plusDays(60))) {
            throw new ValidationException("Required date must be within the next 60 days.");
        }
        r.setRequiredDate(requiredDate);
        Validator.requireSelection(urgency, "an urgency level");
        r.setUrgency(urgency);
        r.setNotes(StringUtils.isBlank(notes) ? null : notes.trim());
        return requestService.submitRequest(r);
    }

    /** Public listing – active requests in priority order (contact details masked by the UI). */
    public List<BloodRequest> activePrioritized() throws LifeLinkException {
        return requestService.getActiveRequestsPrioritized();
    }

    public List<BloodRequest> history(RequestStatus status, UrgencyLevel urgency, BloodGroup group,
                                      LocalDate from, LocalDate to, String keyword) throws LifeLinkException {
        requirePermission(Feature.EMERGENCY_REQUESTS);
        return requestService.search(status, urgency, group, from, to, keyword);
    }

    public List<MatchResult> matches(BloodRequest r) throws LifeLinkException {
        requirePermission(Feature.EMERGENCY_REQUESTS);
        return requestService.findMatches(r);
    }

    public int allocate(BloodRequest r, int bankId, int units) throws LifeLinkException {
        requirePermission(Feature.EMERGENCY_REQUESTS);
        requireBankAccess(bankId);
        return requestService.allocate(r, bankId, units);
    }

    public void changeStatus(BloodRequest r, RequestStatus status) throws LifeLinkException {
        requirePermission(Feature.EMERGENCY_REQUESTS);
        requestService.updateStatus(r, status);
    }
}

package com.lifelink.model;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.utilities.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * An emergency blood request.
 * Implements Comparable so a PriorityQueue orders requests by urgency,
 * then by required date, then by submission time.
 */
public class BloodRequest implements Comparable<BloodRequest> {

    private int requestId;
    private String requestCode;
    private String patientRef;      // reference ID only, never medical details
    private BloodGroup bloodGroup;
    private int unitsRequired;
    private int unitsAllocated;
    private Integer hospitalId;
    private String hospitalName;
    private String city;
    private String contactName;
    private String contactPhone;
    private LocalDate requiredDate;
    private UrgencyLevel urgency;
    private RequestStatus status = RequestStatus.PENDING;
    private Integer createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String notes;

    @Override
    public int compareTo(BloodRequest other) {
        int byUrgency = Integer.compare(this.urgency.getPriority(), other.urgency.getPriority());
        if (byUrgency != 0) return byUrgency;
        if (this.requiredDate != null && other.requiredDate != null) {
            int byDate = this.requiredDate.compareTo(other.requiredDate);
            if (byDate != 0) return byDate;
        }
        if (this.createdAt != null && other.createdAt != null) {
            return this.createdAt.compareTo(other.createdAt);
        }
        return Integer.compare(this.requestId, other.requestId);
    }

    public int getUnitsRemaining() {
        return Math.max(0, unitsRequired - unitsAllocated);
    }

    /** Phone number with middle digits hidden, for public listings. */
    public String getMaskedContact() {
        return StringUtils.maskPhone(contactPhone);
    }

    /** Patient reference with most characters hidden, for public listings. */
    public String getMaskedPatientRef() {
        return StringUtils.maskMiddle(patientRef);
    }

    // ----- getters & setters -----

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }

    public String getPatientRef() { return patientRef; }
    public void setPatientRef(String patientRef) { this.patientRef = patientRef; }

    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }

    public int getUnitsRequired() { return unitsRequired; }
    public void setUnitsRequired(int unitsRequired) { this.unitsRequired = unitsRequired; }

    public int getUnitsAllocated() { return unitsAllocated; }
    public void setUnitsAllocated(int unitsAllocated) { this.unitsAllocated = unitsAllocated; }

    public Integer getHospitalId() { return hospitalId; }
    public void setHospitalId(Integer hospitalId) { this.hospitalId = hospitalId; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public LocalDate getRequiredDate() { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate) { this.requiredDate = requiredDate; }

    public UrgencyLevel getUrgency() { return urgency; }
    public void setUrgency(UrgencyLevel urgency) { this.urgency = urgency; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public Integer getCreatedBy() { return createdBy; }
    public void setCreatedBy(Integer createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return requestCode + " · " + bloodGroup + " × " + unitsRequired + " (" + urgency + ")";
    }
}

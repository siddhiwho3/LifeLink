package com.lifelink.model;

import com.lifelink.enums.AppointmentStatus;
import com.lifelink.enums.BloodGroup;

import java.time.LocalDateTime;

/** A scheduled donation appointment. */
public class Appointment {

    private int appointmentId;
    private int donorId;
    private String donorName;
    private BloodGroup bloodGroup;
    private int bankId;
    private String bankName;
    private LocalDateTime appointmentTime;
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;
    private String notes;

    public boolean isUpcoming() {
        return status == AppointmentStatus.SCHEDULED && appointmentTime.isAfter(LocalDateTime.now());
    }

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }

    public int getBankId() { return bankId; }
    public void setBankId(int bankId) { this.bankId = bankId; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

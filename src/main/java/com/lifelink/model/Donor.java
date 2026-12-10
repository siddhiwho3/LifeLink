package com.lifelink.model;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.enums.Gender;
import com.lifelink.enums.Role;
import com.lifelink.utilities.AppConfig;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * A registered blood donor. Inherits login details from User.
 */
public class Donor extends User {

    /** Static, final constants shared by every donor object. */
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 65;

    private static final List<Feature> FEATURES = Collections.unmodifiableList(Arrays.asList(
            Feature.OVERVIEW, Feature.MY_PROFILE, Feature.DONATION_HISTORY, Feature.MY_APPOINTMENTS,
            Feature.DONATION_OPPORTUNITIES, Feature.BLOOD_BANKS, Feature.NOTIFICATIONS));

    private int donorId;
    private LocalDate dateOfBirth;
    private Gender gender;
    private BloodGroup bloodGroup;
    private String address;
    private String city;
    private LocalDate lastDonationDate;
    private boolean available;
    private boolean contactConsent;
    private String eligibilityStatus;    // PRELIM_ELIGIBLE / DEFERRED
    private LocalDate screenedOn;
    private int totalDonations;          // computed by query, not stored

    public Donor() {
        super(Role.DONOR);
    }

    // ----- overridden behaviour (polymorphism) -----

    @Override
    public List<Feature> getAccessibleFeatures() {
        return FEATURES;
    }

    @Override
    public String getDashboardTitle() {
        return "Donor Dashboard";
    }

    @Override
    public String getRoleDescription() {
        return "Donor" + (bloodGroup != null ? " · " + bloodGroup.getLabel() : "");
    }

    // ----- domain logic -----

    public int getAge() {
        if (dateOfBirth == null) return 0;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    /**
     * Date after which the platform will remind the donor they may book again.
     * This is a scheduling reminder only; medical staff decide actual eligibility.
     */
    public LocalDate getNextReminderDate() {
        if (lastDonationDate == null) return LocalDate.now();
        return lastDonationDate.plusDays(AppConfig.DONATION_INTERVAL_DAYS);
    }

    public boolean isWithinDonationInterval() {
        return lastDonationDate != null && LocalDate.now().isBefore(getNextReminderDate());
    }

    public long getDaysUntilNextReminder() {
        long d = ChronoUnit.DAYS.between(LocalDate.now(), getNextReminderDate());
        return Math.max(0, d);
    }

    // ----- getters & setters -----

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public boolean isContactConsent() { return contactConsent; }
    public void setContactConsent(boolean contactConsent) { this.contactConsent = contactConsent; }

    public String getEligibilityStatus() { return eligibilityStatus; }
    public void setEligibilityStatus(String eligibilityStatus) { this.eligibilityStatus = eligibilityStatus; }

    public LocalDate getScreenedOn() { return screenedOn; }
    public void setScreenedOn(LocalDate screenedOn) { this.screenedOn = screenedOn; }

    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }
}

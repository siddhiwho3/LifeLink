package com.lifelink.model;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.UnitStatus;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One physical unit (bag) of blood held by a blood bank. */
public class BloodUnit {

    /** Static counter: how many units were registered during this application session. */
    private static int unitsCreatedThisSession = 0;

    private int unitId;
    private String unitCode;
    private int bankId;
    private String bankName;
    private BloodGroup bloodGroup;
    private int volumeMl;
    private LocalDate collectionDate;
    private LocalDate expiryDate;
    private UnitStatus status = UnitStatus.AVAILABLE;
    private String storageLocation;
    private Integer donationId;
    private Integer requestId;
    private String discardReason;

    public BloodUnit() { }

    public BloodUnit(int bankId, BloodGroup bloodGroup, int volumeMl,
                     LocalDate collectionDate, LocalDate expiryDate, String storageLocation) {
        this.bankId = bankId;
        this.bloodGroup = bloodGroup;
        this.volumeMl = volumeMl;
        this.collectionDate = collectionDate;
        this.expiryDate = expiryDate;
        this.storageLocation = storageLocation;
    }

    public static synchronized void incrementSessionCounter() {
        unitsCreatedThisSession++;
    }

    public static synchronized int getUnitsCreatedThisSession() {
        return unitsCreatedThisSession;
    }

    public long daysUntilExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isExpiringSoon(int withinDays) {
        long d = daysUntilExpiry();
        return status.isUsable() && d >= 0 && d <= withinDays;
    }

    // ----- getters & setters -----

    public int getUnitId() { return unitId; }
    public void setUnitId(int unitId) { this.unitId = unitId; }

    public String getUnitCode() { return unitCode; }
    public void setUnitCode(String unitCode) { this.unitCode = unitCode; }

    public int getBankId() { return bankId; }
    public void setBankId(int bankId) { this.bankId = bankId; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }

    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }

    public LocalDate getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public UnitStatus getStatus() { return status; }
    public void setStatus(UnitStatus status) { this.status = status; }

    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }

    public Integer getDonationId() { return donationId; }
    public void setDonationId(Integer donationId) { this.donationId = donationId; }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }

    public String getDiscardReason() { return discardReason; }
    public void setDiscardReason(String discardReason) { this.discardReason = discardReason; }

    @Override
    public String toString() {
        return unitCode + " [" + bloodGroup + ", " + status + "]";
    }
}

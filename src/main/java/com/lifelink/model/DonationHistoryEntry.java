package com.lifelink.model;

import java.time.LocalDateTime;

/**
 * One event on a donor's timeline (registered, appointment booked,
 * donation completed, availability changed ...). Stored in donation_history.
 */
public class DonationHistoryEntry {

    private int historyId;
    private int donorId;
    private Integer donationId;
    private String eventType;
    private LocalDateTime eventTime;
    private String description;

    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public Integer getDonationId() { return donationId; }
    public void setDonationId(Integer donationId) { this.donationId = donationId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public LocalDateTime getEventTime() { return eventTime; }
    public void setEventTime(LocalDateTime eventTime) { this.eventTime = eventTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

package com.lifelink.enums;

/**
 * Life-cycle of an emergency blood request:
 * PENDING -> PROCESSING -> FULFILLED / CANCELLED (a pending request may also be cancelled).
 */
public enum RequestStatus {
    PENDING("Pending"),
    PROCESSING("Processing"),
    FULFILLED("Fulfilled"),
    CANCELLED("Cancelled");

    private final String label;

    RequestStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    public boolean isActive() {
        return this == PENDING || this == PROCESSING;
    }

    /** Guards the allowed status transitions. */
    public boolean canTransitionTo(RequestStatus next) {
        switch (this) {
            case PENDING:    return next == PROCESSING || next == CANCELLED || next == FULFILLED;
            case PROCESSING: return next == FULFILLED || next == CANCELLED;
            default:         return false; // FULFILLED and CANCELLED are final
        }
    }

    @Override
    public String toString() { return label; }
}

package com.lifelink.exception;

/**
 * Thrown when a blood bank does not hold enough compatible available units.
 * Carries how many units WERE available so the UI can offer a partial allocation.
 */
public class InsufficientBloodInventoryException extends LifeLinkException {
    private final int requested;
    private final int available;

    public InsufficientBloodInventoryException(int requested, int available) {
        super("Insufficient inventory: " + requested + " unit(s) needed but only "
                + available + " compatible unit(s) available at this blood bank.");
        this.requested = requested;
        this.available = available;
    }

    public int getRequested() { return requested; }
    public int getAvailable() { return available; }
}

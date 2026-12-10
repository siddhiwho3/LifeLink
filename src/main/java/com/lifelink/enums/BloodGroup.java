package com.lifelink.enums;

import com.lifelink.exception.InvalidBloodGroupException;

import java.util.ArrayList;
import java.util.List;

/**
 * The eight standard ABO/Rh blood groups.
 *
 * Each constant knows its ABO type and Rh factor, which lets us compute
 * PRELIMINARY red-cell compatibility. This is informational only: actual
 * compatibility, cross-matching and transfusion decisions are always made by
 * authorised medical professionals.
 */
public enum BloodGroup {
    A_POS("A+", "A", true),
    A_NEG("A-", "A", false),
    B_POS("B+", "B", true),
    B_NEG("B-", "B", false),
    AB_POS("AB+", "AB", true),
    AB_NEG("AB-", "AB", false),
    O_POS("O+", "O", true),
    O_NEG("O-", "O", false);

    private final String label;
    private final String abo;
    private final boolean rhPositive;

    BloodGroup(String label, String abo, boolean rhPositive) {
        this.label = label;
        this.abo = abo;
        this.rhPositive = rhPositive;
    }

    public String getLabel() { return label; }
    public String getAbo() { return abo; }
    public boolean isRhPositive() { return rhPositive; }

    /**
     * Preliminary red-cell rule: can a unit of THIS group be given to the recipient?
     */
    public boolean canDonateTo(BloodGroup recipient) {
        // Rh: negative donors can give to anyone, positive donors only to positive recipients
        if (this.rhPositive && !recipient.rhPositive) {
            return false;
        }
        // ABO: O -> all, A -> A/AB, B -> B/AB, AB -> AB
        switch (abo) {
            case "O":  return true;
            case "A":  return recipient.abo.equals("A") || recipient.abo.equals("AB");
            case "B":  return recipient.abo.equals("B") || recipient.abo.equals("AB");
            case "AB": return recipient.abo.equals("AB");
            default:   return false;
        }
    }

    /**
     * Donor groups that are preliminarily compatible for a recipient of this group.
     * The exact match always comes first so that it is preferred when allocating.
     */
    public List<BloodGroup> compatibleDonorGroups() {
        List<BloodGroup> result = new ArrayList<>();
        result.add(this);
        for (BloodGroup donor : values()) {
            if (donor != this && donor.canDonateTo(this)) {
                result.add(donor);
            }
        }
        return result;
    }

    /** Recipient groups this group can (preliminarily) donate to. */
    public List<BloodGroup> canGiveTo() {
        List<BloodGroup> result = new ArrayList<>();
        for (BloodGroup r : values()) {
            if (canDonateTo(r)) result.add(r);
        }
        return result;
    }

    /** Parses labels such as "A+", "ab-", " O+ ". */
    public static BloodGroup fromLabel(String text) throws InvalidBloodGroupException {
        if (text == null) {
            throw new InvalidBloodGroupException("Blood group is required");
        }
        String cleaned = text.trim().toUpperCase().replace(" ", "");
        for (BloodGroup g : values()) {
            if (g.label.equals(cleaned) || g.name().equals(cleaned)) {
                return g;
            }
        }
        throw new InvalidBloodGroupException("'" + text + "' is not a valid ABO/Rh blood group");
    }

    @Override
    public String toString() {
        return label;
    }
}

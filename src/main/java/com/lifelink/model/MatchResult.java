package com.lifelink.model;

import com.lifelink.enums.BloodGroup;

import java.util.EnumMap;
import java.util.Map;

/**
 * Result of Smart Blood Matching for one blood bank:
 * how many preliminarily-compatible units it holds for a request.
 */
public class MatchResult implements Comparable<MatchResult> {

    private final int bankId;
    private final String bankName;
    private final String city;
    private final String phone;
    private final Map<BloodGroup, Integer> unitsByGroup = new EnumMap<>(BloodGroup.class);
    private int exactMatchUnits;
    private boolean sameCity;

    public MatchResult(int bankId, String bankName, String city, String phone) {
        this.bankId = bankId;
        this.bankName = bankName;
        this.city = city;
        this.phone = phone;
    }

    public void addUnits(BloodGroup group, int count, boolean exact) {
        unitsByGroup.merge(group, count, Integer::sum);
        if (exact) exactMatchUnits += count;
    }

    public int getTotalCompatibleUnits() {
        int t = 0;
        for (int v : unitsByGroup.values()) t += v;
        return t;
    }

    /** Can this bank alone cover the remaining units? */
    public boolean canFulfil(int unitsNeeded) {
        return getTotalCompatibleUnits() >= unitsNeeded;
    }

    public String getBreakdown() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<BloodGroup, Integer> e : unitsByGroup.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey().getLabel()).append(": ").append(e.getValue());
        }
        return sb.toString();
    }

    /** Same city first, then most exact-match units, then most total units. */
    @Override
    public int compareTo(MatchResult o) {
        if (this.sameCity != o.sameCity) return this.sameCity ? -1 : 1;
        if (this.exactMatchUnits != o.exactMatchUnits) return Integer.compare(o.exactMatchUnits, this.exactMatchUnits);
        return Integer.compare(o.getTotalCompatibleUnits(), this.getTotalCompatibleUnits());
    }

    public int getBankId() { return bankId; }
    public String getBankName() { return bankName; }
    public String getCity() { return city; }
    public String getPhone() { return phone; }
    public Map<BloodGroup, Integer> getUnitsByGroup() { return unitsByGroup; }
    public int getExactMatchUnits() { return exactMatchUnits; }
    public boolean isSameCity() { return sameCity; }
    public void setSameCity(boolean sameCity) { this.sameCity = sameCity; }
}

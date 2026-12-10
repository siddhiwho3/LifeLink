package com.lifelink.interfaces;

import com.lifelink.enums.BloodGroup;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.model.BloodUnit;

import java.util.List;
import java.util.Map;

/** Contract for blood inventory management. Implemented by InventoryManager. */
public interface InventoryOperations {

    BloodUnit addUnit(BloodUnit unit) throws LifeLinkException;

    void updateUnit(BloodUnit unit) throws LifeLinkException;

    void discardUnit(int unitId, String reason) throws LifeLinkException;

    /** Marks every unit whose expiry date has passed as EXPIRED. Returns how many changed. */
    int markExpiredUnits() throws LifeLinkException;

    int getAvailableUnits(BloodGroup group);

    Map<BloodGroup, Integer> getStockSummary();

    List<BloodUnit> getExpiringUnits(int withinDays) throws LifeLinkException;
}

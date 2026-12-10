package com.lifelink.controller;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.enums.UnitStatus;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.BloodUnit;
import com.lifelink.service.InventoryManager;
import com.lifelink.utilities.StringUtils;
import com.lifelink.utilities.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Blood inventory screens (staff: own bank, admin: all banks). */
public class InventoryController extends BaseController {

    private final InventoryManager inventory = InventoryManager.getInstance();

    public List<BloodUnit> list(Integer bankFilter, BloodGroup group, UnitStatus status, String keyword) throws LifeLinkException {
        requirePermission(Feature.INVENTORY);
        Integer scope = bankScope();
        return inventory.getUnits(scope != null ? scope : bankFilter, group, status, keyword);
    }

    public BloodUnit addUnit(Integer bankId, BloodGroup group, String volumeText, LocalDate collected,
                             LocalDate expiry, String location) throws LifeLinkException {
        requirePermission(Feature.INVENTORY);
        Integer scope = bankScope();
        int bank = scope != null ? scope : (bankId == null ? 0 : bankId);
        if (bank == 0) throw new ValidationException("Please select a blood bank.");
        Validator.requireSelection(group, "a blood group");
        int volume = Validator.parsePositiveInt(volumeText, "Volume (ml)", 100, 600);
        BloodUnit u = new BloodUnit(bank, group, volume, collected, expiry,
                StringUtils.isBlank(location) ? "Main refrigerator" : location.trim());
        return inventory.addUnit(u);
    }

    public void updateUnit(BloodUnit unit, BloodGroup group, String volumeText, LocalDate collected,
                           LocalDate expiry, UnitStatus status, String location) throws LifeLinkException {
        requirePermission(Feature.INVENTORY);
        requireBankAccess(unit.getBankId());
        Validator.requireSelection(group, "a blood group");
        Validator.requireSelection(status, "a status");
        if (status == UnitStatus.ALLOCATED || status == UnitStatus.DISCARDED) {
            throw new ValidationException("Use 'Allocate' on an emergency request or 'Discard' to set this status.");
        }
        unit.setBloodGroup(group);
        unit.setVolumeMl(Validator.parsePositiveInt(volumeText, "Volume (ml)", 100, 600));
        unit.setCollectionDate(collected);
        unit.setExpiryDate(expiry);
        unit.setStatus(status);
        unit.setStorageLocation(StringUtils.trimToEmpty(location));
        inventory.updateUnit(unit);
    }

    public void discard(BloodUnit unit, String reason) throws LifeLinkException {
        requirePermission(Feature.INVENTORY);
        requireBankAccess(unit.getBankId());
        inventory.discardUnit(unit.getUnitId(), reason);
    }

    public int runExpiryCheck() throws LifeLinkException {
        requirePermission(Feature.INVENTORY);
        return inventory.markExpiredUnits();
    }

    public Map<BloodGroup, Integer> availableByGroup() throws LifeLinkException {
        return inventory.getAvailableByGroup(bankScope());
    }

    public Map<UnitStatus, Integer> statusCounts(BloodGroup group) throws LifeLinkException {
        return inventory.getStatusCounts(bankScope(), group);
    }

    public Map<BloodGroup, Integer> lowStock() throws LifeLinkException {
        return inventory.getLowStockGroups(bankScope());
    }

    public List<BloodUnit> expiring(int days) throws LifeLinkException {
        return inventory.getExpiringUnits(days, bankScope());
    }

    public Map<BloodGroup, Integer> thresholds() throws LifeLinkException {
        return inventory.getThresholds();
    }

    public void saveThreshold(BloodGroup g, String value) throws LifeLinkException {
        requireAdmin();
        inventory.saveThreshold(g, Validator.parsePositiveInt(value, "Threshold for " + g, 0, 1000));
    }
}

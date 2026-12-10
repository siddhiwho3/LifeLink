package com.lifelink.service;

import com.lifelink.database.DBHelper;
import com.lifelink.database.InventoryDAO;
import com.lifelink.database.RequestDAO;
import com.lifelink.database.ThresholdDAO;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UnitStatus;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.InsufficientBloodInventoryException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.interfaces.InventoryOperations;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.BloodUnit;
import com.lifelink.utilities.StringUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central blood inventory manager (SINGLETON, implements InventoryOperations).
 *
 * It keeps a HashMap&lt;BloodGroup, Integer&gt; cache of available units that is read by the UI
 * and refreshed by both the UI thread and the background ExpiryMonitor thread.
 * All methods that change inventory or the cache are SYNCHRONIZED so two threads can never
 * update shared inventory data at the same time.
 */
public final class InventoryManager implements InventoryOperations {

    private static InventoryManager instance;

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final ThresholdDAO thresholdDAO = new ThresholdDAO();
    private final AuditService audit = new AuditService();

    /** HashMap of blood group -> available unit count (shared between threads). */
    private final Map<BloodGroup, Integer> stockCache = new HashMap<>();

    private InventoryManager() {
        for (BloodGroup g : BloodGroup.values()) stockCache.put(g, 0);
    }

    public static synchronized InventoryManager getInstance() {
        if (instance == null) instance = new InventoryManager();
        return instance;
    }

    // ------------------------------------------------------------------ cache

    public synchronized void refreshCache() throws DataAccessException {
        try {
            stockCache.putAll(inventoryDAO.countAvailableByGroup(null));
        } catch (SQLException e) {
            throw new DataAccessException("Could not refresh inventory.", e);
        }
    }

    @Override
    public synchronized int getAvailableUnits(BloodGroup group) {
        Integer v = stockCache.get(group);
        return v == null ? 0 : v;
    }

    @Override
    public synchronized Map<BloodGroup, Integer> getStockSummary() {
        return new EnumMap<>(stockCache);   // defensive copy
    }

    // ------------------------------------------------------------------ CRUD

    private void validate(BloodUnit u) throws ValidationException {
        if (u.getBloodGroup() == null) throw new ValidationException("Please select a blood group.");
        if (u.getVolumeMl() < 100 || u.getVolumeMl() > 600) {
            throw new ValidationException("Volume must be between 100 and 600 ml.");
        }
        if (u.getCollectionDate() == null || u.getExpiryDate() == null) {
            throw new ValidationException("Collection and expiry dates are required.");
        }
        if (u.getCollectionDate().isAfter(LocalDate.now())) {
            throw new ValidationException("Collection date cannot be in the future.");
        }
        if (!u.getExpiryDate().isAfter(u.getCollectionDate())) {
            throw new ValidationException("Expiry date must be after the collection date.");
        }
        if (u.getExpiryDate().isAfter(u.getCollectionDate().plusDays(366))) {
            throw new ValidationException("Expiry date looks wrong (more than one year after collection).");
        }
    }

    @Override
    public synchronized BloodUnit addUnit(BloodUnit unit) throws LifeLinkException {
        validate(unit);
        if (unit.isExpired()) {
            throw new ValidationException("This unit has already expired and cannot be added as available stock.");
        }
        try {
            DBHelper.inTransaction(c -> addUnit(c, unit));
        } catch (SQLException e) {
            throw new DataAccessException("Could not add blood unit.", e);
        }
        refreshCache();
        audit.log("ADD_UNIT", "BLOOD_UNIT", unit.getUnitId(), unit.getUnitCode() + " " + unit.getBloodGroup());
        return unit;
    }

    /** Used inside another service's transaction (e.g. recording a donation). Call refreshCache() after commit. */
    public BloodUnit addUnit(Connection c, BloodUnit unit) throws SQLException, LifeLinkException {
        validate(unit);
        unit.setStatus(UnitStatus.AVAILABLE);
        inventoryDAO.insert(c, unit);
        BloodUnit.incrementSessionCounter();
        return unit;
    }

    @Override
    public synchronized void updateUnit(BloodUnit unit) throws LifeLinkException {
        validate(unit);
        if (unit.getStatus() == UnitStatus.ALLOCATED) {
            throw new ValidationException("Allocated units cannot be edited.");
        }
        if (unit.getStatus() == UnitStatus.AVAILABLE && unit.isExpired()) {
            throw new ValidationException("An expired unit cannot be marked as available.");
        }
        try {
            BloodUnit existing = inventoryDAO.findById(unit.getUnitId());
            if (existing == null) throw new ValidationException("Unit not found.");
            if (existing.getStatus() == UnitStatus.ALLOCATED || existing.getStatus() == UnitStatus.DISCARDED) {
                throw new ValidationException("Units that are " + existing.getStatus() + " cannot be edited.");
            }
            inventoryDAO.update(unit);
        } catch (SQLException e) {
            throw new DataAccessException("Could not update blood unit.", e);
        }
        refreshCache();
        audit.log("UPDATE_UNIT", "BLOOD_UNIT", unit.getUnitId(), unit.getUnitCode() + " -> " + unit.getStatus());
    }

    @Override
    public synchronized void discardUnit(int unitId, String reason) throws LifeLinkException {
        if (StringUtils.isBlank(reason)) throw new ValidationException("Please give a reason for discarding the unit.");
        try {
            if (inventoryDAO.discard(unitId, reason.trim()) == 0) {
                throw new ValidationException("Only available, reserved or expired units can be discarded.");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not discard unit.", e);
        }
        refreshCache();
        audit.log("DISCARD_UNIT", "BLOOD_UNIT", unitId, reason);
    }

    @Override
    public synchronized int markExpiredUnits() throws LifeLinkException {
        int n;
        try {
            n = inventoryDAO.markExpired();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update expired units.", e);
        }
        if (n > 0) {
            refreshCache();
            audit.logSystem("MARK_EXPIRED", "BLOOD_UNIT", null, n + " unit(s) automatically marked as expired");
        }
        return n;
    }

    @Override
    public List<BloodUnit> getExpiringUnits(int withinDays) throws LifeLinkException {
        return getExpiringUnits(withinDays, null);
    }

    /** Overload restricted to one blood bank. */
    public List<BloodUnit> getExpiringUnits(int withinDays, Integer bankId) throws LifeLinkException {
        try {
            return inventoryDAO.findExpiring(withinDays, bankId);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load expiring units.", e);
        }
    }

    public List<BloodUnit> getUnits(Integer bankId, BloodGroup group, UnitStatus status, String keyword)
            throws DataAccessException {
        try {
            return inventoryDAO.find(bankId, group, status, keyword);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load inventory.", e);
        }
    }

    public BloodUnit getUnit(int unitId) throws DataAccessException {
        try {
            return inventoryDAO.findById(unitId);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load unit.", e);
        }
    }

    public Map<BloodGroup, Integer> getAvailableByGroup(Integer bankId) throws DataAccessException {
        try {
            return inventoryDAO.countAvailableByGroup(bankId);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load stock.", e);
        }
    }

    public Map<UnitStatus, Integer> getStatusCounts(Integer bankId, BloodGroup group) throws DataAccessException {
        try {
            return inventoryDAO.countByStatus(bankId, group);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load stock.", e);
        }
    }

    // ------------------------------------------------------------------ thresholds / low stock

    public Map<BloodGroup, Integer> getThresholds() throws DataAccessException {
        try {
            return thresholdDAO.findAll();
        } catch (SQLException e) {
            throw new DataAccessException("Could not load thresholds.", e);
        }
    }

    public void saveThreshold(BloodGroup group, int minUnits) throws LifeLinkException {
        if (minUnits < 0 || minUnits > 1000) throw new ValidationException("Threshold must be between 0 and 1000.");
        try {
            thresholdDAO.save(group, minUnits);
        } catch (SQLException e) {
            throw new DataAccessException("Could not save threshold.", e);
        }
        audit.log("SET_THRESHOLD", "STOCK_THRESHOLD", null, group + " -> " + minUnits);
    }

    /**
     * Low-inventory prediction: groups whose available stock (platform-wide, or for one bank)
     * is below its configured threshold. Value = current available units.
     */
    public Map<BloodGroup, Integer> getLowStockGroups(Integer bankId) throws DataAccessException {
        Map<BloodGroup, Integer> thresholds = getThresholds();
        Map<BloodGroup, Integer> stock = bankId == null ? getStockSummaryFresh() : getAvailableByGroup(bankId);
        Map<BloodGroup, Integer> low = new LinkedHashMap<>();
        for (BloodGroup g : BloodGroup.values()) {
            int have = stock.getOrDefault(g, 0);
            if (have < thresholds.getOrDefault(g, 0)) low.put(g, have);
        }
        return low;
    }

    private Map<BloodGroup, Integer> getStockSummaryFresh() throws DataAccessException {
        refreshCache();
        return getStockSummary();
    }

    // ------------------------------------------------------------------ allocation

    /**
     * Allocates up to 'count' preliminarily compatible units from one bank to a request,
     * inside a single transaction with row locks. Inventory is updated automatically.
     *
     * @return number of units allocated
     * @throws InsufficientBloodInventoryException if the bank cannot provide 'count' units
     */
    public synchronized int allocateUnits(int requestId, int bankId, int count) throws LifeLinkException {
        if (count <= 0) throw new ValidationException("Number of units must be at least 1.");
        int allocated;
        try {
            allocated = DBHelper.inTransaction(c -> {
                BloodRequest req = requestDAO.lockById(c, requestId);
                if (req == null) throw new ValidationException("Request not found.");
                if (!req.getStatus().isActive()) {
                    throw new ValidationException("Only pending or processing requests can receive units.");
                }
                int toAllocate = Math.min(count, req.getUnitsRemaining());
                if (toAllocate <= 0) throw new ValidationException("This request already has all units allocated.");

                List<BloodUnit> units = inventoryDAO.lockCompatibleUnits(
                        c, bankId, req.getBloodGroup().compatibleDonorGroups(), toAllocate);
                if (units.size() < toAllocate) {
                    throw new InsufficientBloodInventoryException(toAllocate, units.size());
                }
                for (BloodUnit u : units) {
                    inventoryDAO.allocate(c, u.getUnitId(), requestId);
                }
                int newTotal = req.getUnitsAllocated() + units.size();
                RequestStatus newStatus = newTotal >= req.getUnitsRequired() ? RequestStatus.FULFILLED : RequestStatus.PROCESSING;
                requestDAO.updateAllocation(c, requestId, newTotal, newStatus);
                return units.size();
            });
        } catch (SQLException e) {
            throw new DataAccessException("Allocation failed and was rolled back.", e);
        }
        refreshCache();
        audit.log("ALLOCATE_UNITS", "BLOOD_REQUEST", requestId, allocated + " unit(s) from bank #" + bankId);
        return allocated;
    }
}

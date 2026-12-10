package com.lifelink.service;

import com.lifelink.database.InventoryDAO;
import com.lifelink.database.RequestDAO;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.NotificationType;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.MatchResult;
import com.lifelink.utilities.Session;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/** Emergency blood requests: submit, prioritise, match, allocate and track status. */
public class RequestService {

    private final RequestDAO requestDAO = new RequestDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final AuditService audit = new AuditService();
    private final NotificationService notifications = new NotificationService();

    public BloodRequest submitRequest(BloodRequest r) throws LifeLinkException {
        r.setStatus(RequestStatus.PENDING);
        r.setCreatedBy(Session.currentUserIdOrNull());
        try {
            requestDAO.insert(r);
        } catch (SQLException e) {
            throw new DataAccessException("Could not submit request.", e);
        }
        audit.log("SUBMIT_REQUEST", "BLOOD_REQUEST", r.getRequestId(),
                r.getRequestCode() + " " + r.getBloodGroup() + " x" + r.getUnitsRequired() + " (" + r.getUrgency() + ")");
        // hand over to the background thread for prioritised notification processing
        EmergencyNotificationProcessor.getInstance().submit(r);
        return r;
    }

    /**
     * EMERGENCY PRIORITY QUEUE: active requests ordered Critical -> High -> Normal,
     * then by required date (BloodRequest implements Comparable).
     */
    public List<BloodRequest> getActiveRequestsPrioritized() throws DataAccessException {
        PriorityQueue<BloodRequest> queue;
        try {
            queue = new PriorityQueue<>(requestDAO.findActive());
        } catch (SQLException e) {
            throw new DataAccessException("Could not load requests.", e);
        }
        List<BloodRequest> ordered = new ArrayList<>();
        while (!queue.isEmpty()) ordered.add(queue.poll());
        return ordered;
    }

    public List<BloodRequest> search(RequestStatus status, UrgencyLevel urgency, BloodGroup group,
                                     LocalDate from, LocalDate to, String keyword) throws DataAccessException {
        try {
            return requestDAO.find(status, urgency, group, from, to, keyword);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load request history.", e);
        }
    }

    public BloodRequest getById(int id) throws DataAccessException {
        try {
            return requestDAO.findById(id);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load request.", e);
        }
    }

    /**
     * SMART BLOOD MATCHING: blood banks holding preliminarily compatible available units,
     * same-city banks first, then most exact-group units.
     */
    public List<MatchResult> findMatches(BloodRequest r) throws DataAccessException {
        List<MatchResult> matches;
        try {
            matches = inventoryDAO.findAvailabilityByBank(r.getBloodGroup());
        } catch (SQLException e) {
            throw new DataAccessException("Matching failed.", e);
        }
        for (MatchResult m : matches) {
            m.setSameCity(m.getCity() != null && m.getCity().equalsIgnoreCase(r.getCity()));
        }
        Collections.sort(matches);
        return matches;
    }

    public int allocate(BloodRequest r, int bankId, int units) throws LifeLinkException {
        int n = InventoryManager.getInstance().allocateUnits(r.getRequestId(), bankId, units);
        BloodRequest updated = getById(r.getRequestId());
        if (updated != null && updated.getCreatedBy() != null) {
            notifications.notifyUser(updated.getCreatedBy(), "Request " + updated.getRequestCode() + " updated",
                    n + " unit(s) allocated. Status: " + updated.getStatus() + ". Cross-matching must be completed by "
                  + "the hospital's authorised staff.", NotificationType.SUCCESS);
        }
        return n;
    }

    public void updateStatus(BloodRequest r, RequestStatus next) throws LifeLinkException {
        BloodRequest current = getById(r.getRequestId());
        if (current == null) throw new ValidationException("Request not found.");
        if (!current.getStatus().canTransitionTo(next)) {
            throw new ValidationException("Cannot change status from " + current.getStatus() + " to " + next + ".");
        }
        try {
            requestDAO.updateStatus(r.getRequestId(), next);
        } catch (SQLException e) {
            throw new DataAccessException("Could not update status.", e);
        }
        r.setStatus(next);
        audit.log("REQUEST_STATUS", "BLOOD_REQUEST", r.getRequestId(),
                current.getRequestCode() + ": " + current.getStatus() + " -> " + next);
        if (current.getCreatedBy() != null) {
            notifications.notifyUser(current.getCreatedBy(), "Request " + current.getRequestCode() + " is now " + next,
                    "Your emergency request status changed from " + current.getStatus() + " to " + next + ".",
                    NotificationType.INFO);
        }
    }
}

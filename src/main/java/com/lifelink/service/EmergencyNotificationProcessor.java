package com.lifelink.service;

import com.lifelink.enums.NotificationType;
import com.lifelink.enums.Role;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.MatchResult;
import com.lifelink.utilities.DateUtil;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.PriorityBlockingQueue;

/**
 * MULTITHREADING: a consumer thread that takes new emergency requests from a thread-safe
 * PriorityBlockingQueue (Critical first) and generates in-app notifications:
 *   - admins and staff are told about the request and how many banks may help,
 *   - staff at matching banks get a targeted alert,
 *   - for Critical/High requests, available donors who agreed to be contacted are alerted.
 *
 * The UI thread only calls submit() and returns immediately; the slower matching and
 * notification work happens here in the background.
 */
public final class EmergencyNotificationProcessor implements Runnable {

    private static EmergencyNotificationProcessor instance;

    private final PriorityBlockingQueue<BloodRequest> queue = new PriorityBlockingQueue<>();
    /** Synchronized HashSet: makes sure each request is processed only once. */
    private final Set<Integer> processedIds = Collections.synchronizedSet(new HashSet<>());
    private final NotificationService notifications = new NotificationService();
    private final RequestService requestService = new RequestService();
    private volatile boolean running;
    private Thread worker;

    private EmergencyNotificationProcessor() { }

    public static synchronized EmergencyNotificationProcessor getInstance() {
        if (instance == null) instance = new EmergencyNotificationProcessor();
        return instance;
    }

    public synchronized void start() {
        if (worker != null && worker.isAlive()) return;
        running = true;
        worker = new Thread(this, "LifeLink-EmergencyNotifier");
        worker.setDaemon(true);
        worker.start();
    }

    public synchronized void stop() {
        running = false;
        if (worker != null) worker.interrupt();
    }

    /** Called from the UI / service layer. Non-blocking. */
    public void submit(BloodRequest request) {
        queue.offer(request);
    }

    public int getPendingCount() {
        return queue.size();
    }

    @Override
    public void run() {
        while (running) {
            try {
                BloodRequest r = queue.take();        // blocks until a request arrives
                process(r);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("[EmergencyNotifier] " + e.getMessage());
            }
        }
    }

    private void process(BloodRequest r) throws Exception {
        if (!processedIds.add(r.getRequestId())) return;   // already handled

        List<MatchResult> matches = requestService.findMatches(r);
        int totalUnits = 0;
        int canFulfil = 0;
        for (MatchResult m : matches) {
            totalUnits += m.getTotalCompatibleUnits();
            if (m.canFulfil(r.getUnitsRequired())) canFulfil++;
        }

        NotificationType type = r.getUrgency() == UrgencyLevel.CRITICAL ? NotificationType.CRITICAL
                : r.getUrgency() == UrgencyLevel.HIGH ? NotificationType.WARNING : NotificationType.INFO;
        String title = "[" + r.getUrgency().getLabel().toUpperCase() + "] " + r.getRequestCode() + " · "
                + r.getBloodGroup() + " × " + r.getUnitsRequired();
        String summary = r.getHospitalName() + ", " + r.getCity() + " needs " + r.getUnitsRequired() + " unit(s) of "
                + r.getBloodGroup() + " by " + DateUtil.format(r.getRequiredDate()) + ". Preliminary matching: "
                + matches.size() + " bank(s) hold " + totalUnits + " compatible unit(s); " + canFulfil
                + " can cover the full request.";

        notifications.notifyRole(Role.ADMIN, title, summary, type);
        for (MatchResult m : matches) {
            notifications.notifyBankStaff(m.getBankId(), title,
                    "Your bank holds " + m.getTotalCompatibleUnits() + " preliminarily compatible unit(s) (" + m.getBreakdown()
                  + "). Open Emergency Requests to review and allocate. Cross-matching is required before transfusion.", type);
        }

        if (r.getUrgency() != UrgencyLevel.NORMAL) {
            notifications.notifyDonors(r.getBloodGroup().compatibleDonorGroups(), r.getCity(),
                    "Urgent need for " + r.getBloodGroup() + " blood in " + r.getCity(),
                    "A hospital in your city has an urgent need. If you are well and available, please contact a "
                  + "participating blood bank or book an appointment. (Simulated in-app alert.)", type);
        }
    }
}

package com.lifelink.service;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.NotificationType;
import com.lifelink.enums.Role;
import com.lifelink.model.BloodUnit;
import com.lifelink.utilities.AppConfig;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * MULTITHREADING: background thread that periodically
 *   1. marks units past their expiry date as EXPIRED,
 *   2. raises expiry alerts for units expiring soon,
 *   3. raises low-stock warnings.
 *
 * Inventory changes go through the synchronized InventoryManager, so this thread and the
 * UI thread never modify shared inventory data at the same time.
 * HashSets remember which alerts were already raised so users are not spammed.
 */
public class ExpiryMonitor extends Thread {

    private volatile boolean running = true;
    private final Set<Integer> alertedUnitIds = new HashSet<>();
    private final Set<BloodGroup> lowStockAlerted = new HashSet<>();
    private final NotificationService notifications = new NotificationService();
    private volatile int lastExpiredCount;
    private volatile int checksRun;

    public ExpiryMonitor() {
        super("LifeLink-ExpiryMonitor");
        setDaemon(true);   // does not keep the JVM alive after the window closes
    }

    @Override
    public void run() {
        while (running) {
            try {
                checkOnce();
                Thread.sleep(AppConfig.EXPIRY_CHECK_INTERVAL_SECONDS * 1000L);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("[ExpiryMonitor] " + e.getMessage());
                try {
                    Thread.sleep(30_000);
                } catch (InterruptedException ie) {
                    running = false;
                }
            }
        }
    }

    /** One monitoring pass. Public so it can also be triggered manually. */
    public void checkOnce() throws Exception {
        InventoryManager inventory = InventoryManager.getInstance();
        checksRun++;

        // 1. expire units
        int expired = inventory.markExpiredUnits();
        lastExpiredCount = expired;
        if (expired > 0) {
            String msg = expired + " unit(s) passed their expiry date and were moved to EXPIRED. "
                    + "Please review and discard them according to protocol.";
            notifications.notifyRole(Role.ADMIN, "Units expired", msg, NotificationType.WARNING);
            notifications.notifyRole(Role.STAFF, "Units expired", msg, NotificationType.WARNING);
        }

        // 2. expiry alerts per bank (only for units not alerted before in this run)
        List<BloodUnit> expiring = inventory.getExpiringUnits(AppConfig.EXPIRY_ALERT_DAYS);
        Map<Integer, List<BloodUnit>> newByBank = new LinkedHashMap<>();
        for (BloodUnit u : expiring) {
            if (alertedUnitIds.add(u.getUnitId())) {      // add() returns false if already present
                newByBank.computeIfAbsent(u.getBankId(), k -> new ArrayList<>()).add(u);
            }
        }
        for (Map.Entry<Integer, List<BloodUnit>> e : newByBank.entrySet()) {
            List<BloodUnit> units = e.getValue();
            StringBuilder codes = new StringBuilder();
            for (int i = 0; i < units.size() && i < 5; i++) {
                if (i > 0) codes.append(", ");
                codes.append(units.get(i).getUnitCode()).append(" (").append(units.get(i).getBloodGroup()).append(")");
            }
            if (units.size() > 5) codes.append(" …");
            notifications.notifyBankStaff(e.getKey(), "Expiry alert: " + units.size() + " unit(s)",
                    "Expiring within " + AppConfig.EXPIRY_ALERT_DAYS + " days: " + codes
                  + ". Prioritise these units (first-expiry-first-out).", NotificationType.WARNING);
        }

        // 3. low-stock warnings (re-armed once a group recovers)
        Map<BloodGroup, Integer> low = inventory.getLowStockGroups(null);
        for (Map.Entry<BloodGroup, Integer> e : low.entrySet()) {
            if (lowStockAlerted.add(e.getKey())) {
                notifications.notifyRole(Role.ADMIN, "Low stock: " + e.getKey(),
                        "Only " + e.getValue() + " available unit(s) of " + e.getKey()
                      + " across all banks — below the configured threshold.", NotificationType.CRITICAL);
            }
        }
        lowStockAlerted.retainAll(low.keySet());
    }

    public void stopMonitor() {
        running = false;
        interrupt();
    }

    public int getLastExpiredCount() { return lastExpiredCount; }
    public int getChecksRun() { return checksRun; }
}

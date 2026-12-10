package com.lifelink.service;

/** Starts and stops the two background threads. */
public final class BackgroundServices {

    private static ExpiryMonitor expiryMonitor;

    private BackgroundServices() { }

    public static synchronized void startAll() {
        if (expiryMonitor == null || !expiryMonitor.isAlive()) {
            expiryMonitor = new ExpiryMonitor();
            expiryMonitor.start();
        }
        EmergencyNotificationProcessor.getInstance().start();
    }

    public static synchronized void stopAll() {
        if (expiryMonitor != null) expiryMonitor.stopMonitor();
        EmergencyNotificationProcessor.getInstance().stop();
    }

    public static synchronized ExpiryMonitor getExpiryMonitor() {
        return expiryMonitor;
    }
}

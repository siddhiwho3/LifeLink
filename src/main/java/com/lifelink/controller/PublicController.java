package com.lifelink.controller;

import com.lifelink.enums.BloodGroup;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.model.BloodBank;
import com.lifelink.model.DashboardStats;
import com.lifelink.model.Hospital;
import com.lifelink.model.MatchResult;
import com.lifelink.model.Notification;
import com.lifelink.service.FacilityService;
import com.lifelink.service.InventoryManager;
import com.lifelink.service.NotificationService;
import com.lifelink.service.RequestService;
import com.lifelink.service.StatsService;
import com.lifelink.model.BloodRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Data for the public pages (home, find blood, blood banks) and notifications.
 * Public data never includes donor or patient personal details.
 */
public class PublicController extends BaseController {

    private final StatsService stats = new StatsService();
    private final FacilityService facilities = new FacilityService();
    private final RequestService requests = new RequestService();
    private final NotificationService notifications = new NotificationService();

    public DashboardStats homeStats() throws LifeLinkException {
        return stats.getStats(null);
    }

    public Map<BloodGroup, Integer> availability() throws LifeLinkException {
        InventoryManager.getInstance().refreshCache();
        return InventoryManager.getInstance().getStockSummary();
    }

    public Map<BloodGroup, Integer> thresholds() throws LifeLinkException {
        return InventoryManager.getInstance().getThresholds();
    }

    public List<BloodBank> banks(String cityFilter) throws LifeLinkException {
        return facilities.searchBanks(cityFilter);
    }

    public List<String> cities() throws LifeLinkException {
        return facilities.getCities();
    }

    public List<Hospital> hospitals() throws LifeLinkException {
        return facilities.getHospitals();
    }

    /** "Find Blood": banks with preliminarily compatible stock for a group, optionally filtered by city. */
    public List<MatchResult> findBlood(BloodGroup group, String city) throws LifeLinkException {
        BloodRequest probe = new BloodRequest();
        probe.setBloodGroup(group);
        probe.setCity(city == null ? "" : city);
        List<MatchResult> all = requests.findMatches(probe);
        if (city == null || city.trim().isEmpty()) return all;
        List<MatchResult> result = new ArrayList<>();
        for (MatchResult m : all) if (m.isSameCity()) result.add(m);
        return result;
    }

    // ----- notifications for whoever is logged in -----

    public List<Notification> myNotifications() throws LifeLinkException {
        return currentUser() == null ? new ArrayList<>() : notifications.getForUser(currentUser().getUserId());
    }

    public int unreadCount() {
        return currentUser() == null ? 0 : notifications.countUnread(currentUser().getUserId());
    }

    public void markRead(Notification n) throws LifeLinkException {
        if (currentUser() != null && n.getUserId() == currentUser().getUserId()) notifications.markRead(n.getNotificationId());
    }

    public void markAllRead() throws LifeLinkException {
        if (currentUser() != null) notifications.markAllRead(currentUser().getUserId());
    }
}

package com.lifelink.service;

import com.lifelink.database.DonationDAO;
import com.lifelink.database.InventoryDAO;
import com.lifelink.database.RequestDAO;
import com.lifelink.database.StatsDAO;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.exception.DataAccessException;
import com.lifelink.model.DashboardStats;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Statistics and chart data, all read live from MySQL. */
public class StatsService {

    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yy");

    private final StatsDAO statsDAO = new StatsDAO();
    private final DonationDAO donationDAO = new DonationDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final RequestDAO requestDAO = new RequestDAO();

    public DashboardStats getStats(Integer bankId) throws DataAccessException {
        try {
            return statsDAO.load(bankId);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load statistics.", e);
        }
    }

    /** Monthly donation trend; months without donations are filled with 0. */
    public Map<String, Integer> monthlyDonations(LocalDate from, LocalDate to, Integer bankId, BloodGroup group)
            throws DataAccessException {
        try {
            return fillMonths(from, to, donationDAO.monthlyCounts(from, to, bankId, group));
        } catch (SQLException e) {
            throw new DataAccessException("Could not load donation trend.", e);
        }
    }

    public Map<String, Integer> monthlyWastage(LocalDate from, LocalDate to, Integer bankId, BloodGroup group)
            throws DataAccessException {
        try {
            return fillMonths(from, to, inventoryDAO.wastageByMonth(from, to, bankId, group));
        } catch (SQLException e) {
            throw new DataAccessException("Could not load wastage statistics.", e);
        }
    }

    public Map<UrgencyLevel, Integer> requestsByUrgency(LocalDate from, LocalDate to, BloodGroup group)
            throws DataAccessException {
        try {
            return requestDAO.countByUrgency(from, to, group);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load request statistics.", e);
        }
    }

    /** Converts {"2026-03": 4} into an ordered {"Mar 26": 4, ...} covering every month in range. */
    private Map<String, Integer> fillMonths(LocalDate from, LocalDate to, Map<String, Integer> raw) {
        Map<String, Integer> result = new LinkedHashMap<>();
        YearMonth ym = YearMonth.from(from);
        YearMonth end = YearMonth.from(to);
        int guard = 0;
        while (!ym.isAfter(end) && guard++ < 60) {
            result.put(ym.format(MONTH_LABEL), raw.getOrDefault(ym.toString(), 0));
            ym = ym.plusMonths(1);
        }
        return result;
    }
}

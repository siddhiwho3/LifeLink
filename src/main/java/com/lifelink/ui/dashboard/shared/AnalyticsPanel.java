package com.lifelink.ui.dashboard.shared;

import com.lifelink.controller.AdminController;
import com.lifelink.controller.DonationController;
import com.lifelink.controller.InventoryController;
import com.lifelink.controller.RequestController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.enums.UnitStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.model.Admin;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.BloodUnit;
import com.lifelink.model.DashboardStats;
import com.lifelink.model.Donation;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.StatCard;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.VStack;
import com.lifelink.ui.components.charts.BarChart;
import com.lifelink.ui.components.charts.DonutChart;
import com.lifelink.ui.components.charts.LineChart;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Analytics dashboard (admin: whole platform, staff: own blood bank).
 * Every number and chart is read from MySQL, filtered by date range and blood group.
 */
public class AnalyticsPanel extends BasePanel {

    private final AdminController admin = new AdminController();
    private final InventoryController inventory = new InventoryController();
    private final RequestController requests = new RequestController();
    private final DonationController donations = new DonationController();

    private final DateField from = new DateField(LocalDate.now().minusMonths(5).withDayOfMonth(1));
    private final DateField to = new DateField(LocalDate.now());
    private final ModernComboBox<BloodGroup> group = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "All blood groups");

    private final StatCard donors = new StatCard("Total donors", "users", Theme.PRIMARY);
    private final StatCard units = new StatCard("Available blood units", "drop", Theme.PRIMARY_DARK);
    private final StatCard hospitals = new StatCard("Hospitals", "hospital", Theme.INFO);
    private final StatCard active = new StatCard("Active emergency requests", "alert", Theme.WARNING);
    private final StatCard completed = new StatCard("Completed requests", "check", Theme.SUCCESS);
    private final StatCard expiring = new StatCard("Expiring within " + AppConfig.EXPIRY_ALERT_DAYS + " days", "clock", Theme.VIOLET);

    private final BarChart availability = new BarChart();
    private final LineChart trend = new LineChart();
    private final DonutChart urgency = new DonutChart();
    private final BarChart wastage = new BarChart();
    private final DonutChart statusDonut = new DonutChart();
    private final DonutChart groupDonut = new DonutChart();

    private final StyledTable<BloodRequest> recentRequests;
    private final StyledTable<Donation> recentDonations;
    private final StyledTable<BloodUnit> expiringTable;
    private final JPanel lowStockList = new JPanel(new GridLayout(0, 1, 0, 8));

    public AnalyticsPanel(DashboardShell shell) {
        super(shell);
        boolean isAdmin = shell.getUser() instanceof Admin;

        recentRequests = new StyledTable<>(new GenericTableModel<BloodRequest>()
                .column("Code", BloodRequest::getRequestCode)
                .column("Group", BloodRequest::getBloodGroup)
                .column("Units", BloodRequest::getUnitsRequired)
                .column("Urgency", BloodRequest::getUrgency)
                .column("Status", BloodRequest::getStatus));
        recentDonations = new StyledTable<>(new GenericTableModel<Donation>()
                .column("Date", Donation::getDonationDate)
                .column("Donor", Donation::getDonorName)
                .column("Group", Donation::getBloodGroup)
                .column("Status", Donation::getStatus));
        expiringTable = new StyledTable<>(new GenericTableModel<BloodUnit>()
                .column("Unit", BloodUnit::getUnitCode)
                .column("Group", BloodUnit::getBloodGroup)
                .column("Bank", BloodUnit::getBankName)
                .column("Expires", u -> DateUtil.format(u.getExpiryDate()) + " (" + DateUtil.relative(u.getExpiryDate()) + ")"));
        expiringTable.setEmptyMessage("No units expiring soon");

        trend.setUnit(" donations");
        urgency.setPalette(Theme.PRIMARY, Theme.WARNING, Theme.INFO);
        urgency.setCenterCaption("requests");
        statusDonut.setPalette(Theme.SUCCESS, Theme.INFO, Theme.VIOLET, Theme.WARNING, Theme.TEXT_MUTED);
        statusDonut.setCenterCaption("units");
        groupDonut.setCenterCaption("available");
        wastage.setColorFunction((k, v) -> Theme.WARNING);
        wastage.setEmptyText("No wasted units in this period");

        group.setPreferredSize(new Dimension(190, 42));
        VStack stack = new VStack(20);
        ModernButton apply = new ModernButton("Apply filters", ModernButton.Variant.PRIMARY, "filter");
        apply.addActionListener(e -> refresh());
        ModernButton reset = new ModernButton("Reset", ModernButton.Variant.SECONDARY);
        reset.addActionListener(e -> {
            from.setDate(LocalDate.now().minusMonths(5).withDayOfMonth(1));
            to.setDate(LocalDate.now());
            group.setSelectedIndex(0);
            refresh();
        });
        RoundedPanel filters = new RoundedPanel(new BorderLayout());
        filters.padding(14, 18, 14, 18);
        filters.add(UIFactory.wrapRow(12, UIFactory.labeled("From", from), UIFactory.labeled("To", to),
                UIFactory.labeled("Blood group", group), bottomAligned(apply), bottomAligned(reset)), BorderLayout.CENTER);
        stack.add(UIFactory.pageHeader(isAdmin ? "Platform analytics" : "Blood bank overview",
                isAdmin ? "Live insights across all participating blood banks."
                        : "Live insights for " + shell.getUser().getDashboardTitle() + "."));
        stack.add(filters);

        JPanel cards = new JPanel(new ResponsiveGridLayout(240, 3, 16, 16));
        cards.setOpaque(false);
        for (StatCard c : new StatCard[]{donors, units, hospitals, active, completed, expiring}) cards.add(c);
        stack.add(cards);

        JPanel charts = new JPanel(new ResponsiveGridLayout(440, 2, 16, 16));
        charts.setOpaque(false);
        charts.add(chartCard("Blood group availability", "Available units · dashed line = low-stock threshold", availability));
        charts.add(chartCard("Monthly donation trend", "Completed donations per month", trend));
        charts.add(chartCard("Emergency requests by urgency", "Requests created in the period", urgency));
        charts.add(chartCard("Blood wastage", "Expired or discarded units per month (SDG 12)", wastage));
        charts.add(chartCard("Inventory status", "All units by storage status", statusDonut));
        charts.add(chartCard("Blood group distribution", "Share of available units", groupDonut));
        stack.add(charts);

        JPanel lists = new JPanel(new ResponsiveGridLayout(440, 2, 16, 16));
        lists.setOpaque(false);
        lists.add(tableCard("Recent emergency requests", "Newest first", recentRequests,
                () -> shell.open(Feature.EMERGENCY_REQUESTS)));
        lists.add(tableCard("Recent donations", "In the selected period", recentDonations,
                () -> shell.open(Feature.DONATIONS)));
        lowStockList.setOpaque(false);
        RoundedPanel low = new RoundedPanel(new BorderLayout());
        low.add(UIFactory.sectionHeader("Low-stock alerts", "Groups below their configured threshold", null), BorderLayout.NORTH);
        low.add(lowStockList, BorderLayout.CENTER);
        lists.add(low);
        lists.add(tableCard("Expiry notifications", "Use these units first (FEFO)", expiringTable,
                () -> shell.open(Feature.INVENTORY)));
        stack.add(lists);
        stack.add(UIFactory.banner("info", AppConfig.MEDICAL_DISCLAIMER, Theme.INFO, Theme.INFO_SOFT));
        add(scrollable(stack), BorderLayout.CENTER);
    }

    private JComponent bottomAligned(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.SOUTH);
        p.setPreferredSize(new Dimension(c.getPreferredSize().width, 66));
        return p;
    }

    private JComponent chartCard(String title, String subtitle, JComponent chart) {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.add(UIFactory.sectionHeader(title, subtitle, null), BorderLayout.NORTH);
        chart.setPreferredSize(new Dimension(400, 240));
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JComponent tableCard(String title, String sub, StyledTable<?> table, Runnable viewAll) {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        ModernButton all = new ModernButton("View all", ModernButton.Variant.GHOST, "arrow-right").small();
        all.addActionListener(e -> viewAll.run());
        card.add(UIFactory.sectionHeader(title, sub, all), BorderLayout.NORTH);
        javax.swing.JScrollPane sp = com.lifelink.ui.components.ModernScrollBarUI.scroll(table);
        sp.setColumnHeaderView(table.getTableHeader());
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.setPreferredSize(new Dimension(400, 270));
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    /** All dashboard data, loaded together in the background. */
    private static class Data {
        DashboardStats stats;
        Map<BloodGroup, Integer> stock, thresholds, low;
        Map<String, Integer> monthly, waste;
        Map<UrgencyLevel, Integer> urgency;
        Map<UnitStatus, Integer> status;
        List<BloodRequest> requests;
        List<Donation> donations;
        List<BloodUnit> expiring;
    }

    @Override
    public void refresh() {
        LocalDate f = from.getDate(), t = to.getDate();
        if (f.isAfter(t)) {
            com.lifelink.ui.components.Dialogs.warning(this, "Check the dates", "'From' must be before 'To'.");
            return;
        }
        BloodGroup g = group.getSelected();
        load(() -> {
            Data d = new Data();
            d.stats = admin.dashboardStats();
            d.stock = inventory.availableByGroup();
            d.thresholds = inventory.thresholds();
            d.low = inventory.lowStock();
            d.monthly = admin.monthlyDonations(f, t, g);
            d.waste = admin.monthlyWastage(f, t, g);
            d.urgency = admin.requestsByUrgency(f, t, g);
            d.status = inventory.statusCounts(g);
            d.requests = requests.history(null, null, g, f, t, null);
            d.donations = donations.list(f, t, g);
            d.expiring = inventory.expiring(AppConfig.EXPIRY_ALERT_DAYS);
            return d;
        }, this::show);
    }

    private void show(Data d) {
        BloodGroup g = group.getSelected();
        donors.setValue(d.stats.getTotalDonors());
        donors.setHint("active donor accounts");
        int avail = g == null ? d.stats.getAvailableUnits() : d.stock.getOrDefault(g, 0);
        units.setValue(avail);
        units.setHint(g == null ? "all groups, unexpired" : "group " + g);
        hospitals.setValue(d.stats.getTotalHospitals());
        hospitals.setHint(d.stats.getTotalBanks() + " active blood banks");
        active.setValue(d.stats.getActiveRequests());
        active.setHint("pending or processing");
        completed.setValue(d.stats.getCompletedRequests());
        completed.setHint("fulfilled requests (all time)");
        expiring.setValue(d.stats.getExpiringUnits());
        expiring.setHint(d.stats.getExpiredOrDiscardedUnits() + " expired / discarded overall");

        Map<String, Integer> bars = new LinkedHashMap<>();
        Map<String, Integer> th = new LinkedHashMap<>();
        Map<String, Integer> donut = new LinkedHashMap<>();
        for (BloodGroup bg : BloodGroup.values()) {
            bars.put(bg.getLabel(), d.stock.getOrDefault(bg, 0));
            th.put(bg.getLabel(), d.thresholds.getOrDefault(bg, 0));
            if (d.stock.getOrDefault(bg, 0) > 0) donut.put(bg.getLabel(), d.stock.get(bg));
        }
        availability.setThresholds(th);
        availability.setColorFunction((k, v) -> {
            if (g != null && !k.equals(g.getLabel())) return Theme.PRIMARY_SOFT_2;
            int t = th.getOrDefault(k, 0);
            return v.intValue() < t ? Theme.WARNING : Theme.PRIMARY;
        });
        availability.setData(bars);
        trend.setData(d.monthly);
        Map<String, Integer> urg = new LinkedHashMap<>();
        for (Map.Entry<UrgencyLevel, Integer> e : d.urgency.entrySet()) urg.put(e.getKey().getLabel(), e.getValue());
        urgency.setData(urg);
        wastage.setData(d.waste);
        Map<String, Integer> st = new LinkedHashMap<>();
        for (Map.Entry<UnitStatus, Integer> e : d.status.entrySet()) st.put(e.getKey().getLabel(), e.getValue());
        statusDonut.setData(st);
        groupDonut.setData(donut);

        recentRequests.setRows(d.requests.subList(0, Math.min(8, d.requests.size())));
        recentDonations.setRows(d.donations.subList(0, Math.min(8, d.donations.size())));
        expiringTable.setRows(d.expiring);

        lowStockList.removeAll();
        if (d.low.isEmpty()) {
            lowStockList.add(UIFactory.banner("check", "All blood groups are at or above their thresholds.",
                    Theme.SUCCESS, Theme.SUCCESS_SOFT));
        } else {
            for (Map.Entry<BloodGroup, Integer> e : d.low.entrySet()) {
                Color fg = e.getValue() == 0 ? Theme.PRIMARY : Theme.WARNING;
                Color bg = e.getValue() == 0 ? Theme.PRIMARY_SOFT : Theme.WARNING_SOFT;
                lowStockList.add(UIFactory.banner("alert", e.getKey() + ": " + e.getValue() + " unit(s) available — threshold "
                        + d.thresholds.get(e.getKey()) + ". Consider a targeted donation drive.", fg, bg));
            }
        }
        lowStockList.revalidate();
        lowStockList.repaint();
    }
}

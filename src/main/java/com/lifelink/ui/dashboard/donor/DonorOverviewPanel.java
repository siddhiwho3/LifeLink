package com.lifelink.ui.dashboard.donor;

import com.lifelink.controller.DonorController;
import com.lifelink.enums.Feature;
import com.lifelink.model.Appointment;
import com.lifelink.model.DonationHistoryEntry;
import com.lifelink.model.Donor;
import com.lifelink.model.EligibilityQuestionnaire;
import com.lifelink.ui.components.Badges;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.Logo;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernScrollBarUI;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.StatCard;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.VStack;
import com.lifelink.ui.components.WrapLabel;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

/** Donor home: greeting, availability, key numbers, quick actions and recent activity. */
public class DonorOverviewPanel extends BasePanel {

    private final DonorController controller = new DonorController();
    private final JLabel greeting = UIFactory.label(" ", Theme.H1, Color.WHITE);
    private final JLabel groupLabel = UIFactory.label(" ", Theme.font(java.awt.Font.BOLD, 54), Color.WHITE);
    private final JLabel availability = UIFactory.label(" ", Theme.BODY_BOLD, Theme.PRIMARY_SOFT);
    private final ModernButton toggle = new ModernButton("Update availability", ModernButton.Variant.LIGHT, "activity");
    private final StatCard total = new StatCard("Total donations", "heart", Theme.PRIMARY);
    private final StatCard last = new StatCard("Last donation", "calendar", Theme.INFO);
    private final StatCard next = new StatCard("Next donation reminder", "clock", Theme.SUCCESS);
    private final StatCard upcoming = new StatCard("Upcoming appointment", "hospital", Theme.VIOLET);
    private final StyledTable<DonationHistoryEntry> activity;

    public DonorOverviewPanel(DashboardShell shell) {
        super(shell);
        activity = new StyledTable<>(new GenericTableModel<DonationHistoryEntry>()
                .column("When", DonationHistoryEntry::getEventTime, 170)
                .column("Event", e -> e.getEventType().replace('_', ' '), 180)
                .column("Details", DonationHistoryEntry::getDescription, 420));

        VStack stack = new VStack(20);
        stack.add(buildHero());
        JPanel cards = new JPanel(new ResponsiveGridLayout(230, 4, 16, 16));
        cards.setOpaque(false);
        cards.add(total);
        cards.add(last);
        cards.add(next);
        cards.add(upcoming);
        stack.add(cards);

        JPanel actions = new JPanel(new ResponsiveGridLayout(240, 3, 16, 16));
        actions.setOpaque(false);
        actions.add(actionCard("calendar", "Book a donation", "Choose a blood bank and a time that suits you.",
                () -> shell.open(Feature.MY_APPOINTMENTS)));
        actions.add(actionCard("drop", "See who needs your blood", "Active requests you could preliminarily help with.",
                () -> shell.open(Feature.DONATION_OPPORTUNITIES)));
        actions.add(actionCard("hospital", "Find a blood bank", "Participating banks near you and their stock.",
                () -> shell.open(Feature.BLOOD_BANKS)));
        stack.add(actions);

        RoundedPanel act = new RoundedPanel(new BorderLayout());
        act.add(UIFactory.sectionHeader("Recent activity", "Your donation timeline", null), BorderLayout.NORTH);
        javax.swing.JScrollPane sp = ModernScrollBarUI.scroll(activity);
        sp.setColumnHeaderView(activity.getTableHeader());
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.setPreferredSize(new Dimension(400, 260));
        act.add(sp, BorderLayout.CENTER);
        stack.add(act);
        stack.add(UIFactory.banner("info", EligibilityQuestionnaire.DISCLAIMER, Theme.INFO, Theme.INFO_SOFT));
        add(scrollable(stack), BorderLayout.CENTER);

        toggle.addActionListener(e -> shell.open(Feature.MY_PROFILE));
    }

    private JComponent buildHero() {
        JPanel hero = new JPanel(new BorderLayout(24, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), getHeight(), Theme.PRIMARY_DARK));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                Logo.paintMark(g2, getWidth() - 200, 10, 170, Theme.alpha(Color.WHITE, 30), Theme.alpha(Color.WHITE, 10),
                        Theme.alpha(Color.WHITE, 50));
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(30, 32, 30, 32));
        JPanel text = new JPanel(new BorderLayout(0, 8));
        text.setOpaque(false);
        text.add(greeting, BorderLayout.NORTH);
        text.add(new WrapLabel("Thank you for being part of LIFE-LINK. Your generosity keeps blood available when it is needed most.",
                Theme.BODY, Theme.PRIMARY_SOFT), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(availability, BorderLayout.NORTH);
        bottom.add(UIFactory.row(0, toggle), BorderLayout.SOUTH);
        text.add(bottom, BorderLayout.SOUTH);
        hero.add(text, BorderLayout.CENTER);
        JPanel g = new JPanel(new BorderLayout());
        g.setOpaque(false);
        g.add(UIFactory.label("YOUR BLOOD GROUP", Theme.SMALL_BOLD, Theme.PRIMARY_SOFT_2), BorderLayout.NORTH);
        g.add(groupLabel, BorderLayout.CENTER);
        g.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 120));
        hero.add(g, BorderLayout.EAST);
        return hero;
    }

    private JComponent actionCard(String icon, String title, String text, Runnable action) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(14, 0));
        c.padding(18, 18, 18, 18);
        JLabel i = new JLabel(com.lifelink.ui.components.Icons.get(icon, 26, Theme.PRIMARY));
        i.setVerticalAlignment(JLabel.TOP);
        c.add(i, BorderLayout.WEST);
        JPanel t = new JPanel(new BorderLayout(0, 4));
        t.setOpaque(false);
        t.add(UIFactory.label(title, Theme.TITLE, Theme.TEXT), BorderLayout.NORTH);
        t.add(new WrapLabel(text, Theme.SMALL, Theme.TEXT_SECONDARY), BorderLayout.CENTER);
        c.add(t, BorderLayout.CENTER);
        ModernButton go = new ModernButton("", ModernButton.Variant.GHOST, "arrow-right");
        go.addActionListener(e -> action.run());
        c.add(go, BorderLayout.EAST);
        c.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        c.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { action.run(); }
        });
        return c;
    }

    @Override
    public void refresh() {
        load(() -> {
            Object[] r = new Object[3];
            r[0] = controller.reloadCurrentDonor();
            r[1] = controller.myAppointments();
            r[2] = controller.myHistory();
            return r;
        }, r -> {
            Donor d = (Donor) r[0];
            @SuppressWarnings("unchecked") List<Appointment> appts = (List<Appointment>) r[1];
            @SuppressWarnings("unchecked") List<DonationHistoryEntry> hist = (List<DonationHistoryEntry>) r[2];
            greeting.setText("Hello, " + d.getFullName().split(" ")[0] + "!");
            groupLabel.setText(d.getBloodGroup().getLabel());
            availability.setText((d.isAvailable() ? "●  Available to donate" : "○  Currently unavailable")
                    + (d.isContactConsent() ? "  ·  open to urgent contact" : "  ·  not open to contact"));
            total.setValue(d.getTotalDonations());
            total.setHint("Donor ID D-" + d.getDonorId());
            last.setValue(d.getLastDonationDate() == null ? "—" : DateUtil.format(d.getLastDonationDate()));
            last.setHint(d.getLastDonationDate() == null ? "no donation recorded yet" : DateUtil.relative(d.getLastDonationDate()));
            if (d.isWithinDonationInterval()) {
                next.setValue(d.getDaysUntilNextReminder() + " days");
                next.setHint("from " + DateUtil.format(d.getNextReminderDate()));
            } else {
                next.setValue("Now");
                next.setHint("you may book an appointment");
            }
            Appointment up = null;
            for (Appointment a : appts) {
                if (a.isUpcoming() && (up == null || a.getAppointmentTime().isBefore(up.getAppointmentTime()))) up = a;
            }
            upcoming.setValue(up == null ? "None" : DateUtil.format(up.getAppointmentTime().toLocalDate()));
            upcoming.setHint(up == null ? "book one in Appointments" : up.getBankName());
            activity.setRows(hist);
        });
    }
}

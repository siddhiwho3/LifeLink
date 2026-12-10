package com.lifelink.ui.pages;

import com.lifelink.controller.PublicController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.model.DashboardStats;
import com.lifelink.ui.components.Badges;
import com.lifelink.ui.components.BloodGroupCard;
import com.lifelink.ui.components.HeroIllustration;
import com.lifelink.ui.components.Icons;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.StatCard;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.WrapLabel;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

/** The landing page shown at launch. All statistics are read from MySQL. */
public class HomePage extends PublicPage {

    private final PublicController controller = new PublicController();
    private final StatCard donorsCard = new StatCard("Registered donors", "users", Theme.PRIMARY);
    private final StatCard unitsCard = new StatCard("Blood units available", "drop", Theme.PRIMARY_DARK);
    private final StatCard donationsCard = new StatCard("Successful donations", "heart", Theme.SUCCESS);
    private final StatCard requestsCard = new StatCard("Active emergency requests", "alert", Theme.WARNING);
    private final Map<BloodGroup, BloodGroupCard> groupCards = new EnumMap<>(BloodGroup.class);
    private final JLabel updatedLabel = UIFactory.muted(" ");
    private final JLabel emergencyCount = UIFactory.label(" ", Theme.BODY_BOLD, Color.WHITE);

    public HomePage(PublicSite site) {
        super(site);
        band(buildHero(), Theme.SURFACE, 28, 36);
        band(buildStats(), Theme.SURFACE, 8, 56);
        band(buildHowItWorks(), Theme.BG, 64, 64);
        band(buildAvailability(), Theme.SURFACE, 64, 64);
        band(buildEmergency(), Theme.BG, 64, 72);
        addFooter();
    }

    // ------------------------------------------------------------------ hero

    private JComponent buildHero() {
        JPanel hero = new JPanel(new ResponsiveGridLayout(440, 2, 40, 24)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(new GradientPaint(0, 0, Theme.SURFACE, getWidth(), getHeight(), Theme.PRIMARY_SOFT));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(48, 48, 40, 32));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JComponent pill = Badges.of("SDG 3 · Good Health  ·  SDG 12 · Less Wastage", Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT_2);
        pill.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(pill);
        left.add(Box.createVerticalStrut(22));

        JLabel h1 = new JLabel("<html>Every Drop Counts.<br><span style='color:#C8102E'>Every Donor Matters.</span></html>");
        h1.setFont(Theme.DISPLAY);
        h1.setForeground(Theme.TEXT);
        h1.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(h1);
        left.add(Box.createVerticalStrut(18));

        WrapLabel sub = new WrapLabel("LIFE-LINK connects voluntary blood donors, blood banks and hospitals in one place. "
                + "Find available blood in seconds, respond to emergency requests by priority, and keep every unit "
                + "tracked from collection to use — so less blood expires and more patients are reached in time.",
                Theme.font(java.awt.Font.PLAIN, 16), Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(sub);
        left.add(Box.createVerticalStrut(28));

        ModernButton find = new ModernButton("Find Blood", ModernButton.Variant.PRIMARY, "search");
        find.addActionListener(e -> site.navigate(PublicSite.FIND));
        ModernButton donate = new ModernButton("Become a Donor", ModernButton.Variant.OUTLINE, "heart");
        donate.addActionListener(e -> site.navigate(PublicSite.REGISTER));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(find);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(donate);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(buttons);
        left.add(Box.createVerticalStrut(28));

        JPanel trust = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        trust.setOpaque(false);
        trust.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String t : new String[]{"Live inventory", "Priority emergency queue", "Privacy-first"}) {
            JLabel l = UIFactory.label(t, Theme.SMALL_BOLD, Theme.TEXT_SECONDARY);
            l.setIcon(Icons.get("check", 16, Theme.SUCCESS));
            l.setIconTextGap(6);
            l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
            trust.add(l);
        }
        left.add(trust);

        JPanel leftWrap = new JPanel(new BorderLayout());
        leftWrap.setOpaque(false);
        leftWrap.add(left, BorderLayout.CENTER);
        leftWrap.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        HeroIllustration art = new HeroIllustration();
        art.setPreferredSize(new Dimension(440, 400));
        hero.add(leftWrap);
        hero.add(art);
        return hero;
    }

    // ------------------------------------------------------------------ stats

    private JComponent buildStats() {
        JPanel wrap = new JPanel(new BorderLayout(0, 18));
        wrap.setOpaque(false);
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel t = UIFactory.label("Live platform statistics", Theme.H3, Theme.TEXT);
        JLabel live = UIFactory.label("  LIVE", Theme.SMALL_BOLD, Theme.SUCCESS);
        live.setIcon(Icons.filled("drop", 10, Theme.SUCCESS));
        JPanel tl = UIFactory.row(4, t, live);
        head.add(tl, BorderLayout.WEST);
        head.add(updatedLabel, BorderLayout.EAST);
        wrap.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new ResponsiveGridLayout(240, 4, 18, 18));
        grid.setOpaque(false);
        grid.add(donorsCard);
        grid.add(unitsCard);
        grid.add(donationsCard);
        grid.add(requestsCard);
        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    // ------------------------------------------------------------------ how it works

    private JComponent buildHowItWorks() {
        JPanel wrap = new JPanel(new BorderLayout(0, 28));
        wrap.setOpaque(false);
        wrap.add(sectionTitle("How it works", "Four simple steps from a willing donor to a patient in need."), BorderLayout.NORTH);

        JPanel grid = new JPanel(new ResponsiveGridLayout(240, 4, 18, 18));
        grid.setOpaque(false);
        String[][] steps = {
                {"user", "Register as a donor", "Create an account, complete a short preliminary questionnaire and choose whether you are open to being contacted."},
                {"search", "Search for available blood", "Check live stock by blood group and city across participating blood banks."},
                {"hospital", "Connect with a blood bank", "Staff verify requests, match compatible inventory and allocate units — first-expiry-first-out."},
                {"heart", "Help save lives", "Book a donation appointment. Every recorded donation is tracked and receipted."}
        };
        for (int i = 0; i < steps.length; i++) grid.add(stepCard(i + 1, steps[i][0], steps[i][1], steps[i][2]));
        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent stepCard(int n, String icon, String title, String text) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14));
        card.padding(24, 22, 24, 22);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JComponent tile = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(52, 52); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, 52, 52, 16, 16);
                Icons.paint(g2, icon, 13, 13, 26, Color.WHITE, false);
                g2.dispose();
            }
        };
        top.add(tile, BorderLayout.WEST);
        JLabel num = UIFactory.label(String.format("%02d", n), Theme.H2, Theme.PRIMARY_SOFT_2);
        top.add(num, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);
        JPanel text2 = new JPanel(new BorderLayout(0, 8));
        text2.setOpaque(false);
        text2.add(UIFactory.label(title, Theme.TITLE, Theme.TEXT), BorderLayout.NORTH);
        text2.add(new WrapLabel(text, Theme.SMALL, Theme.TEXT_SECONDARY), BorderLayout.CENTER);
        card.add(text2, BorderLayout.CENTER);
        return card;
    }

    // ------------------------------------------------------------------ availability

    private JComponent buildAvailability() {
        JPanel wrap = new JPanel(new BorderLayout(0, 24));
        wrap.setOpaque(false);
        ModernButton findBtn = new ModernButton("Search by city", ModernButton.Variant.SECONDARY, "arrow-right");
        findBtn.addActionListener(e -> site.navigate(PublicSite.FIND));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(sectionTitle("Blood availability", "Available, unexpired units across all participating blood banks."), BorderLayout.CENTER);
        JPanel btnWrap = new JPanel(new BorderLayout());
        btnWrap.setOpaque(false);
        btnWrap.add(findBtn, BorderLayout.SOUTH);
        head.add(btnWrap, BorderLayout.EAST);
        wrap.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new ResponsiveGridLayout(230, 4, 18, 18));
        grid.setOpaque(false);
        for (BloodGroup g : BloodGroup.values()) {
            BloodGroupCard c = new BloodGroupCard(g);
            c.setPreferredSize(new Dimension(230, 162));
            groupCards.put(g, c);
            grid.add(c);
        }
        wrap.add(grid, BorderLayout.CENTER);
        wrap.add(UIFactory.banner("info", AppConfig.MEDICAL_DISCLAIMER, Theme.INFO, Theme.INFO_SOFT), BorderLayout.SOUTH);
        return wrap;
    }

    // ------------------------------------------------------------------ emergency

    private JComponent buildEmergency() {
        JPanel panel = new JPanel(new BorderLayout(24, 16)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), getHeight(), Theme.PRIMARY_DARK));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.setColor(Theme.alpha(Color.WHITE, 18));
                g2.fillOval(getWidth() - 260, -80, 340, 340);
                g2.fillOval(getWidth() - 140, getHeight() - 120, 220, 220);
                Icons.paint(g2, "activity", getWidth() - 230, 30, 150, Theme.alpha(Color.WHITE, 40), false);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JComponent tag = Badges.of("EMERGENCY", Theme.PRIMARY, Color.WHITE);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(tag);
        text.add(Box.createVerticalStrut(16));
        JLabel h = new JLabel("<html>Someone needs blood.<br>You could be their lifeline.</html>");
        h.setFont(Theme.H1);
        h.setForeground(Color.WHITE);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(h);
        text.add(Box.createVerticalStrut(12));
        emergencyCount.setAlignmentX(Component.LEFT_ALIGNMENT);
        emergencyCount.setForeground(Theme.PRIMARY_SOFT_2);
        text.add(emergencyCount);
        text.add(Box.createVerticalStrut(24));

        ModernButton view = new ModernButton("View Emergency Requests", ModernButton.Variant.LIGHT, "alert");
        view.addActionListener(e -> site.navigate(PublicSite.EMERGENCY));
        ModernButton reg = new ModernButton("Register to donate", ModernButton.Variant.LIGHT, "heart");
        reg.addActionListener(e -> site.navigate(PublicSite.REGISTER));
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        b.setOpaque(false);
        b.add(view);
        b.add(Box.createHorizontalStrut(12));
        b.add(reg);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(b);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private JComponent sectionTitle(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = UIFactory.label(title, Theme.H1, Theme.TEXT);
        p.add(t);
        p.add(Box.createVerticalStrut(6));
        p.add(UIFactory.label(subtitle, Theme.BODY, Theme.TEXT_SECONDARY));
        return p;
    }

    // ------------------------------------------------------------------ data

    @Override
    public void refresh() {
        super.refresh();
        if (!site.getFrame().isDatabaseOnline()) {
            updatedLabel.setText("Database offline — start MySQL to see live figures");
            emergencyCount.setText(" ");
            return;
        }
        load(() -> {
            Object[] r = new Object[3];
            r[0] = controller.homeStats();
            r[1] = controller.availability();
            r[2] = controller.thresholds();
            return r;
        }, r -> {
            DashboardStats s = (DashboardStats) r[0];
            @SuppressWarnings("unchecked") Map<BloodGroup, Integer> stock = (Map<BloodGroup, Integer>) r[1];
            @SuppressWarnings("unchecked") Map<BloodGroup, Integer> th = (Map<BloodGroup, Integer>) r[2];
            donorsCard.setValue(s.getTotalDonors());
            donorsCard.setHint("active donor accounts");
            unitsCard.setValue(s.getAvailableUnits());
            unitsCard.setHint(s.getTotalBanks() + " participating blood banks");
            donationsCard.setValue(s.getSuccessfulDonations());
            donationsCard.setHint("completed & recorded");
            requestsCard.setValue(s.getActiveRequests());
            requestsCard.setHint(s.getCompletedRequests() + " requests fulfilled so far");
            int max = 1;
            for (int v : stock.values()) max = Math.max(max, v);
            for (BloodGroup g : BloodGroup.values()) {
                int t = th.getOrDefault(g, AppConfig.DEFAULT_LOW_STOCK_THRESHOLD);
                groupCards.get(g).setData(stock.getOrDefault(g, 0), t, Math.max(max, t * 2));
            }
            emergencyCount.setText(s.getActiveRequests() == 0
                    ? "No active emergency requests right now — thank you, donors!"
                    : s.getActiveRequests() + " active emergency request(s) are waiting to be fulfilled.");
            updatedLabel.setText("Updated " + LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")) + " · from MySQL");
        });
    }
}

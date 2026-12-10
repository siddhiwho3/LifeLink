package com.lifelink.ui.pages;

import com.lifelink.ui.components.Icons;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.RoundedPanel;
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

/** About Us: mission, the problem we address, SDG alignment, user roles and disclaimers. */
public class AboutPage extends PublicPage {

    public AboutPage(PublicSite site) {
        super(site);
        band(buildIntro(), Theme.SURFACE, 40, 48);
        band(buildProblem(), Theme.BG, 56, 56);
        band(buildSdgs(), Theme.SURFACE, 56, 56);
        band(buildRoles(), Theme.BG, 56, 56);
        band(buildResponsible(), Theme.SURFACE, 48, 64);
        addFooter();
    }

    private JComponent buildIntro() {
        JPanel p = new JPanel(new BorderLayout(0, 18)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY_DARK, getWidth(), getHeight(), Theme.PRIMARY));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                Icons.paint(g2, "heart", getWidth() - 220, 20, 200, Theme.alpha(Color.WHITE, 30), false);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel kicker = UIFactory.label("ABOUT LIFE-LINK", Theme.SMALL_BOLD, Theme.PRIMARY_SOFT_2);
        kicker.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(kicker);
        text.add(Box.createVerticalStrut(12));
        JLabel h = new JLabel("<html>Technology that brings donors and<br>patients together — faster.</html>");
        h.setFont(Theme.H1);
        h.setForeground(Color.WHITE);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(h);
        text.add(Box.createVerticalStrut(16));
        WrapLabel w = new WrapLabel("LIFE-LINK is a smart blood donation and emergency blood bank management system. "
                + "It gives donors a simple way to register and book donations, gives blood bank staff a live inventory "
                + "with expiry tracking and smart matching, and gives administrators analytics and reports to plan better.",
                Theme.font(java.awt.Font.PLAIN, 16), Theme.PRIMARY_SOFT);
        w.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(w);
        p.add(text, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildProblem() {
        JPanel wrap = new JPanel(new BorderLayout(0, 24));
        wrap.setOpaque(false);
        wrap.add(heading("The problem we address", "Blood cannot be manufactured — it has to be donated, stored safely and used before it expires."),
                BorderLayout.NORTH);
        JPanel grid = new JPanel(new ResponsiveGridLayout(320, 3, 18, 18));
        grid.setOpaque(false);
        grid.add(card("clock", "Delays in emergencies",
                "Families and hospitals often call blood banks one by one. LIFE-LINK shows live availability and ranks "
              + "requests by urgency so critical cases are handled first.", Theme.PRIMARY));
        grid.add(card("trash", "Avoidable wastage",
                "Units that are not used before their expiry date are discarded. Expiry alerts and first-expiry-first-out "
              + "allocation help use the oldest safe units first.", Theme.WARNING));
        grid.add(card("users", "Hard-to-reach donors",
                "Willing donors are scattered. Donors can mark themselves available and agree to be contacted, so staff "
              + "can see who has volunteered — and nobody else.", Theme.INFO));
        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent buildSdgs() {
        JPanel wrap = new JPanel(new BorderLayout(0, 24));
        wrap.setOpaque(false);
        wrap.add(heading("Aligned with the UN Sustainable Development Goals", null), BorderLayout.NORTH);
        JPanel grid = new JPanel(new ResponsiveGridLayout(420, 2, 18, 18));
        grid.setOpaque(false);
        grid.add(sdg("3", "Good Health and Well-being", new Color(0x4C9F38),
                "Timely access to safe blood is essential for surgery, trauma care, childbirth complications and many "
              + "chronic conditions. Smart matching and a priority queue shorten the time between a request and a response."));
        grid.add(sdg("12", "Responsible Consumption and Production", new Color(0xBF8B2E),
                "Donated blood is a precious, perishable resource. Inventory thresholds, expiry monitoring and wastage "
              + "reports make waste visible and help blood banks plan collection drives to match real demand."));
        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent buildRoles() {
        JPanel wrap = new JPanel(new BorderLayout(0, 24));
        wrap.setOpaque(false);
        wrap.add(heading("Three roles, one platform", "Each role has its own dashboard and permissions."), BorderLayout.NORTH);
        JPanel grid = new JPanel(new ResponsiveGridLayout(320, 3, 18, 18));
        grid.setOpaque(false);
        grid.add(card("heart", "Donors",
                "Register with a preliminary questionnaire, manage your profile and availability, book appointments, "
              + "see donation requests you could help with and download donation receipts.", Theme.PRIMARY));
        grid.add(card("hospital", "Blood bank / hospital staff",
                "Manage inventory, record donations, process emergency requests with smart matching and allocation, "
              + "and view donors who agreed to be contacted.", Theme.SUCCESS));
        grid.add(card("shield", "Administrators",
                "Analytics dashboard, hospitals and blood banks, staff accounts, stock thresholds, reports, backups "
              + "and a complete audit log of important actions.", Theme.VIOLET));
        wrap.add(grid, BorderLayout.CENTER);
        ModernButton join = new ModernButton("Become a Donor", ModernButton.Variant.PRIMARY, "heart");
        join.addActionListener(e -> site.navigate(PublicSite.REGISTER));
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        b.setOpaque(false);
        b.add(join);
        wrap.add(b, BorderLayout.SOUTH);
        return wrap;
    }

    private JComponent buildResponsible() {
        JPanel wrap = new JPanel(new BorderLayout(0, 16));
        wrap.setOpaque(false);
        wrap.add(heading("Responsible by design", null), BorderLayout.NORTH);
        JPanel stack = new JPanel(new ResponsiveGridLayout(420, 1, 12, 12));
        stack.setOpaque(false);
        stack.add(UIFactory.banner("alert", AppConfig.MEDICAL_DISCLAIMER, Theme.PRIMARY, Theme.PRIMARY_SOFT));
        stack.add(UIFactory.banner("info", "The donor questionnaire is a basic preliminary check only. Final eligibility is "
                + "always determined by qualified medical professionals before every donation. Questionnaire answers are not stored.",
                Theme.WARNING, Theme.WARNING_SOFT));
        stack.add(UIFactory.banner("lock", "Passwords are stored as salted PBKDF2 hashes. Public pages never show donor "
                + "details, and patient references and phone numbers are masked. Demo data contains no real patient information.",
                Theme.SUCCESS, Theme.SUCCESS_SOFT));
        stack.add(UIFactory.banner("globe", AppConfig.SIMULATION_NOTICE, Theme.INFO, Theme.INFO_SOFT));
        wrap.add(stack, BorderLayout.CENTER);
        return wrap;
    }

    // ---------------------------------------------------------------- helpers

    private JComponent heading(String title, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(UIFactory.label(title, Theme.H2, Theme.TEXT));
        if (sub != null) {
            p.add(Box.createVerticalStrut(6));
            p.add(UIFactory.label(sub, Theme.BODY, Theme.TEXT_SECONDARY));
        }
        return p;
    }

    private JComponent card(String icon, String title, String text, Color accent) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 12));
        c.padding(24, 22, 24, 22);
        JComponent tile = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(46, 46); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.mix(accent, Color.WHITE, 0.88));
                g2.fillRoundRect(0, 0, 46, 46, 14, 14);
                Icons.paint(g2, icon, 11, 11, 24, accent, false);
                g2.dispose();
            }
        };
        JPanel t = new JPanel(new BorderLayout());
        t.setOpaque(false);
        t.add(tile, BorderLayout.WEST);
        c.add(t, BorderLayout.NORTH);
        JPanel body2 = new JPanel(new BorderLayout(0, 8));
        body2.setOpaque(false);
        body2.add(UIFactory.label(title, Theme.TITLE, Theme.TEXT), BorderLayout.NORTH);
        body2.add(new WrapLabel(text, Theme.SMALL, Theme.TEXT_SECONDARY), BorderLayout.CENTER);
        c.add(body2, BorderLayout.CENTER);
        return c;
    }

    private JComponent sdg(String num, String title, Color color, String text) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(18, 0));
        c.padding(24, 24, 24, 24);
        JLabel n = new JLabel(num, JLabel.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        n.setFont(Theme.H1);
        n.setForeground(Color.WHITE);
        n.setPreferredSize(new Dimension(72, 72));
        JPanel nw = new JPanel(new BorderLayout());
        nw.setOpaque(false);
        nw.add(n, BorderLayout.NORTH);
        c.add(nw, BorderLayout.WEST);
        JPanel t = new JPanel(new BorderLayout(0, 8));
        t.setOpaque(false);
        t.add(UIFactory.label("SDG " + num + " · " + title, Theme.TITLE, Theme.TEXT), BorderLayout.NORTH);
        t.add(new WrapLabel(text, Theme.SMALL, Theme.TEXT_SECONDARY), BorderLayout.CENTER);
        c.add(t, BorderLayout.CENTER);
        return c;
    }
}

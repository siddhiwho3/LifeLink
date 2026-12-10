package com.lifelink.ui.pages;

import com.lifelink.ui.components.Icons;
import com.lifelink.ui.components.Logo;
import com.lifelink.ui.components.MaxWidthLayout;
import com.lifelink.ui.components.ResponsiveGridLayout;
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
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Year;

/** Dark footer: about, quick links, contact and SDG references. */
public class SiteFooter extends JPanel {

    private static final Color FG = new Color(0xD1D5DB);
    private static final Color FG_MUTED = new Color(0x9CA3AF);

    public SiteFooter(PublicSite site) {
        super(new MaxWidthLayout(PublicPage.CONTENT_WIDTH));
        setBackground(Theme.DARK);
        setBorder(BorderFactory.createEmptyBorder(52, 32, 28, 32));

        JPanel inner = new JPanel(new BorderLayout(0, 28));
        inner.setOpaque(false);

        JPanel grid = new JPanel(new ResponsiveGridLayout(230, 4, 36, 28));
        grid.setOpaque(false);

        // about
        JPanel about = column();
        about.add(new Logo(true, 28));
        about.add(Box.createVerticalStrut(14));
        about.add(new WrapLabel("LIFE-LINK connects voluntary blood donors, blood banks and hospitals on one platform — "
                + "making blood easier to find in emergencies and reducing wastage through smarter inventory management.",
                Theme.SMALL, FG_MUTED));
        grid.add(about);

        // quick links
        JPanel quick = column();
        quick.add(heading("Quick Links"));
        for (String p : new String[]{PublicSite.HOME, PublicSite.ABOUT, PublicSite.FIND, PublicSite.REGISTER,
                PublicSite.EMERGENCY, PublicSite.LOGIN}) {
            JLabel l = UIFactory.label(p, Theme.SMALL, FG);
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            l.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { site.navigate(p); }
                @Override public void mouseEntered(MouseEvent e) { l.setForeground(Color.WHITE); }
                @Override public void mouseExited(MouseEvent e) { l.setForeground(FG); }
            });
            quick.add(l);
        }
        grid.add(quick);

        // contact
        JPanel contact = column();
        contact.add(heading("Contact"));
        contact.add(iconLine("mail", AppConfig.CONTACT_EMAIL));
        contact.add(iconLine("phone", AppConfig.CONTACT_PHONE));
        contact.add(iconLine("pin", "Academic project · Department of Computer Engineering"));
        contact.add(iconLine("clock", "Emergency requests accepted 24 × 7"));
        grid.add(contact);

        // SDGs
        JPanel sdg = column();
        sdg.add(heading("UN SDG Alignment"));
        sdg.add(sdgChip("3", "Good Health and Well-being", new Color(0x4C9F38)));
        sdg.add(Box.createVerticalStrut(10));
        sdg.add(sdgChip("12", "Responsible Consumption and Production", new Color(0xBF8B2E)));
        sdg.add(Box.createVerticalStrut(10));
        sdg.add(new WrapLabel("Faster matching supports SDG 3; first-expiry-first-out allocation and expiry alerts reduce blood wastage (SDG 12).",
                Theme.SMALL, FG_MUTED));
        grid.add(sdg);

        for (Component col : grid.getComponents())
            for (Component c : ((JPanel) col).getComponents()) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(grid, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(16, 6));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x3A2F32)));
        JLabel copy = UIFactory.label("© " + Year.now() + " " + AppConfig.APP_NAME + " · v" + AppConfig.VERSION
                + " · Object-Oriented Programming semester project", Theme.SMALL, FG_MUTED);
        copy.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        WrapLabel notice = new WrapLabel(AppConfig.SIMULATION_NOTICE, Theme.SMALL, FG_MUTED);
        bottom.add(copy, BorderLayout.NORTH);
        bottom.add(notice, BorderLayout.CENTER);
        inner.add(bottom, BorderLayout.SOUTH);
        add(inner);
    }

    private JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private JComponent heading(String text) {
        JLabel l = UIFactory.label(text, Theme.TITLE, Color.WHITE);
        l.setBorder(BorderFactory.createEmptyBorder(4, 0, 12, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JComponent iconLine(String icon, String text) {
        JLabel l = UIFactory.label(text, Theme.SMALL, FG);
        l.setIcon(Icons.get(icon, 16, Theme.PRIMARY_SOFT_2));
        l.setIconTextGap(10);
        l.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        return l;
    }

    private JComponent sdgChip(String number, String text, Color color) {
        JPanel p = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(new Color(0x2A2225));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 10));
        JLabel n = new JLabel(number, JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        n.setFont(Theme.TITLE);
        n.setForeground(Color.WHITE);
        n.setPreferredSize(new java.awt.Dimension(36, 36));
        p.add(n, BorderLayout.WEST);
        JPanel t = new JPanel(new BorderLayout());
        t.setOpaque(false);
        t.add(UIFactory.label("SDG " + number, Theme.SMALL_BOLD, Color.WHITE), BorderLayout.NORTH);
        t.add(new WrapLabel(text, Theme.SMALL, FG), BorderLayout.CENTER);
        p.add(t, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
}

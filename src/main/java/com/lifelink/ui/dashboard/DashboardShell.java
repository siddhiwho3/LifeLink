package com.lifelink.ui.dashboard;

import com.lifelink.controller.PublicController;
import com.lifelink.enums.Feature;
import com.lifelink.model.User;
import com.lifelink.ui.MainFrame;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.Icons;
import com.lifelink.ui.components.Logo;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.pages.PublicSite;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.AsyncTask;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

/**
 * Dashboard frame for a logged-in user: sidebar + top bar + content.
 * The sidebar is built from user.getAccessibleFeatures() — RUNTIME POLYMORPHISM:
 * a Donor, HospitalStaff or Admin object each returns its own list.
 */
public class DashboardShell extends JPanel {

    private final MainFrame frame;
    private final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<Feature, BasePanel> panels = new EnumMap<>(Feature.class);
    private final Map<Feature, SideItem> items = new EnumMap<>(Feature.class);
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSub = new JLabel();
    private final BellButton bell = new BellButton();
    private final PublicController publicController = new PublicController();
    private final Timer bellTimer;
    private final JPanel sidebar = new JPanel(new BorderLayout());
    private final JPanel userChip = new JPanel(new BorderLayout(10, 0));
    private final Logo logo = new Logo(false, 28);
    private Feature current;
    private boolean collapsed;

    public DashboardShell(MainFrame frame, User user) {
        super(new BorderLayout());
        this.frame = frame;
        this.user = user;
        setBackground(Theme.BG);
        add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.add(buildTopBar(), BorderLayout.NORTH);
        content.setOpaque(false);
        main.add(content, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);

        bellTimer = new Timer(AppConfig.NOTIFICATION_REFRESH_MS, e -> refreshBell());
        bellTimer.start();
        refreshBell();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                setCollapsed(getWidth() < 1180);
            }
        });
    }

    public User getUser() {
        return user;
    }

    public MainFrame getFrame() {
        return frame;
    }

    // ------------------------------------------------------------------ sidebar

    private JComponent buildSidebar() {
        sidebar.setBackground(Theme.SURFACE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JPanel logoWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        logoWrap.setOpaque(false);
        logoWrap.add(logo);
        top.add(logoWrap);

        // user chip
        userChip.setOpaque(false);
        userChip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 14, 14, 14),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JComponent avatar = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(40, 40); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(0, 0, 40, 40);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.TITLE);
                FontMetrics fm = g2.getFontMetrics();
                String i = user.getInitials();
                g2.drawString(i, (40 - fm.stringWidth(i)) / 2, (40 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        userChip.add(avatar, BorderLayout.WEST);
        JPanel who = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        who.setPreferredSize(new Dimension(150, 40));
        who.setOpaque(false);
        JLabel name = new JLabel(user.getFullName());
        name.setFont(Theme.BODY_BOLD);
        name.setForeground(Theme.TEXT);
        JLabel role = new JLabel(user.getRoleDescription());   // polymorphic call
        role.setFont(Theme.SMALL);
        role.setForeground(Theme.TEXT_MUTED);
        who.add(name);
        who.add(role);
        userChip.add(who, BorderLayout.CENTER);
        top.add(userChip);

        JLabel menuLabel = new JLabel("MENU");
        menuLabel.setFont(Theme.SMALL_BOLD);
        menuLabel.setForeground(Theme.TEXT_MUTED);
        menuLabel.setBorder(BorderFactory.createEmptyBorder(6, 26, 8, 0));
        JPanel ml = new JPanel(new BorderLayout());
        ml.setOpaque(false);
        ml.add(menuLabel);
        top.add(ml);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        for (Feature f : user.getAccessibleFeatures()) {
            SideItem item = new SideItem(f.getLabel(), f.getIcon(), () -> open(f));
            items.put(f, item);
            nav.add(item);
            nav.add(Box.createVerticalStrut(2));
        }
        top.add(nav);
        for (Component c : top.getComponents()) ((JComponent) c).setAlignmentX(0f);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 12, 18, 12));
        bottom.add(new SideItem("Public website", "globe", () -> frame.showPublic(PublicSite.HOME)));
        bottom.add(Box.createVerticalStrut(2));
        bottom.add(new SideItem("Log out", "logout", () -> {
            if (Dialogs.confirm(this, "Log out?", "You will return to the LIFE-LINK home page.", "Log out", false)) {
                frame.logout();
            }
        }));

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(top, BorderLayout.NORTH);
        javax.swing.JScrollPane sideScroll = com.lifelink.ui.components.ModernScrollBarUI.scroll(topWrap);
        sideScroll.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebar.add(sideScroll, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        sidebar.setPreferredSize(new Dimension(256, 10));
        return sidebar;
    }

    private void setCollapsed(boolean c) {
        if (c == collapsed) return;
        collapsed = c;
        sidebar.setPreferredSize(new Dimension(c ? 76 : 256, 10));
        userChip.getComponent(1).setVisible(!c);
        logo.setVisible(!c);
        for (Component comp : findItems(sidebar)) ((SideItem) comp).setCollapsed(c);
        revalidate();
        repaint();
    }

    private java.util.List<Component> findItems(Component root) {
        java.util.List<Component> list = new java.util.ArrayList<>();
        if (root instanceof SideItem) list.add(root);
        if (root instanceof java.awt.Container) {
            for (Component k : ((java.awt.Container) root).getComponents()) list.addAll(findItems(k));
        }
        return list;
    }

    // ------------------------------------------------------------------ top bar

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 28, 14, 24)));
        pageTitle.setFont(Theme.H3);
        pageTitle.setForeground(Theme.TEXT);
        pageSub.setFont(Theme.SMALL);
        pageSub.setForeground(Theme.TEXT_MUTED);
        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(pageTitle, BorderLayout.NORTH);
        titles.add(pageSub, BorderLayout.SOUTH);
        bar.add(titles, BorderLayout.CENTER);

        ModernButton refresh = new ModernButton("Refresh", ModernButton.Variant.SECONDARY, "refresh").small();
        refresh.addActionListener(e -> {
            if (current != null) panels.get(current).refresh();
            refreshBell();
        });
        bell.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { open(Feature.NOTIFICATIONS); }
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(refresh);
        right.add(bell);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ------------------------------------------------------------------ navigation

    public void openDefault() {
        open(user.getAccessibleFeatures().get(0));
    }

    public void open(Feature f) {
        if (!user.hasPermission(f)) return;     // role check (Admin overrides hasPermission)
        BasePanel p = panels.get(f);
        if (p == null) {
            p = PanelFactory.create(f, this);
            panels.put(f, p);
            content.add(p, f.name());
        }
        current = f;
        cards.show(content, f.name());
        for (Map.Entry<Feature, SideItem> e : items.entrySet()) e.getValue().setActive(e.getKey() == f);
        pageTitle.setText(f.getLabel());
        pageSub.setText(user.getDashboardTitle() + "  ·  " + LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        p.refresh();
    }

    /** Opens a feature and passes an argument (e.g. a pre-selected bank). */
    public void open(Feature f, Object argument) {
        open(f);
        BasePanel p = panels.get(f);
        if (p != null) p.receive(argument);
    }

    public void refreshBell() {
        AsyncTask.run(publicController::unreadCount, bell::setCount, e -> { });
    }

    public void dispose() {
        bellTimer.stop();
    }

    // ------------------------------------------------------------------ inner components

    /** Sidebar navigation item. */
    private static class SideItem extends JComponent {
        private final String text;
        private final String icon;
        private boolean active, hover, collapsedMode;

        SideItem(String text, String icon, Runnable action) {
            this.text = text;
            this.icon = icon;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(text);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { action.run(); }
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean a) { active = a; repaint(); }
        void setCollapsed(boolean c) { collapsedMode = c; revalidate(); repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(collapsedMode ? 52 : 230, 42); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 42); }
        @Override public float getAlignmentX() { return 0f; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            if (active || hover) {
                g2.setColor(active ? Theme.PRIMARY_SOFT : Theme.NEUTRAL_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            if (active) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            }
            Color c = active ? Theme.PRIMARY : hover ? Theme.TEXT : Theme.TEXT_SECONDARY;
            Icons.paint(g2, icon, collapsedMode ? (getWidth() - 20) / 2.0 : 16, 11, 20, c, false);
            if (!collapsedMode) {
                g2.setFont(active ? Theme.BODY_BOLD : Theme.BODY);
                g2.setColor(active ? Theme.PRIMARY_DARK : c);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, 48, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    /** Notification bell with unread counter. */
    private static class BellButton extends JComponent {
        private int count;

        BellButton() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Notifications");
        }

        void setCount(Integer c) {
            count = c == null ? 0 : c;
            repaint();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(40, 36); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            g2.setColor(Theme.NEUTRAL_SOFT);
            g2.fillRoundRect(0, 0, 36, 36, 12, 12);
            Icons.paint(g2, "bell", 8, 8, 20, Theme.TEXT_SECONDARY, false);
            if (count > 0) {
                String s = count > 99 ? "99+" : String.valueOf(count);
                g2.setFont(Theme.font(java.awt.Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                int w = Math.max(18, fm.stringWidth(s) + 8);
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(getWidth() - w + 2, -1, w, 18, 18, 18);
                g2.setColor(Color.WHITE);
                g2.drawString(s, getWidth() - w + 2 + (w - fm.stringWidth(s)) / 2, 12);
            }
            g2.dispose();
        }
    }
}

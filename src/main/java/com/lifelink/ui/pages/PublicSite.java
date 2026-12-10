package com.lifelink.ui.pages;

import com.lifelink.ui.MainFrame;
import com.lifelink.ui.Refreshable;
import com.lifelink.ui.components.Icons;
import com.lifelink.ui.components.Logo;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.Session;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The public website: navigation bar + page area (Home, About, Find Blood,
 * Become a Donor, Emergency Requests, Login).
 */
public class PublicSite extends JPanel {

    public static final String HOME = "Home";
    public static final String ABOUT = "About Us";
    public static final String FIND = "Find Blood";
    public static final String REGISTER = "Become a Donor";
    public static final String EMERGENCY = "Emergency Requests";
    public static final String LOGIN = "Login";

    private final MainFrame frame;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JComponent> pages = new LinkedHashMap<>();
    private final Map<String, NavLink> links = new LinkedHashMap<>();
    private final JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
    private final ModernButton menuButton = new ModernButton("", ModernButton.Variant.GHOST, "menu");
    private final ModernButton loginButton = new ModernButton("Login / Admin Login", ModernButton.Variant.PRIMARY, "lock");
    private final JLabel dbStatus = new JLabel();
    private String current = HOME;

    public PublicSite(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setBackground(Theme.BG);

        pages.put(HOME, new HomePage(this));
        pages.put(ABOUT, new AboutPage(this));
        pages.put(FIND, new FindBloodPage(this));
        pages.put(REGISTER, new RegisterDonorPage(this));
        pages.put(EMERGENCY, new PublicEmergencyPage(this));
        pages.put(LOGIN, new LoginPage(this));
        content.setOpaque(false);
        for (Map.Entry<String, JComponent> e : pages.entrySet()) content.add(e.getValue(), e.getKey());

        add(buildNavBar(), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        navigate(HOME);
    }

    private JComponent buildNavBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        bar.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        bar.setPreferredSize(new Dimension(100, 68));

        Logo logo = new Logo(false, 30);
        logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { navigate(HOME); }
        });
        JPanel logoWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        logoWrap.setOpaque(false);
        logoWrap.add(logo);

        linkPanel.setOpaque(false);
        for (String name : new String[]{HOME, ABOUT, FIND, REGISTER, EMERGENCY}) {
            NavLink l = new NavLink(name);
            links.put(name, l);
            linkPanel.add(l);
        }

        JPopupMenu menu = new JPopupMenu();
        for (String name : new String[]{HOME, ABOUT, FIND, REGISTER, EMERGENCY, LOGIN}) {
            JMenuItem item = new JMenuItem(name);
            item.setFont(Theme.BODY);
            item.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 24));
            item.addActionListener(e -> navigate(name));
            menu.add(item);
        }
        menuButton.addActionListener(e -> menu.show(menuButton, 0, menuButton.getHeight()));
        menuButton.setVisible(false);

        loginButton.addActionListener(e -> {
            if (Session.isLoggedIn()) frame.onLogin(Session.getCurrentUser());
            else navigate(LOGIN);
        });

        dbStatus.setFont(Theme.SMALL);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(dbStatus);
        right.add(menuButton);
        right.add(loginButton);

        bar.add(logoWrap, BorderLayout.WEST);
        bar.add(linkPanel, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);

        // responsive navigation: collapse links into a menu on narrow windows
        bar.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean narrow = bar.getWidth() < 1240;
                linkPanel.setVisible(!narrow);
                menuButton.setVisible(narrow);
                loginButton.setText(bar.getWidth() < 1100 ? "Login" : "Login / Admin Login");
                bar.revalidate();
            }
        });
        return bar;
    }

    public void navigate(String page) {
        if (!pages.containsKey(page)) page = HOME;
        current = page;
        cards.show(content, page);
        for (Map.Entry<String, NavLink> e : links.entrySet()) e.getValue().setActive(e.getKey().equals(page));
        Component c = pages.get(page);
        if (c instanceof Refreshable) ((Refreshable) c).refresh();
        loginButton.setText(Session.isLoggedIn() ? "Open Dashboard" : (getWidth() > 0 && getWidth() < 1100 ? "Login" : "Login / Admin Login"));
    }

    public String getCurrent() {
        return current;
    }

    public MainFrame getFrame() {
        return frame;
    }

    public LoginPage getLoginPage() {
        return (LoginPage) pages.get(LOGIN);
    }

    public void setDatabaseOnline(boolean online) {
        dbStatus.setIcon(Icons.filled("drop", 10, online ? Theme.SUCCESS : Theme.WARNING));
        dbStatus.setText(online ? "Live data" : "Database offline");
        dbStatus.setForeground(online ? Theme.SUCCESS : Theme.WARNING);
        if (online) {
            Component c = pages.get(current);
            if (c instanceof Refreshable) ((Refreshable) c).refresh();
        }
    }

    /** A text link in the navigation bar with an animated-looking underline when active. */
    private class NavLink extends JLabel {
        private boolean active;
        private boolean hover;

        NavLink(String text) {
            super(text);
            setFont(Theme.BODY_BOLD);
            setForeground(Theme.TEXT_SECONDARY);
            setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { navigate(text); }
                @Override public void mouseEntered(MouseEvent e) { hover = true; updateColor(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; updateColor(); }
            });
        }

        void setActive(boolean a) {
            active = a;
            updateColor();
        }

        private void updateColor() {
            setForeground(active ? Theme.PRIMARY : hover ? Theme.TEXT : Theme.TEXT_SECONDARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (active || hover) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(active ? Theme.PRIMARY : Theme.BORDER_STRONG);
                int w = getFontMetrics(getFont()).stringWidth(getText());
                g2.fillRoundRect((getWidth() - w) / 2, getHeight() - 4, w, 3, 3, 3);
                g2.dispose();
            }
        }
    }
}

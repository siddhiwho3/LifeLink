package com.lifelink.ui;

import com.lifelink.controller.AuthController;
import com.lifelink.model.User;
import com.lifelink.service.BackgroundServices;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.pages.PublicSite;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collections;

/**
 * The single application window. A CardLayout switches between the public website
 * and the role-based dashboard after login.
 */
public class MainFrame extends JFrame {

    public static final String PUBLIC = "PUBLIC";
    public static final String APP = "APP";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final PublicSite publicSite;
    private DashboardShell dashboard;
    private final AuthController auth = new AuthController();
    private boolean databaseOnline;

    public MainFrame() {
        super(AppConfig.APP_NAME + " — " + AppConfig.APP_TAGLINE);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 680));
        setSize(1360, 860);
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());
        root.setBackground(Theme.BG);

        publicSite = new PublicSite(this);
        root.add(publicSite, PUBLIC);
        setContentPane(root);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                BackgroundServices.stopAll();
                dispose();
                System.exit(0);
            }
        });
    }

    public void showPublic(String page) {
        cards.show(root, PUBLIC);
        publicSite.navigate(page);
    }

    /** Called by the login page. Builds the dashboard for the user's role. */
    public void onLogin(User user) {
        if (dashboard != null) {
            dashboard.dispose();
            root.remove(dashboard);
        }
        dashboard = new DashboardShell(this, user);
        root.add(dashboard, APP);
        cards.show(root, APP);
        dashboard.openDefault();
    }

    public void logout() {
        auth.logout();
        if (dashboard != null) {
            dashboard.dispose();
            root.remove(dashboard);
            dashboard = null;
        }
        showPublic(PublicSite.HOME);
    }

    public void setDatabaseOnline(boolean online) {
        this.databaseOnline = online;
        publicSite.setDatabaseOnline(online);
    }

    public boolean isDatabaseOnline() {
        return databaseOnline;
    }

    private Image createAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        com.lifelink.ui.components.Logo.paintMark(g, 6, 2, 56, new java.awt.Color(0xE23A55), Theme.PRIMARY_DARK);
        g.dispose();
        setIconImages(Collections.singletonList(img));
        return img;
    }
}

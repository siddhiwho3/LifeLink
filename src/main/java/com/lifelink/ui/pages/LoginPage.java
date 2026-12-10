package com.lifelink.ui.pages;

import com.lifelink.controller.AuthController;
import com.lifelink.model.User;
import com.lifelink.ui.Refreshable;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.Icons;
import com.lifelink.ui.components.Logo;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernPasswordField;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.WrapLabel;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AsyncTask;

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
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Single sign-in page for donors, staff and administrators (role is detected from the account). */
public class LoginPage extends JPanel implements Refreshable {

    private final PublicSite site;
    private final AuthController auth = new AuthController();
    private final ModernTextField login = new ModernTextField("Username or e-mail");
    private final ModernPasswordField password = new ModernPasswordField("Password");
    private final ModernButton signIn = new ModernButton("Sign in", ModernButton.Variant.PRIMARY, "arrow-right");

    public LoginPage(PublicSite site) {
        super(new GridBagLayout());
        this.site = site;
        setBackground(Theme.BG);

        RoundedPanel card = new RoundedPanel(new GridLayout(1, 2));
        card.padding(0, 0, 0, 0);
        card.setPreferredSize(new Dimension(960, 600));
        card.add(buildBrandSide());
        card.add(buildFormSide());
        add(card);

        signIn.addActionListener(e -> doLogin());
        password.addActionListener(e -> doLogin());
        login.addActionListener(e -> password.requestFocusInWindow());
    }

    private JComponent buildBrandSide() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), getHeight(), Theme.PRIMARY_DARK));
                g2.fillRoundRect(0, 0, getWidth() + 20, getHeight(), Theme.RADIUS, Theme.RADIUS);
                g2.setColor(Theme.alpha(Color.WHITE, 16));
                g2.fillOval(-80, getHeight() - 220, 300, 300);
                g2.fillOval(getWidth() - 160, -60, 240, 240);
                Logo.paintMark(g2, getWidth() - 190, getHeight() - 250, 170,
                        Theme.alpha(Color.WHITE, 40), Theme.alpha(Color.WHITE, 15), Theme.alpha(Color.WHITE, 60));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        Logo logo = new Logo(true, 32);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(logo);
        text.add(Box.createVerticalStrut(60));
        JLabel h = new JLabel("<html>Welcome back.<br>Lives are waiting.</html>");
        h.setFont(Theme.H1);
        h.setForeground(Color.WHITE);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(h);
        text.add(Box.createVerticalStrut(16));
        WrapLabel w = new WrapLabel("One sign-in for donors, blood bank staff and administrators. "
                + "Your dashboard adapts to your role automatically.", Theme.BODY, Theme.PRIMARY_SOFT);
        w.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(w);
        p.add(text, BorderLayout.NORTH);
        return p;
    }

    private JComponent buildFormSide() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(48, 44, 36, 44));
        JPanel f = new JPanel();
        f.setOpaque(false);
        f.setLayout(new BoxLayout(f, BoxLayout.Y_AXIS));
        f.add(UIFactory.label("Sign in", Theme.H2, Theme.TEXT));
        f.add(Box.createVerticalStrut(6));
        f.add(UIFactory.label("Donor · Staff · Administrator", Theme.BODY, Theme.TEXT_SECONDARY));
        f.add(Box.createVerticalStrut(28));
        f.add(UIFactory.labeled("Username or e-mail", login));
        f.add(Box.createVerticalStrut(14));
        f.add(UIFactory.labeled("Password", password));
        f.add(Box.createVerticalStrut(22));
        JPanel b = new JPanel(new BorderLayout());
        b.setOpaque(false);
        signIn.setPreferredSize(null);
        b.add(signIn, BorderLayout.WEST);
        ModernButton reg = new ModernButton("New donor? Register", ModernButton.Variant.GHOST);
        reg.addActionListener(e -> site.navigate(PublicSite.REGISTER));
        b.add(reg, BorderLayout.EAST);
        f.add(b);
        f.add(Box.createVerticalStrut(26));

        // demo accounts make the viva demonstration quick
        RoundedPanel demo = new RoundedPanel(new BorderLayout(0, 8), Theme.SURFACE_ALT, 12, false);
        demo.padding(12, 14, 12, 14);
        JLabel dt = UIFactory.label("Demo accounts (click to fill)", Theme.SMALL_BOLD, Theme.TEXT_SECONDARY);
        dt.setIcon(Icons.get("info", 14, Theme.TEXT_SECONDARY));
        demo.add(dt, BorderLayout.NORTH);
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 4));
        rows.setOpaque(false);
        rows.add(demoRow("Administrator", "admin", "Admin@123"));
        rows.add(demoRow("Blood bank staff", "staff.pune", "Staff@123"));
        rows.add(demoRow("Donor", "rahul.sharma", "Donor@123"));
        demo.add(rows, BorderLayout.CENTER);
        f.add(demo);
        for (Component c : f.getComponents()) ((JComponent) c).setAlignmentX(0f);
        p.add(f, BorderLayout.NORTH);
        return p;
    }

    private JComponent demoRow(String role, String user, String pw) {
        JLabel l = UIFactory.label("<html><b>" + role + "</b> &nbsp;·&nbsp; " + user + " / " + pw + "</html>",
                Theme.SMALL, Theme.TEXT_SECONDARY);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                login.setText(user);
                password.setText(pw);
            }
            @Override public void mouseEntered(MouseEvent e) { l.setForeground(Theme.PRIMARY); }
            @Override public void mouseExited(MouseEvent e) { l.setForeground(Theme.TEXT_SECONDARY); }
        });
        return l;
    }

    public void prefill(String username) {
        login.setText(username);
        password.setText("");
    }

    private void doLogin() {
        signIn.setEnabled(false);
        signIn.setText("Signing in…");
        String l = login.getText();
        String pw = password.getValue();
        AsyncTask.run(() -> auth.login(l, pw), (User u) -> {
            signIn.setEnabled(true);
            signIn.setText("Sign in");
            password.setText("");
            site.getFrame().onLogin(u);
        }, ex -> {
            signIn.setEnabled(true);
            signIn.setText("Sign in");
            password.putClientProperty("error", true);
            password.repaint();
            Dialogs.error(this, ex);
        });
    }

    @Override
    public void refresh() {
        login.requestFocusInWindow();
    }
}

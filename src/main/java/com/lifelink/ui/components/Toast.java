package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Window;

/** Small non-blocking success message that slides in at the bottom-right and fades out. */
public final class Toast {

    private Toast() { }

    public static void show(Component anchor, String message) {
        Window owner = anchor == null ? null : SwingUtilities.getWindowAncestor(anchor);
        if (owner == null || !owner.isShowing()) return;
        JWindow w = new JWindow(owner);
        w.setBackground(new Color(0, 0, 0, 0));
        JComponent c = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(Theme.BODY_BOLD);
                return new Dimension(Math.min(520, fm.stringWidth(message) + 70), 48);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Theme.SUCCESS);
                g2.fillOval(14, 14, 20, 20);
                Icons.paint(g2, "check", 17, 17, 14, Color.WHITE, false);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.BODY_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(message, 46, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        w.setContentPane(c);
        w.pack();
        Point p = owner.getLocationOnScreen();
        w.setLocation(p.x + owner.getWidth() - w.getWidth() - 28, p.y + owner.getHeight() - w.getHeight() - 28);
        try {
            w.setOpacity(0.97f);
        } catch (Exception ignored) {
            // translucency not supported – show opaque
        }
        w.setVisible(true);
        Timer t = new Timer(2600, e -> w.dispose());
        t.setRepeats(false);
        t.start();
    }
}

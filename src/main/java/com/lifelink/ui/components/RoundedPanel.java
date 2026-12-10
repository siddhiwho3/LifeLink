package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

/**
 * A card: rounded corners, optional soft drop shadow and border.
 * Used for every card / panel surface in the application.
 */
public class RoundedPanel extends JPanel {

    private static final int SHADOW = 6;

    private Color fill;
    private Color borderColor = Theme.BORDER;
    private final int radius;
    private final boolean shadow;

    public RoundedPanel() {
        this(new BorderLayout(), Theme.SURFACE, Theme.RADIUS, true);
    }

    public RoundedPanel(LayoutManager layout) {
        this(layout, Theme.SURFACE, Theme.RADIUS, true);
    }

    public RoundedPanel(LayoutManager layout, Color fill, int radius, boolean shadow) {
        super(layout);
        this.fill = fill;
        this.radius = radius;
        this.shadow = shadow;
        setOpaque(false);
        int s = shadow ? SHADOW : 0;
        setBorder(BorderFactory.createEmptyBorder(Theme.PAD - 4, Theme.PAD, Theme.PAD - 4 + s, Theme.PAD + s / 2));
    }

    /** Convenience: set inner padding (shadow space is added automatically). */
    public RoundedPanel padding(int top, int left, int bottom, int right) {
        int s = shadow ? SHADOW : 0;
        setBorder(BorderFactory.createEmptyBorder(top, left, bottom + s, right + s / 2));
        return this;
    }

    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int s = shadow ? SHADOW : 0;
        int w = getWidth() - s / 2 - 1;
        int h = getHeight() - s - 1;
        if (shadow) {
            for (int i = 0; i < s; i++) {
                g2.setColor(new Color(17, 24, 39, 6 - i * 6 / s + 2));
                g2.fill(new RoundRectangle2D.Double(i * 0.3, i + 1, w - i * 0.6 + s / 4.0, h, radius + i, radius + i));
            }
        }
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, radius, radius));
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(new RoundRectangle2D.Double(0, 0, w, h, radius, radius));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

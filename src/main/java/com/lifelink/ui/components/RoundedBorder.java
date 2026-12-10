package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.border.AbstractBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.RoundRectangle2D;

/** Rounded input border that turns red when the field has focus or an error. */
public class RoundedBorder extends AbstractBorder {

    private final int radius;
    private final Insets insets;

    public RoundedBorder(int radius, Insets insets) {
        this.radius = radius;
        this.insets = insets;
    }

    public RoundedBorder() {
        this(10, new Insets(9, 12, 9, 12));
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = Theme.smooth(g);
        boolean focus = c.hasFocus();
        boolean error = Boolean.TRUE.equals(((javax.swing.JComponent) c).getClientProperty("error"));
        Color color = error ? Theme.PRIMARY : focus ? Theme.PRIMARY : Theme.BORDER_STRONG;
        if (focus || error) {
            g2.setColor(Theme.alpha(Theme.PRIMARY, 30));
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new RoundRectangle2D.Double(x + 1.5, y + 1.5, w - 3, h - 3, radius, radius));
        }
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(color);
        g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2.5, h - 2.5, radius, radius));
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(insets.top, insets.left, insets.bottom, insets.right);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets i) {
        i.set(insets.top, insets.left, insets.bottom, insets.right);
        return i;
    }
}

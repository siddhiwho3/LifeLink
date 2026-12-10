package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** The LIFE-LINK logo: a blood drop with a pulse line, plus the word mark. */
public class Logo extends JComponent {

    private final boolean light;
    private final int size;

    public Logo(boolean light, int size) {
        this.light = light;
        this.size = size;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size + 10 + (int) (size * 3.9), size + 4);
    }

    /** Draws only the drop mark at (x, y). */
    public static void paintMark(Graphics2D g2, double x, double y, double s, Color top, Color bottom) {
        paintMark(g2, x, y, s, top, bottom, Color.WHITE);
    }

    public static void paintMark(Graphics2D g2, double x, double y, double s, Color top, Color bottom, Color pulseColor) {
        Path2D.Double drop = new Path2D.Double();
        drop.moveTo(x + s * 0.5, y);
        drop.curveTo(x + s * 0.5, y, x + s * 0.08, y + s * 0.42, x + s * 0.08, y + s * 0.64);
        drop.curveTo(x + s * 0.08, y + s * 0.87, x + s * 0.27, y + s, x + s * 0.5, y + s);
        drop.curveTo(x + s * 0.73, y + s, x + s * 0.92, y + s * 0.87, x + s * 0.92, y + s * 0.64);
        drop.curveTo(x + s * 0.92, y + s * 0.42, x + s * 0.5, y, x + s * 0.5, y);
        drop.closePath();
        g2.setPaint(new GradientPaint((float) x, (float) y, top, (float) x, (float) (y + s), bottom));
        g2.fill(drop);
        Path2D.Double pulse = new Path2D.Double();
        pulse.moveTo(x + s * 0.2, y + s * 0.66);
        pulse.lineTo(x + s * 0.38, y + s * 0.66);
        pulse.lineTo(x + s * 0.46, y + s * 0.48);
        pulse.lineTo(x + s * 0.56, y + s * 0.82);
        pulse.lineTo(x + s * 0.63, y + s * 0.66);
        pulse.lineTo(x + s * 0.8, y + s * 0.66);
        g2.setColor(pulseColor);
        g2.setStroke(new BasicStroke((float) Math.max(1.6, s * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(pulse);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        paintMark(g2, 0, 2, size, light ? Color.WHITE : new Color(0xE23A55), light ? new Color(0xF9D5DB) : Theme.PRIMARY_DARK,
                light ? Theme.PRIMARY : Color.WHITE);
        g2.setFont(Theme.font(Font.BOLD, size * 0.62f));
        g2.setColor(light ? Color.WHITE : Theme.TEXT);
        int baseline = 2 + (int) (size * 0.76);
        g2.drawString("LIFE", size + 10, baseline);
        int w = g2.getFontMetrics().stringWidth("LIFE");
        g2.setColor(light ? Theme.PRIMARY_SOFT_2 : Theme.PRIMARY);
        g2.drawString("-LINK", size + 10 + w, baseline);
        g2.dispose();
    }
}

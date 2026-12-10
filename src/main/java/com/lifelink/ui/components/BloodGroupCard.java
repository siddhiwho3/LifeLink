package com.lifelink.ui.components;

import com.lifelink.enums.BloodGroup;
import com.lifelink.ui.theme.Theme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Card showing one blood group's available units, a level bar and availability status. */
public class BloodGroupCard extends RoundedPanel {

    private final BloodGroup group;
    private int units = -1;
    private int threshold = 5;
    private int scaleMax = 20;

    public BloodGroupCard(BloodGroup group) {
        super(null);
        this.group = group;
        setPreferredSize(new Dimension(220, 150));
    }

    public void setData(int units, int threshold, int scaleMax) {
        this.units = units;
        this.threshold = threshold;
        this.scaleMax = Math.max(1, scaleMax);
        repaint();
    }

    private String status() {
        if (units < 0) return "—";
        if (units == 0) return "Out of stock";
        if (units < threshold) return "Low stock";
        return "Available";
    }

    private Color[] statusColors() {
        if (units <= 0) return new Color[]{Theme.PRIMARY, Theme.PRIMARY_SOFT};
        if (units < threshold) return new Color[]{Theme.WARNING, Theme.WARNING_SOFT};
        return new Color[]{Theme.SUCCESS, Theme.SUCCESS_SOFT};
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth() - 6;
        int pad = 20;

        // group badge
        g2.setColor(Theme.PRIMARY_SOFT);
        g2.fill(new RoundRectangle2D.Double(pad, pad, 56, 56, 16, 16));
        Logo.paintMark(g2, pad + 16, pad + 10, 24, Theme.alpha(Theme.PRIMARY, 60), Theme.alpha(Theme.PRIMARY, 60), Theme.alpha(Color.WHITE, 0));
        g2.setFont(Theme.H3);
        g2.setColor(Theme.PRIMARY_DARK);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(group.getLabel(), pad + (56 - fm.stringWidth(group.getLabel())) / 2, pad + 35);

        // units
        g2.setFont(Theme.STAT);
        g2.setColor(Theme.TEXT);
        String u = units < 0 ? "—" : String.valueOf(units);
        g2.drawString(u, pad + 72, pad + 32);
        int uw = g2.getFontMetrics().stringWidth(u);
        g2.setFont(Theme.SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(units == 1 ? "unit" : "units", pad + 78 + uw, pad + 32);
        g2.drawString("available now", pad + 72, pad + 52);

        // bar
        int barY = pad + 76;
        int barW = w - pad * 2;
        g2.setColor(Theme.NEUTRAL_SOFT);
        g2.fill(new RoundRectangle2D.Double(pad, barY, barW, 8, 8, 8));
        Color[] sc = statusColors();
        double frac = units <= 0 ? 0 : Math.min(1.0, units / (double) scaleMax);
        g2.setColor(sc[0]);
        if (frac > 0) g2.fill(new RoundRectangle2D.Double(pad, barY, Math.max(8, barW * frac), 8, 8, 8));
        // threshold tick
        double tx = pad + barW * Math.min(1.0, threshold / (double) scaleMax);
        g2.setColor(Theme.TEXT_SECONDARY);
        g2.fillRect((int) tx, barY - 3, 2, 14);

        // status pill
        if (units >= 0) Badges.paintPill(g2, status(), sc[0], sc[1], pad, barY + 18, 24);
        g2.dispose();
    }
}

package com.lifelink.ui.components.charts;

import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;

/** Donut chart with legend and a total in the centre. */
public class DonutChart extends JComponent {

    private Map<String, ? extends Number> data = new LinkedHashMap<>();
    private Color[] palette = Theme.CHART;
    private String centerCaption = "total";

    public DonutChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 240));
    }

    public void setData(Map<String, ? extends Number> data) {
        this.data = data == null ? new LinkedHashMap<>() : data;
        repaint();
    }

    public void setPalette(Color... palette) {
        this.palette = palette;
    }

    public void setCenterCaption(String c) {
        this.centerCaption = c;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        double total = 0;
        for (Number n : data.values()) total += n.doubleValue();

        int legendW = Math.min(180, w / 2);
        int size = Math.min(h - 16, w - legendW - 24);
        size = Math.max(80, size);
        int cx = 8, cy = (h - size) / 2;
        float thickness = Math.max(14f, size * 0.16f);

        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double inset = thickness / 2.0;
        if (total == 0) {
            g2.setColor(Theme.NEUTRAL_SOFT);
            g2.draw(new Arc2D.Double(cx + inset, cy + inset, size - thickness, size - thickness, 0, 360, Arc2D.OPEN));
        } else {
            double start = 90;
            int i = 0;
            for (Number n : data.values()) {
                double extent = -360 * n.doubleValue() / total;
                g2.setColor(palette[i % palette.length]);
                if (extent != 0) {
                    g2.draw(new Arc2D.Double(cx + inset, cy + inset, size - thickness, size - thickness,
                            start, extent + (Math.abs(extent) > 2 ? 1.2 : 0), Arc2D.OPEN));
                }
                start += extent;
                i++;
            }
        }
        // centre text
        g2.setFont(Theme.H2);
        FontMetrics fm = g2.getFontMetrics();
        String t = BarChart.fmt(total);
        g2.setColor(Theme.TEXT);
        g2.drawString(t, cx + (size - fm.stringWidth(t)) / 2, cy + size / 2 + 4);
        g2.setFont(Theme.SMALL);
        FontMetrics sm = g2.getFontMetrics();
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(centerCaption, cx + (size - sm.stringWidth(centerCaption)) / 2, cy + size / 2 + 22);

        // legend
        int lx = cx + size + 24;
        int rowH = 24;
        int ly = Math.max(8, (h - data.size() * rowH) / 2);
        int i = 0;
        for (Map.Entry<String, ? extends Number> e : data.entrySet()) {
            g2.setColor(palette[i % palette.length]);
            g2.fillRoundRect(lx, ly + i * rowH + 4, 12, 12, 4, 4);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.SMALL_BOLD);
            g2.drawString(e.getKey(), lx + 20, ly + i * rowH + 15);
            String val = BarChart.fmt(e.getValue().doubleValue())
                    + (total > 0 ? String.format("  (%.0f%%)", 100 * e.getValue().doubleValue() / total) : "");
            g2.setFont(Theme.SMALL);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(val, lx + 20 + 64, ly + i * rowH + 15);
            i++;
        }
        g2.dispose();
    }
}

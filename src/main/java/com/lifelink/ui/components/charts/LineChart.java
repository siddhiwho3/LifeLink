package com.lifelink.ui.components.charts;

import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.LinkedHashMap;
import java.util.Map;

/** Smooth area/line chart for trends over time, with a hover tooltip. */
public class LineChart extends JComponent {

    private Map<String, ? extends Number> data = new LinkedHashMap<>();
    private Color color = Theme.PRIMARY;
    private int hoverIndex = -1;
    private String unit = "";

    public LineChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 260));
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int n = data.size();
                if (n == 0) return;
                int left = 36, right = 14;
                double step = n > 1 ? (getWidth() - left - right) / (double) (n - 1) : 0;
                int idx = n > 1 ? (int) Math.round((e.getX() - left) / step) : 0;
                idx = Math.max(0, Math.min(n - 1, idx));
                if (idx != hoverIndex) {
                    hoverIndex = idx;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { hoverIndex = -1; repaint(); }
        });
    }

    public void setData(Map<String, ? extends Number> data) {
        this.data = data == null ? new LinkedHashMap<>() : data;
        repaint();
    }

    public void setColor(Color c) {
        this.color = c;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        int left = 36, right = 14, top = 24, bottom = 30;
        int plotW = w - left - right, plotH = h - top - bottom;
        double max = 0;
        for (Number v : data.values()) max = Math.max(max, v.doubleValue());
        max = BarChart.niceMax(Math.max(4, max));

        g2.setFont(Theme.SMALL);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = top + plotH - (int) (plotH * i / 4.0);
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{3, 4}, 0));
            g2.drawLine(left, y, w - right, y);
            g2.setColor(Theme.TEXT_MUTED);
            String lbl = BarChart.fmt(max * i / 4.0);
            g2.drawString(lbl, left - 8 - fm.stringWidth(lbl), y + fm.getAscent() / 2 - 1);
        }

        int n = data.size();
        if (n == 0) {
            g2.dispose();
            return;
        }
        double[] xs = new double[n], ys = new double[n];
        String[] keys = data.keySet().toArray(new String[0]);
        int i = 0;
        for (Number v : data.values()) {
            xs[i] = left + (n == 1 ? plotW / 2.0 : plotW * i / (double) (n - 1));
            ys[i] = top + plotH - plotH * v.doubleValue() / max;
            i++;
        }

        // smooth path (Catmull-Rom → Bézier)
        Path2D.Double line = new Path2D.Double();
        line.moveTo(xs[0], ys[0]);
        for (int k = 0; k < n - 1; k++) {
            double x0 = k > 0 ? xs[k - 1] : xs[k], y0 = k > 0 ? ys[k - 1] : ys[k];
            double x3 = k + 2 < n ? xs[k + 2] : xs[k + 1], y3 = k + 2 < n ? ys[k + 2] : ys[k + 1];
            double c1x = xs[k] + (xs[k + 1] - x0) / 6, c1y = ys[k] + (ys[k + 1] - y0) / 6;
            double c2x = xs[k + 1] - (x3 - xs[k]) / 6, c2y = ys[k + 1] - (y3 - ys[k]) / 6;
            c1y = Math.min(c1y, top + plotH);
            c2y = Math.min(c2y, top + plotH);
            line.curveTo(c1x, c1y, c2x, c2y, xs[k + 1], ys[k + 1]);
        }
        Path2D.Double area = new Path2D.Double(line);
        area.lineTo(xs[n - 1], top + plotH);
        area.lineTo(xs[0], top + plotH);
        area.closePath();
        g2.setPaint(new GradientPaint(0, top, Theme.alpha(color, 70), 0, top + plotH, Theme.alpha(color, 0)));
        g2.fill(area);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(line);

        int labelEvery = Math.max(1, (int) Math.ceil(n / Math.max(1.0, plotW / 56.0)));
        for (int k = 0; k < n; k++) {
            boolean hov = k == hoverIndex;
            double r = hov ? 6 : 3.5;
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(xs[k] - r - 1.5, ys[k] - r - 1.5, 2 * r + 3, 2 * r + 3));
            g2.setColor(color);
            g2.fill(new Ellipse2D.Double(xs[k] - r, ys[k] - r, 2 * r, 2 * r));
            if (k % labelEvery == 0 || k == n - 1) {
                g2.setFont(Theme.SMALL);
                g2.setColor(Theme.TEXT_SECONDARY);
                int tw = g2.getFontMetrics().stringWidth(keys[k]);
                g2.drawString(keys[k], (int) (xs[k] - tw / 2.0), h - 10);
            }
        }
        if (hoverIndex >= 0 && hoverIndex < n) {
            String tip = keys[hoverIndex] + ": " + BarChart.fmt(data.get(keys[hoverIndex]).doubleValue()) + unit;
            g2.setFont(Theme.SMALL_BOLD);
            FontMetrics tf = g2.getFontMetrics();
            int tw = tf.stringWidth(tip) + 16;
            int tx = (int) Math.max(2, Math.min(w - tw - 2, xs[hoverIndex] - tw / 2.0));
            int ty = (int) Math.max(2, ys[hoverIndex] - 36);
            g2.setColor(Theme.DARK);
            g2.fillRoundRect(tx, ty, tw, 24, 8, 8);
            g2.setColor(Color.WHITE);
            g2.drawString(tip, tx + 8, ty + 16);
        }
        g2.dispose();
    }
}

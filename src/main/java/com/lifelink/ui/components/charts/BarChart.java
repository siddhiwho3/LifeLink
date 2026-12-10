package com.lifelink.ui.components.charts;

import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/** Vertical bar chart drawn with Java2D, with hover highlight, value labels and optional threshold line. */
public class BarChart extends JComponent {

    private Map<String, ? extends Number> data = new LinkedHashMap<>();
    private BiFunction<String, Number, Color> colorFn = (k, v) -> Theme.PRIMARY;
    private Map<String, ? extends Number> thresholds;
    private int hoverIndex = -1;
    private final List<double[]> barBounds = new ArrayList<>();
    private String emptyText = "No data for the selected filters";

    public BarChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 260));
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = -1;
                for (int i = 0; i < barBounds.size(); i++) {
                    double[] b = barBounds.get(i);
                    if (e.getX() >= b[0] - 4 && e.getX() <= b[0] + b[1] + 4) idx = i;
                }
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

    public void setColorFunction(BiFunction<String, Number, Color> fn) {
        this.colorFn = fn;
        repaint();
    }

    /** Optional dashed marker per bar (e.g. low-stock threshold). */
    public void setThresholds(Map<String, ? extends Number> thresholds) {
        this.thresholds = thresholds;
        repaint();
    }

    public void setEmptyText(String t) {
        this.emptyText = t;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        int left = 36, right = 8, top = 22, bottom = 30;
        int plotW = w - left - right, plotH = h - top - bottom;
        barBounds.clear();

        double max = 0;
        for (Number n : data.values()) max = Math.max(max, n.doubleValue());
        if (thresholds != null) for (Number n : thresholds.values()) max = Math.max(max, n.doubleValue());
        boolean empty = data.isEmpty() || max == 0;
        max = niceMax(Math.max(max, 4));

        // grid
        g2.setFont(Theme.SMALL);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = top + plotH - (int) (plotH * i / 4.0);
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{3, 4}, 0));
            g2.drawLine(left, y, w - right, y);
            g2.setColor(Theme.TEXT_MUTED);
            String lbl = fmt(max * i / 4.0);
            g2.drawString(lbl, left - 8 - fm.stringWidth(lbl), y + fm.getAscent() / 2 - 1);
        }
        g2.setStroke(new BasicStroke(1f));

        if (empty) {
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.BODY);
            int tw = g2.getFontMetrics().stringWidth(emptyText);
            g2.drawString(emptyText, left + (plotW - tw) / 2, top + plotH / 2);
        }

        int n = Math.max(1, data.size());
        double slot = plotW / (double) n;
        double barW = Math.min(46, slot * 0.6);
        int i = 0;
        for (Map.Entry<String, ? extends Number> e : data.entrySet()) {
            double v = e.getValue().doubleValue();
            double bh = plotH * v / max;
            double x = left + i * slot + (slot - barW) / 2;
            double y = top + plotH - bh;
            barBounds.add(new double[]{x, barW});
            Color c = colorFn.apply(e.getKey(), e.getValue());
            if (hoverIndex >= 0 && hoverIndex != i) c = Theme.mix(c, Color.WHITE, 0.45);
            g2.setColor(c);
            if (bh > 0) {
                g2.fill(new RoundRectangle2D.Double(x, y, barW, bh + 6, 8, 8));
                g2.setColor(Theme.SURFACE);
                g2.fillRect((int) x, top + plotH, (int) barW + 1, 7);   // flatten bottom corners
            }
            if (thresholds != null && thresholds.get(e.getKey()) != null) {
                double ty = top + plotH - plotH * thresholds.get(e.getKey()).doubleValue() / max;
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{4, 3}, 0));
                g2.drawLine((int) (x - 4), (int) ty, (int) (x + barW + 4), (int) ty);
                g2.setStroke(new BasicStroke(1f));
            }
            // value label
            g2.setFont(Theme.SMALL_BOLD);
            g2.setColor(hoverIndex == i ? Theme.TEXT : Theme.TEXT_SECONDARY);
            String vs = fmt(v);
            FontMetrics bfm = g2.getFontMetrics();
            if (!empty) g2.drawString(vs, (int) (x + (barW - bfm.stringWidth(vs)) / 2), (int) y - 6);
            // category label
            g2.setFont(Theme.SMALL);
            g2.setColor(Theme.TEXT_SECONDARY);
            FontMetrics lfm = g2.getFontMetrics();
            String k = e.getKey();
            g2.drawString(k, (int) (left + i * slot + (slot - lfm.stringWidth(k)) / 2), h - 10);
            i++;
        }
        g2.dispose();
    }

    static double niceMax(double v) {
        double[] steps = {1, 2, 2.5, 5, 10};
        double mag = Math.pow(10, Math.floor(Math.log10(v)));
        for (double s : steps) if (s * mag >= v) return s * mag;
        return 10 * mag;
    }

    static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.1f", v);
    }
}

package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Healthcare-themed vector illustration for the hero section:
 * glowing background, large blood drop with heartbeat, a blood bag and floating info chips.
 */
public class HeroIllustration extends JComponent {

    public HeroIllustration() {
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(460, 420);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        double s = Math.min(w / 460.0, h / 420.0);
        double ox = (w - 460 * s) / 2, oy = (h - 420 * s) / 2;
        g2.translate(ox, oy);
        g2.scale(s, s);

        // glow
        g2.setPaint(new RadialGradientPaint(230, 210, 210, new float[]{0f, 1f},
                new Color[]{Theme.alpha(Theme.PRIMARY, 50), Theme.alpha(Theme.PRIMARY, 0)}));
        g2.fill(new Ellipse2D.Double(20, 0, 420, 420));
        g2.setColor(Theme.alpha(Theme.PRIMARY, 22));
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, new float[]{4, 8}, 0));
        g2.draw(new Ellipse2D.Double(60, 40, 340, 340));
        g2.draw(new Ellipse2D.Double(100, 80, 260, 260));

        // blood bag (behind, right)
        drawBloodBag(g2, 300, 120);

        // big drop
        g2.setColor(Theme.alpha(Theme.PRIMARY_DARK, 40));
        g2.fill(new Ellipse2D.Double(140, 360, 180, 22));
        Logo.paintMark(g2, 130, 70, 200, new Color(0xF0506B), Theme.PRIMARY_DARK);
        // highlight
        g2.setColor(Theme.alpha(Color.WHITE, 80));
        g2.fill(new Ellipse2D.Double(175, 175, 26, 50));

        // heartbeat line across
        Path2D.Double ecg = new Path2D.Double();
        ecg.moveTo(10, 300);
        ecg.lineTo(120, 300);
        ecg.lineTo(135, 280);
        ecg.lineTo(150, 320);
        ecg.lineTo(165, 300);
        ecg.moveTo(300, 300);
        ecg.lineTo(320, 300);
        ecg.lineTo(335, 270);
        ecg.lineTo(350, 330);
        ecg.lineTo(362, 300);
        ecg.lineTo(450, 300);
        g2.setColor(Theme.alpha(Theme.PRIMARY, 140));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(ecg);

        // floating chips
        chip(g2, 0, 60, "heart", "Donor registered", "A+ · available", Theme.PRIMARY);
        chip(g2, 270, 340, "alert", "Critical request", "O− · 2 units matched", Theme.PRIMARY);
        chip(g2, 300, 20, "box", "Inventory synced", "Expiry alerts on", Theme.SUCCESS);

        // plus signs
        plus(g2, 70, 210, 10);
        plus(g2, 400, 230, 8);
        plus(g2, 110, 380, 7);
        g2.dispose();
    }

    private void drawBloodBag(Graphics2D g2, double x, double y) {
        g2.setColor(Theme.SURFACE);
        g2.fill(new RoundRectangle2D.Double(x, y, 110, 150, 34, 34));
        g2.setColor(Theme.BORDER_STRONG);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Double(x, y, 110, 150, 34, 34));
        g2.setPaint(new GradientPaint((float) x, (float) (y + 60), new Color(0xE23A55), (float) x, (float) (y + 150), Theme.PRIMARY_DARK));
        g2.fill(new RoundRectangle2D.Double(x + 8, y + 60, 94, 82, 26, 26));
        g2.setColor(Theme.SURFACE);
        g2.fill(new RoundRectangle2D.Double(x + 30, y + 20, 50, 22, 8, 8));
        g2.setColor(Theme.BORDER_STRONG);
        g2.draw(new RoundRectangle2D.Double(x + 30, y + 20, 50, 22, 8, 8));
        g2.setColor(Theme.TEXT_MUTED);
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) x + 55, (int) y + 150, (int) x + 55, (int) y + 178);
        g2.setColor(Color.WHITE);
        g2.setFont(Theme.font(java.awt.Font.BOLD, 26));
        g2.drawString("O+", (int) x + 34, (int) y + 112);
    }

    private void chip(Graphics2D g2, double x, double y, String icon, String title, String sub, Color accent) {
        g2.setFont(Theme.SMALL_BOLD);
        FontMetrics fm = g2.getFontMetrics();
        int tw = Math.max(fm.stringWidth(title), g2.getFontMetrics(Theme.SMALL).stringWidth(sub));
        double w = tw + 64, h = 52;
        for (int i = 4; i > 0; i--) {
            g2.setColor(new Color(17, 24, 39, 6));
            g2.fill(new RoundRectangle2D.Double(x - i / 2.0, y + i, w + i, h, 16, 16));
        }
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        g2.setColor(Theme.mix(accent, Color.WHITE, 0.88));
        g2.fill(new RoundRectangle2D.Double(x + 10, y + 10, 32, 32, 10, 10));
        Icons.paint(g2, icon, x + 17, y + 17, 18, accent, false);
        g2.setColor(Theme.TEXT);
        g2.drawString(title, (int) (x + 52), (int) (y + 23));
        g2.setFont(Theme.SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(sub, (int) (x + 52), (int) (y + 40));
    }

    private void plus(Graphics2D g2, double x, double y, double r) {
        g2.setColor(Theme.alpha(Theme.PRIMARY, 110));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) (x - r), (int) y, (int) (x + r), (int) y);
        g2.drawLine((int) x, (int) (y - r), (int) x, (int) (y + r));
    }
}

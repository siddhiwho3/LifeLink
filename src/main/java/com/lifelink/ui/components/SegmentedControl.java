package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;

/** iOS-style segmented toggle (e.g. "Active queue | History"). */
public class SegmentedControl extends JComponent {

    private final String[] options;
    private int selected;
    private IntConsumer listener = i -> { };

    public SegmentedControl(String... options) {
        this.options = options;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = Math.min(options.length - 1, e.getX() * options.length / Math.max(1, getWidth()));
                if (i != selected) {
                    selected = i;
                    repaint();
                    listener.accept(i);
                }
            }
        });
    }

    public void onChange(IntConsumer l) {
        this.listener = l;
    }

    public int getSelected() {
        return selected;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.BODY_BOLD);
        int max = 0;
        for (String o : options) max = Math.max(max, fm.stringWidth(o));
        return new Dimension((max + 36) * options.length + 8, 40);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int w = getWidth(), h = getHeight();
        g2.setColor(Theme.NEUTRAL_SOFT);
        g2.fillRoundRect(0, 0, w, h, 12, 12);
        int seg = (w - 8) / options.length;
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(4 + selected * seg, 4, seg, h - 8, 9, 9);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(4 + selected * seg, 4, seg, h - 8, 9, 9);
        g2.setFont(Theme.BODY_BOLD);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < options.length; i++) {
            g2.setColor(i == selected ? Theme.PRIMARY : Theme.TEXT_SECONDARY);
            g2.drawString(options[i], 4 + i * seg + (seg - fm.stringWidth(options[i])) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}

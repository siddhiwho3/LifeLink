package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Rounded, flat button with hover/press states and an optional vector icon. */
public class ModernButton extends JButton {

    public enum Variant { PRIMARY, SECONDARY, OUTLINE, GHOST, DANGER, LIGHT, SUCCESS }

    private Variant variant;
    private String iconName;
    private boolean hover;
    private boolean pressed;
    private int radius = 10;
    private boolean small;

    public ModernButton(String text) {
        this(text, Variant.PRIMARY, null);
    }

    public ModernButton(String text, Variant variant) {
        this(text, variant, null);
    }

    public ModernButton(String text, Variant variant, String iconName) {
        super(text);
        this.variant = variant;
        this.iconName = iconName;
        setFont(Theme.BODY_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    public ModernButton small() {
        this.small = true;
        setFont(Theme.SMALL_BOLD);
        return this;
    }

    public ModernButton pill() {
        this.radius = 999;
        return this;
    }

    public void setVariant(Variant v) {
        this.variant = v;
        repaint();
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int iconW = iconName != null ? (small ? 14 : 17) + (getText().isEmpty() ? 0 : 8) : 0;
        int padX = small ? 12 : 18;
        int h = small ? 32 : 42;
        int w = fm.stringWidth(getText()) + iconW + padX * 2;
        return new Dimension(Math.max(w, h), h);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    private Color[] colors() {
        // returns {background, foreground, border}
        boolean on = isEnabled();
        switch (variant) {
            case PRIMARY:
                return new Color[]{!on ? Theme.BORDER_STRONG : pressed ? Theme.PRIMARY_DARK : hover ? Theme.PRIMARY_HOVER : Theme.PRIMARY,
                        Color.WHITE, null};
            case DANGER:
                return new Color[]{hover ? Theme.PRIMARY : Theme.PRIMARY_SOFT, hover ? Color.WHITE : Theme.PRIMARY, null};
            case SUCCESS:
                return new Color[]{hover ? Theme.SUCCESS : Theme.SUCCESS_SOFT, hover ? Color.WHITE : Theme.SUCCESS, null};
            case SECONDARY:
                return new Color[]{pressed ? Theme.BORDER : hover ? Theme.NEUTRAL_SOFT : Theme.SURFACE, Theme.TEXT, Theme.BORDER_STRONG};
            case OUTLINE:
                return new Color[]{hover ? Theme.PRIMARY_SOFT : Theme.alpha(Color.WHITE, 0), Theme.PRIMARY, Theme.PRIMARY};
            case LIGHT:
                return new Color[]{hover ? Color.WHITE : Theme.alpha(Color.WHITE, 235), Theme.PRIMARY, null};
            case GHOST:
            default:
                return new Color[]{hover ? Theme.NEUTRAL_SOFT : Theme.alpha(Color.WHITE, 0),
                        hover ? Theme.TEXT : Theme.TEXT_SECONDARY, null};
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        Color[] c = colors();
        int w = getWidth(), h = getHeight();
        double r = Math.min(radius, h);
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, r, r);
        g2.setColor(c[0]);
        g2.fill(shape);
        if (c[2] != null) {
            g2.setColor(c[2]);
            g2.draw(shape);
        }
        if (variant == Variant.PRIMARY && isEnabled() && hover) {
            g2.setColor(Theme.alpha(Color.WHITE, 25));
            g2.fill(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h / 2.0, r, r));
        }
        FontMetrics fm = g2.getFontMetrics(getFont());
        int iconSize = small ? 14 : 17;
        int textW = fm.stringWidth(getText());
        int gap = (iconName != null && !getText().isEmpty()) ? 8 : 0;
        int contentW = textW + (iconName != null ? iconSize + gap : 0);
        int x = (w - contentW) / 2;
        Color fg = isEnabled() ? c[1] : Theme.TEXT_MUTED;
        if (variant == Variant.PRIMARY && !isEnabled()) fg = Color.WHITE;
        if (iconName != null) {
            Icons.paint(g2, iconName, x, (h - iconSize) / 2.0, iconSize, fg, false);
            x += iconSize + gap;
        }
        g2.setFont(getFont());
        g2.setColor(fg);
        g2.drawString(getText(), x, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}

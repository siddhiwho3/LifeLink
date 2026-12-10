package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.JPasswordField;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Rounded password field with placeholder. */
public class ModernPasswordField extends JPasswordField {

    private final String placeholder;

    public ModernPasswordField(String placeholder) {
        this.placeholder = placeholder;
        setFont(Theme.BODY);
        setForeground(Theme.TEXT);
        setBackground(Theme.SURFACE);
        setCaretColor(Theme.PRIMARY);
        setEchoChar('•');
        setBorder(new RoundedBorder());
        setOpaque(false);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { putClientProperty("error", false); repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public String getValue() {
        return new String(getPassword());
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 120), Math.max(d.height, 42));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(getBackground());
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        g2.dispose();
        super.paintComponent(g);
        if (getPassword().length == 0 && placeholder != null) {
            Graphics2D p = Theme.smooth(g);
            p.setColor(Theme.TEXT_MUTED);
            p.setFont(Theme.BODY);
            FontMetrics fm = p.getFontMetrics();
            p.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            p.dispose();
        }
    }
}

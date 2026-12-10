package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Rounded text field with placeholder text and focus highlight. */
public class ModernTextField extends JTextField {

    private String placeholder;

    public ModernTextField() {
        this("");
    }

    public ModernTextField(String placeholder) {
        this.placeholder = placeholder;
        setFont(Theme.BODY);
        setForeground(Theme.TEXT);
        setBackground(Theme.SURFACE);
        setCaretColor(Theme.PRIMARY);
        setSelectionColor(Theme.PRIMARY_SOFT_2);
        setBorder(new RoundedBorder());
        setOpaque(false);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { putClientProperty("error", false); repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 120), Math.max(d.height, 42));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(isEnabled() && isEditable() ? getBackground() : Theme.NEUTRAL_SOFT);
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
            Graphics2D p = Theme.smooth(g);
            p.setColor(Theme.TEXT_MUTED);
            p.setFont(getFont());
            FontMetrics fm = p.getFontMetrics();
            p.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            p.dispose();
        }
    }
}

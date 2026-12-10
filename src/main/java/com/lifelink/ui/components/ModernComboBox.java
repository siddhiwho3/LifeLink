package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import java.util.function.Function;

/**
 * Styled drop-down (GENERIC over its item type).
 * An optional "placeholder" item (null) can represent "All" / "Select…".
 */
public class ModernComboBox<T> extends JComboBox<T> {

    private Function<T, String> labeler = v -> v == null ? "" : v.toString();
    private String nullLabel = "Select…";

    public ModernComboBox() {
        setFont(Theme.BODY);
        setBackground(Theme.SURFACE);
        setForeground(Theme.TEXT);
        setBorder(new RoundedBorder(10, new java.awt.Insets(4, 8, 4, 4)));
        setOpaque(false);
        setUI(new ModernUI());
        setMaximumRowCount(12);
        setRenderer(new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                setText(value == null ? nullLabel : labeler.apply((T) value));
                setFont(Theme.BODY);
                setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
                if (index >= 0) {
                    setBackground(sel ? Theme.PRIMARY_SOFT : Theme.SURFACE);
                    setForeground(sel ? Theme.PRIMARY_DARK : Theme.TEXT);
                } else {
                    setOpaque(false);
                    setForeground(value == null ? Theme.TEXT_MUTED : Theme.TEXT);
                    setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                }
                return this;
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { putClientProperty("error", false); repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public ModernComboBox(List<T> items, boolean includeNull, String nullLabel) {
        this();
        setItems(items, includeNull, nullLabel);
    }

    public final void setItems(List<T> items, boolean includeNull, String nullLabel) {
        Object keep = getSelectedItem();
        removeAllItems();
        this.nullLabel = nullLabel;
        if (includeNull) addItem(null);
        for (T t : items) addItem(t);
        if (keep != null) setSelectedItem(keep);
        else if (getItemCount() > 0) setSelectedIndex(0);
    }

    public void setLabeler(Function<T, String> labeler) {
        this.labeler = labeler;
        repaint();
    }

    @SuppressWarnings("unchecked")
    public T getSelected() {
        return (T) getSelectedItem();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 140), 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(isEnabled() ? Theme.SURFACE : Theme.NEUTRAL_SOFT);
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }

    /** Flat UI with a chevron arrow and a bordered popup. */
    private static class ModernUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.smooth(g);
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusable(false);
            b.setPreferredSize(new Dimension(28, 28));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // transparent – the combo paints its own rounded background
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            ((JComponent) popup.getList()).setBackground(Theme.SURFACE);
            return popup;
        }
    }
}

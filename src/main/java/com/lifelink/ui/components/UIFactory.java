package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Small factory methods for consistently styled labels, headers, rows and form grids. */
public final class UIFactory {

    private UIFactory() { }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) {
        return label(text, Theme.H3, Theme.TEXT);
    }

    public static JLabel muted(String text) {
        return label(text, Theme.SMALL, Theme.TEXT_MUTED);
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = label(text, Theme.SMALL_BOLD, Theme.TEXT_SECONDARY);
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        return l;
    }

    /** Page heading with subtitle on the left and actions on the right. */
    public static JPanel pageHeader(String title, String subtitle, JComponent... actions) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel t = label(title, Theme.H2, Theme.TEXT);
        text.add(t);
        if (subtitle != null) {
            text.add(Box.createVerticalStrut(4));
            text.add(label(subtitle, Theme.BODY, Theme.TEXT_SECONDARY));
        }
        p.add(text, BorderLayout.CENTER);
        if (actions.length > 0) p.add(row(8, actions), BorderLayout.EAST);
        return p;
    }

    /** Card section heading with optional right-side component. */
    public static JPanel sectionHeader(String title, String subtitle, JComponent right) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(label(title, Theme.TITLE, Theme.TEXT));
        if (subtitle != null) {
            text.add(Box.createVerticalStrut(2));
            text.add(label(subtitle, Theme.SMALL, Theme.TEXT_MUTED));
        }
        p.add(text, BorderLayout.CENTER);
        if (right != null) p.add(right, BorderLayout.EAST);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return p;
    }

    /** Horizontal row of components. */
    public static JPanel row(int gap, JComponent... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        for (JComponent c : items) p.add(c);
        return p;
    }

    /** Horizontal row that wraps when narrow (responsive toolbar). */
    public static JPanel wrapRow(int gap, JComponent... items) {
        JPanel p = new JPanel(new WrapFlowLayout(FlowLayout.LEFT, gap, 8));
        p.setOpaque(false);
        for (JComponent c : items) p.add(c);
        return p;
    }

    public static JComponent labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(fieldLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    public static JCheckBox checkBox(String text) {
        JCheckBox c = new JCheckBox(text);
        c.setFont(Theme.BODY);
        c.setForeground(Theme.TEXT);
        c.setOpaque(false);
        c.setFocusPainted(false);
        return c;
    }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setFont(Theme.BODY);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new RoundedBorder());
        return a;
    }

    /** Coloured information banner (info / warning / disclaimer). */
    public static JComponent banner(String iconName, String text, Color fg, Color bg) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(12, 0), bg, 12, false);
        p.setBorderColor(Theme.alpha(fg, 60));
        p.padding(12, 14, 12, 14);
        JLabel icon = new JLabel(Icons.get(iconName, 20, fg));
        icon.setVerticalAlignment(SwingConstants.TOP);
        p.add(icon, BorderLayout.WEST);
        p.add(new WrapLabel(text, Theme.SMALL, Theme.mix(fg, Theme.TEXT, 0.35)), BorderLayout.CENTER);
        return p;
    }

    /**
     * Responsive two-column form grid. Fields are added in order; "wide" fields span both columns.
     */
    public static class FormGrid extends JPanel {
        private int index = 0;
        private int rowY = 0;
        private final int columns;

        public FormGrid(int columns) {
            super(new GridBagLayout());
            this.columns = columns;
            setOpaque(false);
        }

        public FormGrid add(String label, JComponent field) {
            return add(label, field, false);
        }

        public FormGrid addWide(String label, JComponent field) {
            return add(label, field, true);
        }

        private FormGrid add(String label, JComponent field, boolean wide) {
            if (wide && index % columns != 0) {
                index = 0;
                rowY++;
            }
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = wide ? 0 : index % columns;
            g.gridy = rowY;
            g.gridwidth = wide ? columns : 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.anchor = GridBagConstraints.NORTHWEST;
            g.insets = new Insets(0, g.gridx == 0 ? 0 : 8, 14, (g.gridx + g.gridwidth) >= columns ? 0 : 8);
            super.add(label == null ? field : labeled(label, field), g);
            if (wide) {
                rowY++;
                index = 0;
            } else {
                index++;
                if (index % columns == 0) rowY++;
            }
            return this;
        }
    }
}

package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Card with an icon tile, a big number and a caption. Values are always loaded from the DB. */
public class StatCard extends RoundedPanel {

    private final JLabel value = new JLabel("—");
    private final JLabel caption = new JLabel();
    private final JLabel hint = new JLabel(" ");

    public StatCard(String title, String iconName, Color accent) {
        super(new BorderLayout(16, 0));
        padding(20, 20, 18, 20);

        JComponent tile = new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(48, 48); }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.mix(accent, Color.WHITE, 0.88));
                g2.fillRoundRect(0, 0, 48, 48, 14, 14);
                Icons.paint(g2, iconName, 12, 12, 24, accent, false);
                g2.dispose();
            }
        };
        JPanel tileWrap = new JPanel(new BorderLayout());
        tileWrap.setOpaque(false);
        tileWrap.add(tile, BorderLayout.NORTH);

        caption.setText(title);
        caption.setFont(Theme.SMALL_BOLD);
        caption.setForeground(Theme.TEXT_SECONDARY);
        value.setFont(Theme.STAT);
        value.setForeground(Theme.TEXT);
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.TEXT_MUTED);

        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);
        text.add(caption, BorderLayout.NORTH);
        text.add(value, BorderLayout.CENTER);
        text.add(hint, BorderLayout.SOUTH);
        text.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        add(tileWrap, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }

    public void setValue(Object v) {
        value.setText(String.valueOf(v));
    }

    public void setHint(String text) {
        hint.setText(text == null || text.isEmpty() ? " " : text);
    }

    public void setHintColor(Color c) {
        hint.setForeground(c);
    }
}

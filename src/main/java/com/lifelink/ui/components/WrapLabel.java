package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JTextArea;
import javax.swing.text.View;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * A read-only, transparent, word-wrapping text block that reports the correct height
 * for whatever width the layout gives it (JLabel cannot wrap without HTML widths).
 */
public class WrapLabel extends JTextArea {

    private int lastWidth = -1;

    public WrapLabel(String text) {
        this(text, Theme.BODY, Theme.TEXT_SECONDARY);
    }

    public WrapLabel(String text, Font font, Color color) {
        super(text);
        setFont(font);
        setForeground(color);
        setLineWrap(true);
        setWrapStyleWord(true);
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setHighlighter(null);
        // never let the caret scroll an enclosing scroll pane
        ((javax.swing.text.DefaultCaret) getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        setBorder(BorderFactory.createEmptyBorder());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (getWidth() != lastWidth) {
                    lastWidth = getWidth();
                    revalidate();
                }
            }
        });
    }

    /** A read-only label must never scroll its parent (the text caret would otherwise do so). */
    @Override
    public void scrollRectToVisible(java.awt.Rectangle r) { }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : 260;
        Insets in = getInsets();
        View root = getUI().getRootView(this);
        root.setSize(Math.max(1, w - in.left - in.right), Integer.MAX_VALUE);
        int h = (int) Math.ceil(root.getPreferredSpan(View.Y_AXIS)) + in.top + in.bottom;
        return new Dimension(w, h);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(60, getPreferredSize().height);
    }
}

package com.lifelink.ui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * Centres a single child horizontally and limits its width (like a CSS
 * "max-width + margin: auto" container). Used for the public website sections.
 */
public class MaxWidthLayout implements LayoutManager {

    private final int maxWidth;

    public MaxWidthLayout(int maxWidth) {
        this.maxWidth = maxWidth;
    }

    private Component child(Container parent) {
        return parent.getComponentCount() > 0 ? parent.getComponent(0) : null;
    }

    private int childWidth(Container parent) {
        Insets in = parent.getInsets();
        int w = parent.getWidth() > 0 ? parent.getWidth() : maxWidth + in.left + in.right;
        return Math.max(200, Math.min(maxWidth, w - in.left - in.right));
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets in = parent.getInsets();
        Component c = child(parent);
        if (c == null) return new Dimension(in.left + in.right, in.top + in.bottom);
        int w = childWidth(parent);
        c.setSize(w, Math.max(1, c.getHeight()));
        Dimension d = c.getPreferredSize();
        return new Dimension(Math.min(d.width, w) + in.left + in.right, d.height + in.top + in.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return preferredLayoutSize(parent);
    }

    @Override
    public void layoutContainer(Container parent) {
        Component c = child(parent);
        if (c == null) return;
        Insets in = parent.getInsets();
        int w = childWidth(parent);
        int x = in.left + Math.max(0, (parent.getWidth() - in.left - in.right - w) / 2);
        c.setSize(w, Math.max(1, c.getHeight()));
        int h = Math.max(c.getPreferredSize().height, parent.getHeight() - in.top - in.bottom);
        c.setBounds(x, in.top, w, h);
    }

    @Override public void addLayoutComponent(String name, Component comp) { }
    @Override public void removeLayoutComponent(Component comp) { }
}

package com.lifelink.ui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * RESPONSIVE layout: places children in equal-width columns. The number of columns
 * depends on the available width (each cell is at least minCellWidth wide), so cards
 * reflow from 4 → 2 → 1 columns as the window narrows.
 */
public class ResponsiveGridLayout implements LayoutManager {

    private final int minCellWidth;
    private final int maxColumns;
    private final int hgap;
    private final int vgap;

    public ResponsiveGridLayout(int minCellWidth, int maxColumns, int hgap, int vgap) {
        this.minCellWidth = minCellWidth;
        this.maxColumns = maxColumns;
        this.hgap = hgap;
        this.vgap = vgap;
    }

    private int columnsFor(int width, int count) {
        int cols = Math.max(1, (width + hgap) / (minCellWidth + hgap));
        return Math.max(1, Math.min(Math.min(cols, maxColumns), Math.max(1, count)));
    }

    private int availableWidth(Container parent) {
        Insets in = parent.getInsets();
        int w = parent.getWidth();
        if (w <= 0 && parent.getParent() != null) w = parent.getParent().getWidth();
        if (w <= 0) w = maxColumns * (minCellWidth + hgap);
        return Math.max(minCellWidth, w - in.left - in.right);
    }

    /** Computes row heights (and optionally lays out) for the given width. */
    private int doLayout(Container parent, boolean apply) {
        Insets in = parent.getInsets();
        int width = availableWidth(parent);
        int n = 0;
        for (Component c : parent.getComponents()) if (c.isVisible()) n++;
        int cols = columnsFor(width, n);
        int cellW = (width - (cols - 1) * hgap) / cols;
        int y = in.top;
        int i = 0;
        Component[] row = new Component[cols];
        int rowCount = 0;
        for (Component c : parent.getComponents()) {
            if (!c.isVisible()) continue;
            row[rowCount++] = c;
            i++;
            if (rowCount == cols || i == n) {
                int rowH = 0;
                for (int k = 0; k < rowCount; k++) {
                    row[k].setSize(cellW, Math.max(1, row[k].getHeight()));
                    rowH = Math.max(rowH, row[k].getPreferredSize().height);
                }
                if (apply) {
                    for (int k = 0; k < rowCount; k++) {
                        row[k].setBounds(in.left + k * (cellW + hgap), y, cellW, rowH);
                    }
                }
                y += rowH + vgap;
                rowCount = 0;
            }
        }
        return (n == 0 ? in.top : y - vgap) + in.bottom;
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        int h = doLayout(parent, false);
        Insets in = parent.getInsets();
        return new Dimension(minCellWidth + in.left + in.right, h);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return preferredLayoutSize(parent);
    }

    @Override
    public void layoutContainer(Container parent) {
        doLayout(parent, true);
    }

    @Override public void addLayoutComponent(String name, Component comp) { }
    @Override public void removeLayoutComponent(Component comp) { }
}

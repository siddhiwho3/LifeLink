package com.lifelink.ui.components;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;

/**
 * Vertical stack: children take the full width, one under another, with a fixed gap.
 * Implements Scrollable so that inside a JScrollPane it follows the viewport width
 * (only vertical scrolling) — essential for a responsive page.
 */
public class VStack extends JPanel implements Scrollable {

    private final int gap;
    private int row = 0;
    private Component filler;

    public VStack(int gap) {
        super(new GridBagLayout());
        this.gap = gap;
        setOpaque(false);
    }

    public VStack add(JComponent c) {
        return addWeighted(c, 0.0);
    }

    /** This child grows vertically to fill the remaining space (e.g. a table). */
    public VStack addGrow(JComponent c) {
        return addWeighted(c, 1.0);
    }

    private VStack addWeighted(JComponent c, double weightY) {
        if (filler != null) {
            remove(filler);
            filler = null;
        }
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row++;
        g.weightx = 1;
        g.weighty = weightY;
        g.fill = weightY > 0 ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTH;
        g.insets = new Insets(row == 1 ? 0 : gap, 0, 0, 0);
        super.add(c, g);
        return this;
    }

    /** Pushes everything to the top (call after the last add if nothing grows). */
    public VStack fillRest() {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        filler = Box.createGlue();
        super.add(filler, g);
        return this;
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
        return o == SwingConstants.VERTICAL ? r.height - 40 : r.width - 40;
    }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }
}

package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A styled, sortable JTable bound to a GenericTableModel&lt;T&gt;.
 * Status enums are automatically drawn as coloured pills; dates are formatted.
 */
public class StyledTable<T> extends JTable {

    private final GenericTableModel<T> model;
    private String emptyMessage = "No records found";

    public StyledTable(GenericTableModel<T> model) {
        super(model);
        this.model = model;
        setRowHeight(44);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(Theme.BORDER);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setBackground(Theme.SURFACE);
        setForeground(Theme.TEXT);
        setSelectionBackground(Theme.PRIMARY_SOFT);
        setSelectionForeground(Theme.TEXT);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFont(Theme.BODY);
        setAutoCreateRowSorter(false);
        setFocusable(true);

        // sorting: Comparable values compare naturally (dates, enums, numbers); others by text
        TableRowSorter<GenericTableModel<T>> sorter = new TableRowSorter<>(model);
        for (int i = 0; i < model.getColumnCount(); i++) {
            sorter.setComparator(i, (a, b) -> {
                if (a instanceof Comparable && b != null && a.getClass() == b.getClass()) {
                    @SuppressWarnings("unchecked") Comparable<Object> ca = (Comparable<Object>) a;
                    return ca.compareTo(b);
                }
                return String.valueOf(a).compareToIgnoreCase(String.valueOf(b));
            });
        }
        setRowSorter(sorter);

        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(10, 42));
        header.setDefaultRenderer(new HeaderRenderer());
        header.setBackground(Theme.SURFACE_ALT);

        setDefaultRenderer(Object.class, new CellRenderer());
        for (int i = 0; i < model.getColumnCount(); i++) {
            int w = model.getPreferredWidth(i);
            if (w > 0) getColumnModel().getColumn(i).setPreferredWidth(w);
        }
    }

    public void setEmptyMessage(String msg) {
        this.emptyMessage = msg;
    }

    public void setRows(List<T> rows) {
        model.setRows(rows);
    }

    public GenericTableModel<T> getGenericModel() {
        return model;
    }

    /** The object behind the selected row (sorting-aware), or null. */
    public T getSelectedItem() {
        int view = getSelectedRow();
        if (view < 0) return null;
        return model.getRow(convertRowIndexToModel(view));
    }

    public List<T> getVisibleItems() {
        List<T> list = new ArrayList<>();
        for (int i = 0; i < getRowCount(); i++) list.add(model.getRow(convertRowIndexToModel(i)));
        return list;
    }

    /** Runs the action when a row is double-clicked. */
    public void onDoubleClick(Consumer<T> action) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && getSelectedItem() != null) action.accept(getSelectedItem());
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            Graphics2D g2 = Theme.smooth(g);
            Icons.paint(g2, "search", getWidth() / 2.0 - 14, 36, 28, Theme.TEXT_MUTED, false);
            g2.setFont(Theme.BODY);
            g2.setColor(Theme.TEXT_MUTED);
            int w = g2.getFontMetrics().stringWidth(emptyMessage);
            g2.drawString(emptyMessage, (getWidth() - w) / 2, 92);
            g2.dispose();
        }
    }

    /** Wraps the table in a rounded card with a scroll pane. */
    public JComponent inCard() {
        JScrollPane sp = ModernScrollBarUI.scroll(this);
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.getViewport().setOpaque(true);
        sp.setColumnHeaderView(getTableHeader());
        if (sp.getColumnHeader() != null) sp.getColumnHeader().setBackground(Theme.SURFACE_ALT);
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.padding(6, 6, 6, 6);
        card.add(sp, BorderLayout.CENTER);
        card.setMinimumSize(new Dimension(200, 220));
        card.setPreferredSize(new Dimension(400, 360));
        return card;
    }

    // ------------------------------------------------------------------ renderers

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
            l.setText(v == null ? "" : v.toString().toUpperCase());
            l.setFont(Theme.SMALL_BOLD);
            l.setForeground(Theme.TEXT_SECONDARY);
            l.setBackground(Theme.SURFACE_ALT);
            l.setOpaque(true);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(0, 14, 0, 8)));
            return l;
        }
    }

    private static class CellRenderer implements TableCellRenderer {
        private final DefaultTableCellRenderer text = new DefaultTableCellRenderer();
        private final PillCell pill = new PillCell();

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            Color bg = sel ? Theme.PRIMARY_SOFT : Theme.SURFACE;
            Color[] style = Badges.styleFor(v);
            if (style != null) {
                pill.set(Badges.textFor(v), style[0], style[1], bg);
                return pill;
            }
            JLabel l = (JLabel) text.getTableCellRendererComponent(t, format(v), sel, false, row, col);
            l.setFont(col == 0 ? Theme.BODY_BOLD : Theme.BODY);
            l.setForeground(Theme.TEXT);
            l.setBackground(bg);
            l.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 8));
            l.setToolTipText(l.getText().length() > 28 ? l.getText() : null);
            return l;
        }

        private String format(Object v) {
            if (v == null) return "—";
            if (v instanceof LocalDate) return DateUtil.format((LocalDate) v);
            if (v instanceof LocalDateTime) return DateUtil.format((LocalDateTime) v);
            return v.toString();
        }
    }

    private static class PillCell extends JPanel {
        private String text;
        private Color fg, pillBg;

        PillCell() {
            setOpaque(true);
        }

        void set(String text, Color fg, Color pillBg, Color rowBg) {
            this.text = text;
            this.fg = fg;
            this.pillBg = pillBg;
            setBackground(rowBg);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Theme.smooth(g);
            Badges.paintPill(g2, text, fg, pillBg, 12, (getHeight() - 24) / 2, 24);
            g2.dispose();
        }
    }
}

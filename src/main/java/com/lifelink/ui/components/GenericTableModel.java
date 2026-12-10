package com.lifelink.ui.components;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * GENERIC table model: one class shows any list of objects (donors, units, requests ...).
 * Each column is defined by a name and a function that extracts the cell value from a row object.
 *
 *   GenericTableModel<BloodUnit> m = new GenericTableModel<BloodUnit>()
 *        .column("Unit", BloodUnit::getUnitCode)
 *        .column("Group", BloodUnit::getBloodGroup);
 */
public class GenericTableModel<T> extends AbstractTableModel {

    private final List<String> names = new ArrayList<>();
    private final List<Function<T, Object>> getters = new ArrayList<>();
    private final List<Integer> widths = new ArrayList<>();
    private List<T> rows = new ArrayList<>();

    public GenericTableModel<T> column(String name, Function<T, Object> getter) {
        return column(name, getter, -1);
    }

    public GenericTableModel<T> column(String name, Function<T, Object> getter, int preferredWidth) {
        names.add(name);
        getters.add(getter);
        widths.add(preferredWidth);
        return this;
    }

    public void setRows(List<T> rows) {
        this.rows = rows == null ? new ArrayList<>() : new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public List<T> getRows() {
        return Collections.unmodifiableList(rows);
    }

    public T getRow(int modelIndex) {
        return modelIndex >= 0 && modelIndex < rows.size() ? rows.get(modelIndex) : null;
    }

    public int getPreferredWidth(int column) {
        return widths.get(column);
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return names.size(); }
    @Override public String getColumnName(int c) { return names.get(c); }

    @Override
    public Object getValueAt(int r, int c) {
        return getters.get(c).apply(rows.get(r));
    }
}

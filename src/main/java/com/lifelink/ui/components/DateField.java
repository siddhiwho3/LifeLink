package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;

/**
 * Date (or date-time) picker based on JSpinner + SpinnerDateModel.
 * Users can type the date or use the arrow keys / buttons.
 */
public class DateField extends JSpinner {

    private final boolean withTime;

    public DateField(LocalDate initial) {
        this(DateUtil.toUtilDate(initial == null ? LocalDate.now() : initial), false);
    }

    public DateField(LocalDateTime initial) {
        this(DateUtil.toUtilDate(initial), true);
    }

    private DateField(Date initial, boolean withTime) {
        super(new SpinnerDateModel(initial, null, null, withTime ? Calendar.HOUR_OF_DAY : Calendar.DAY_OF_MONTH));
        this.withTime = withTime;
        DateEditor editor = new DateEditor(this, withTime ? "dd MMM yyyy  HH:mm" : "dd MMM yyyy");
        setEditor(editor);
        editor.getTextField().setFont(Theme.BODY);
        editor.getTextField().setForeground(Theme.TEXT);
        editor.getTextField().setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        editor.getTextField().setOpaque(false);
        editor.setOpaque(false);
        setOpaque(false);
        setBorder(new RoundedBorder(10, new java.awt.Insets(5, 6, 5, 4)));
        for (java.awt.Component c : getComponents()) {
            if (c instanceof JComponent && !(c instanceof DateEditor)) {
                ((JComponent) c).setOpaque(false);
            }
        }
    }

    public LocalDate getDate() {
        return DateUtil.fromUtilDate((Date) getValue());
    }

    public LocalDateTime getDateTime() {
        return DateUtil.fromUtilDateTime((Date) getValue());
    }

    public void setDate(LocalDate d) {
        setValue(DateUtil.toUtilDate(d));
    }

    public void setDateTime(LocalDateTime dt) {
        setValue(DateUtil.toUtilDate(dt));
    }

    public boolean isWithTime() {
        return withTime;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, withTime ? 200 : 150), 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}

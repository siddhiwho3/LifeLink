package com.lifelink.ui.components;

import com.lifelink.enums.AppointmentStatus;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.DonationStatus;
import com.lifelink.enums.NotificationType;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UnitStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.ui.theme.Theme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Status pills. styleFor() maps any status enum to {foreground, background} colours,
 * so the same visual language is used in tables, cards and lists.
 */
public final class Badges {

    private Badges() { }

    /** Returns {fg, bg} for a value that should be shown as a badge, or null. */
    public static Color[] styleFor(Object v) {
        if (v instanceof UnitStatus) {
            switch ((UnitStatus) v) {
                case AVAILABLE: return pair(Theme.SUCCESS, Theme.SUCCESS_SOFT);
                case RESERVED:  return pair(Theme.INFO, Theme.INFO_SOFT);
                case ALLOCATED: return pair(Theme.VIOLET, Theme.VIOLET_SOFT);
                case EXPIRED:   return pair(Theme.WARNING, Theme.WARNING_SOFT);
                default:        return pair(Theme.TEXT_SECONDARY, Theme.NEUTRAL_SOFT);
            }
        }
        if (v instanceof RequestStatus) {
            switch ((RequestStatus) v) {
                case PENDING:    return pair(Theme.WARNING, Theme.WARNING_SOFT);
                case PROCESSING: return pair(Theme.INFO, Theme.INFO_SOFT);
                case FULFILLED:  return pair(Theme.SUCCESS, Theme.SUCCESS_SOFT);
                default:         return pair(Theme.TEXT_SECONDARY, Theme.NEUTRAL_SOFT);
            }
        }
        if (v instanceof UrgencyLevel) {
            switch ((UrgencyLevel) v) {
                case CRITICAL: return pair(Color.WHITE, Theme.PRIMARY);
                case HIGH:     return pair(Theme.WARNING, Theme.WARNING_SOFT);
                default:       return pair(Theme.INFO, Theme.INFO_SOFT);
            }
        }
        if (v instanceof DonationStatus) {
            switch ((DonationStatus) v) {
                case COMPLETED: return pair(Theme.SUCCESS, Theme.SUCCESS_SOFT);
                case SCHEDULED: return pair(Theme.INFO, Theme.INFO_SOFT);
                case DEFERRED:  return pair(Theme.WARNING, Theme.WARNING_SOFT);
                default:        return pair(Theme.TEXT_SECONDARY, Theme.NEUTRAL_SOFT);
            }
        }
        if (v instanceof AppointmentStatus) {
            switch ((AppointmentStatus) v) {
                case SCHEDULED: return pair(Theme.INFO, Theme.INFO_SOFT);
                case COMPLETED: return pair(Theme.SUCCESS, Theme.SUCCESS_SOFT);
                case MISSED:    return pair(Theme.WARNING, Theme.WARNING_SOFT);
                default:        return pair(Theme.TEXT_SECONDARY, Theme.NEUTRAL_SOFT);
            }
        }
        if (v instanceof NotificationType) {
            switch ((NotificationType) v) {
                case CRITICAL: return pair(Theme.PRIMARY, Theme.PRIMARY_SOFT);
                case WARNING:  return pair(Theme.WARNING, Theme.WARNING_SOFT);
                case SUCCESS:  return pair(Theme.SUCCESS, Theme.SUCCESS_SOFT);
                default:       return pair(Theme.INFO, Theme.INFO_SOFT);
            }
        }
        if (v instanceof BloodGroup) return pair(Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT);
        if (v instanceof Boolean) {
            return (Boolean) v ? pair(Theme.SUCCESS, Theme.SUCCESS_SOFT) : pair(Theme.TEXT_SECONDARY, Theme.NEUTRAL_SOFT);
        }
        return null;
    }

    public static String textFor(Object v) {
        if (v instanceof Boolean) return (Boolean) v ? "Yes" : "No";
        if (v instanceof NotificationType) {
            String n = ((NotificationType) v).name();
            return n.charAt(0) + n.substring(1).toLowerCase();
        }
        return String.valueOf(v);
    }

    private static Color[] pair(Color fg, Color bg) {
        return new Color[]{fg, bg};
    }

    /** Draws a pill at (x, y). Returns its width. */
    public static int paintPill(Graphics2D g2, String text, Color fg, Color bg, int x, int y, int height) {
        g2.setFont(Theme.SMALL_BOLD);
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 28;
        g2.setColor(bg);
        g2.fillRoundRect(x, y, w, height, height, height);
        g2.setColor(fg);
        g2.fillOval(x + 8, y + height / 2 - 3, 6, 6);
        g2.drawString(text, x + 19, y + (height - fm.getHeight()) / 2 + fm.getAscent());
        return w + 6;
    }

    /** A stand-alone badge component. */
    public static JComponent of(Object value) {
        Color[] s = styleFor(value);
        if (s == null) s = pair(Theme.TEXT_SECONDARY, Theme.NEUTRAL_SOFT);
        return of(textFor(value), s[0], s[1]);
    }

    public static JComponent of(String text, Color fg, Color bg) {
        return new JComponent() {
            {
                setFont(Theme.SMALL_BOLD);
                setOpaque(false);
            }

            @Override
            public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(Theme.SMALL_BOLD);
                return new Dimension(fm.stringWidth(text) + 34, 24);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                paintPill(g2, text, fg, bg, 0, 0, 24);
                g2.dispose();
            }
        };
    }
}

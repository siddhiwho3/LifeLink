package com.lifelink.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * The LIFE-LINK design system: one place for colours, fonts, radii and spacing.
 * Every component reads from here so the whole application looks consistent.
 */
public final class Theme {

    private Theme() { }

    // ---------- brand ----------
    public static final Color PRIMARY = new Color(0xC8102E);
    public static final Color PRIMARY_HOVER = new Color(0xAE0D27);
    public static final Color PRIMARY_DARK = new Color(0x8A0A1F);
    public static final Color PRIMARY_SOFT = new Color(0xFDECEF);
    public static final Color PRIMARY_SOFT_2 = new Color(0xF9D5DB);

    // ---------- neutrals ----------
    public static final Color BG = new Color(0xF5F6F8);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(0xFAFAFB);
    public static final Color NEUTRAL_SOFT = new Color(0xF1F2F4);
    public static final Color BORDER = new Color(0xE5E7EB);
    public static final Color BORDER_STRONG = new Color(0xD1D5DB);
    public static final Color TEXT = new Color(0x111827);
    public static final Color TEXT_SECONDARY = new Color(0x4B5563);
    public static final Color TEXT_MUTED = new Color(0x9CA3AF);
    public static final Color DARK = new Color(0x1A1416);

    // ---------- status ----------
    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color SUCCESS_SOFT = new Color(0xDCFCE7);
    public static final Color WARNING = new Color(0xB45309);
    public static final Color WARNING_SOFT = new Color(0xFEF3C7);
    public static final Color INFO = new Color(0x1D4ED8);
    public static final Color INFO_SOFT = new Color(0xDBEAFE);
    public static final Color VIOLET = new Color(0x6D28D9);
    public static final Color VIOLET_SOFT = new Color(0xEDE9FE);
    public static final Color DANGER = PRIMARY;
    public static final Color DANGER_SOFT = PRIMARY_SOFT;

    /** Chart palette (red family first, then supporting hues). */
    public static final Color[] CHART = {
            new Color(0xC8102E), new Color(0xE85D75), new Color(0x8A0A1F), new Color(0xF4A3B1),
            new Color(0x4B5563), new Color(0x9CA3AF), new Color(0xB45309), new Color(0x1D4ED8)
    };

    // ---------- shape ----------
    public static final int RADIUS = 16;
    public static final int RADIUS_SM = 10;
    public static final int GAP = 16;
    public static final int PAD = 24;

    // ---------- typography ----------
    public static final String FONT_FAMILY = resolveFontFamily();

    public static final Font DISPLAY = font(Font.BOLD, 46);
    public static final Font H1 = font(Font.BOLD, 32);
    public static final Font H2 = font(Font.BOLD, 24);
    public static final Font H3 = font(Font.BOLD, 18);
    public static final Font TITLE = font(Font.BOLD, 15);
    public static final Font BODY = font(Font.PLAIN, 14);
    public static final Font BODY_BOLD = font(Font.BOLD, 14);
    public static final Font SMALL = font(Font.PLAIN, 12);
    public static final Font SMALL_BOLD = font(Font.BOLD, 12);
    public static final Font STAT = font(Font.BOLD, 30);

    public static Font font(int style, float size) {
        return new Font(FONT_FAMILY, style, Math.round(size));
    }

    private static String resolveFontFamily() {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto",
                "Noto Sans", "Ubuntu", "DejaVu Sans", "Arial"}) {
            if (available.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    public static Color mix(Color a, Color b, double t) {
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Returns an anti-aliased Graphics2D copy (caller must dispose). */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /** Global Swing defaults so even dialogs and tooltips match the design system. */
    public static void install() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        FontUIResource body = new FontUIResource(BODY);
        for (String key : new String[]{"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "TextArea.font", "ComboBox.font", "Table.font", "TableHeader.font", "List.font", "CheckBox.font",
                "RadioButton.font", "ToolTip.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "Spinner.font", "FormattedTextField.font", "TabbedPane.font", "Menu.font", "MenuItem.font"}) {
            UIManager.put(key, body);
        }
        UIManager.put("Panel.background", new ColorUIResource(BG));
        UIManager.put("OptionPane.background", new ColorUIResource(SURFACE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.background", new ColorUIResource(DARK));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Table.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("List.selectionBackground", new ColorUIResource(PRIMARY_SOFT));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("CheckBox.background", new ColorUIResource(SURFACE));
        UIManager.put("RadioButton.background", new ColorUIResource(SURFACE));
        UIManager.put("Button.focus", new ColorUIResource(alpha(PRIMARY, 0)));
        UIManager.put("TextField.caretForeground", new ColorUIResource(PRIMARY));
        UIManager.put("ProgressBar.foreground", new ColorUIResource(PRIMARY));
    }
}

package com.lifelink.ui.components;

import com.lifelink.exception.LifeLinkException;
import com.lifelink.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Styled modal dialogs (message, confirm, input, custom form) that match the design system.
 */
public final class Dialogs {

    private Dialogs() { }

    private static JDialog base(Component parent, String title) {
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(w, title, JDialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    private static JPanel shell(String iconName, Color accent, String title, JComponent body, JComponent buttons) {
        JPanel root = new JPanel(new BorderLayout(16, 12));
        root.setBackground(Theme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));
        if (iconName != null) {
            JComponent tile = new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(44, 44); }
                @Override protected void paintComponent(java.awt.Graphics g) {
                    java.awt.Graphics2D g2 = Theme.smooth(g);
                    g2.setColor(Theme.mix(accent, Color.WHITE, 0.88));
                    g2.fillOval(0, 0, 44, 44);
                    Icons.paint(g2, iconName, 11, 11, 22, accent, false);
                    g2.dispose();
                }
            };
            JPanel w = new JPanel(new BorderLayout());
            w.setOpaque(false);
            w.add(tile, BorderLayout.NORTH);
            root.add(w, BorderLayout.WEST);
        }
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        JLabel t = UIFactory.label(title, Theme.H3, Theme.TEXT);
        center.add(t, BorderLayout.NORTH);
        center.add(body, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        return root;
    }

    private static JPanel buttonRow(JComponent... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        for (JComponent b : buttons) p.add(b);
        return p;
    }

    private static void show(JDialog d, JPanel content, int width) {
        d.setContentPane(content);
        d.pack();
        d.setSize(Math.max(width, d.getWidth()), d.getHeight());
        d.pack();
        d.setLocationRelativeTo(d.getOwner());
        d.setVisible(true);
    }

    private static void message(Component parent, String title, String msg, String icon, Color accent) {
        JDialog d = base(parent, title);
        ModernButton ok = new ModernButton("OK");
        ok.addActionListener(e -> d.dispose());
        WrapLabel body = new WrapLabel(msg, Theme.BODY, Theme.TEXT_SECONDARY);
        JPanel content = shell(icon, accent, title, body, buttonRow(ok));
        JRootPane rp = d.getRootPane();
        rp.setDefaultButton(ok);
        show(d, content, 440);
    }

    public static void info(Component parent, String title, String msg) {
        message(parent, title, msg, "info", Theme.INFO);
    }

    public static void success(Component parent, String title, String msg) {
        message(parent, title, msg, "check", Theme.SUCCESS);
    }

    public static void warning(Component parent, String title, String msg) {
        message(parent, title, msg, "alert", Theme.WARNING);
    }

    /** Shows any exception; LifeLinkException messages are already user friendly. */
    public static void error(Component parent, Exception e) {
        String msg = e instanceof LifeLinkException ? e.getMessage()
                : "Something went wrong: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        String title = e instanceof LifeLinkException ? friendlyTitle(e) : "Unexpected error";
        message(parent, title, msg, "alert", Theme.PRIMARY);
        if (!(e instanceof LifeLinkException)) e.printStackTrace();
    }

    private static String friendlyTitle(Exception e) {
        String n = e.getClass().getSimpleName().replace("Exception", "");
        StringBuilder sb = new StringBuilder();
        for (char c : n.toCharArray()) {
            if (Character.isUpperCase(c) && sb.length() > 0) sb.append(' ');
            sb.append(c);
        }
        switch (n) {
            case "Validation": return "Please check the form";
            case "DataAccess": return "Database problem";
            case "Authentication": return "Sign-in failed";
            default: return sb.toString();
        }
    }

    public static boolean confirm(Component parent, String title, String msg, String confirmText, boolean danger) {
        JDialog d = base(parent, title);
        final boolean[] result = {false};
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        ModernButton ok = new ModernButton(confirmText, ModernButton.Variant.PRIMARY);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> { result[0] = true; d.dispose(); });
        JPanel content = shell(danger ? "alert" : "info", danger ? Theme.PRIMARY : Theme.INFO, title,
                new WrapLabel(msg, Theme.BODY, Theme.TEXT_SECONDARY), buttonRow(cancel, ok));
        d.getRootPane().setDefaultButton(ok);
        show(d, content, 460);
        return result[0];
    }

    /** Asks for one line of text. Returns null if cancelled. */
    public static String input(Component parent, String title, String msg, String placeholder) {
        JDialog d = base(parent, title);
        final String[] result = {null};
        ModernTextField field = new ModernTextField(placeholder);
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(new WrapLabel(msg, Theme.BODY, Theme.TEXT_SECONDARY), BorderLayout.NORTH);
        body.add(field, BorderLayout.CENTER);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        ModernButton ok = new ModernButton("OK");
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> { result[0] = field.getText(); d.dispose(); });
        d.getRootPane().setDefaultButton(ok);
        show(d, shell("edit", Theme.PRIMARY, title, body, buttonRow(cancel, ok)), 460);
        return result[0];
    }

    /**
     * A form dialog. The onSave callback returns true to close the dialog; exceptions are
     * shown and the dialog stays open so the user can correct the input.
     */
    public interface FormAction {
        boolean run() throws Exception;
    }

    public static JDialog form(Component parent, String title, String subtitle, JComponent form,
                               String saveText, FormAction onSave) {
        JDialog d = base(parent, title);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        ModernButton save = new ModernButton(saveText, ModernButton.Variant.PRIMARY, "check");
        cancel.addActionListener(e -> d.dispose());
        save.addActionListener(e -> {
            try {
                if (onSave.run()) d.dispose();
            } catch (Exception ex) {
                error(d.getContentPane(), ex);
            }
        });
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        if (subtitle != null) body.add(new WrapLabel(subtitle, Theme.SMALL, Theme.TEXT_MUTED), BorderLayout.NORTH);
        body.add(form, BorderLayout.CENTER);
        JPanel content = shell(null, Theme.PRIMARY, title, body, buttonRow(cancel, save));
        content.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        show(d, content, 560);
        return d;
    }

    /** Read-only scrollable text (receipts, report previews). */
    public static void text(Component parent, String title, String content, JComponent... extraButtons) {
        JDialog d = base(parent, title);
        javax.swing.JTextArea area = new javax.swing.JTextArea(content);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        area.setBackground(Theme.SURFACE_ALT);
        javax.swing.JScrollPane sp = ModernScrollBarUI.scroll(area);
        sp.setPreferredSize(new Dimension(620, 420));
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        ModernButton close = new ModernButton("Close", ModernButton.Variant.SECONDARY);
        close.addActionListener(e -> d.dispose());
        JComponent[] all = new JComponent[extraButtons.length + 1];
        System.arraycopy(extraButtons, 0, all, 0, extraButtons.length);
        all[extraButtons.length] = close;
        show(d, shell(null, Theme.PRIMARY, title, sp, buttonRow(all)), 680);
    }
}

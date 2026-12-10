package com.lifelink.ui.components;

import com.lifelink.ui.theme.Theme;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resolution-independent line icons drawn with Java2D (no image files needed).
 *
 * Each icon is described in a 24×24 grid with a tiny SVG-like path language:
 *   M x y (move)  L x y (line)  H x  V y  C x1 y1 x2 y2 x y (curve)  Z (close)
 *   O cx cy r (circle)  R x y w h r (rounded rect)  D cx cy r (filled dot)
 */
public final class Icons {

    private static final Map<String, String> PATHS = new HashMap<>();

    static {
        PATHS.put("home", "M3 11 L12 3.5 L21 11 M5.5 9.5 V20 H18.5 V9.5 M10 20 V14 H14 V20");
        PATHS.put("drop", "M12 3 C12 3 5 11 5 15.5 C5 19.4 8.1 22 12 22 C15.9 22 19 19.4 19 15.5 C19 11 12 3 12 3 Z");
        PATHS.put("search", "O 10.5 10.5 6.5 M15.5 15.5 L21 21");
        PATHS.put("user", "O 12 8 4 M4 21 C4 16.6 7.6 14 12 14 C16.4 14 20 16.6 20 21");
        PATHS.put("users", "O 9 8 3.5 M2.5 20 C2.5 16.2 5.4 14 9 14 C12.6 14 15.5 16.2 15.5 20 M16 4.6 C17.6 5 18.5 6.4 18.5 8 C18.5 9.6 17.6 11 16 11.4 M18 14.4 C20.2 15.1 21.5 17.2 21.5 20");
        PATHS.put("heart", "M12 20.5 C12 20.5 3 15 3 8.8 C3 5.7 5.4 3.5 8.2 3.5 C9.9 3.5 11.3 4.4 12 5.8 C12.7 4.4 14.1 3.5 15.8 3.5 C18.6 3.5 21 5.7 21 8.8 C21 15 12 20.5 12 20.5 Z");
        PATHS.put("alert", "M12 3.5 L21.5 20 H2.5 Z M12 9.5 V14 D 12 17 1.1");
        PATHS.put("chart", "M4 4 V20 H20 M8.5 16 V11 M12.5 16 V7 M16.5 16 V13");
        PATHS.put("box", "M3.5 8 H20.5 V19 C20.5 19.8 19.8 20.5 19 20.5 H5 C4.2 20.5 3.5 19.8 3.5 19 Z M3.5 8 L6 3.5 H18 L20.5 8 M10 12 H14");
        PATHS.put("file", "M6 2.5 H14 L19.5 8 V21.5 H6 Z M14 2.5 V8 H19.5 M9 13 H16.5 M9 17 H14");
        PATHS.put("logout", "M10 4 H5 V20 H10 M15 8 L19 12 L15 16 M19 12 H9");
        PATHS.put("calendar", "R 3.5 5 17 15.5 2.5 M3.5 10 H20.5 M8 3 V7 M16 3 V7");
        PATHS.put("hospital", "R 4 3.5 16 17.5 2 M12 7.5 V13.5 M9 10.5 H15 M10 21 V17 H14 V21");
        PATHS.put("bell", "M6 16.5 V11 C6 7.7 8.7 5 12 5 C15.3 5 18 7.7 18 11 V16.5 L19.5 18 H4.5 Z M10 20.5 C10.4 21.4 11.1 22 12 22 C12.9 22 13.6 21.4 14 20.5 M12 3 V5");
        PATHS.put("check", "M5 12.5 L10 17.5 L19 7");
        PATHS.put("plus", "M12 5 V19 M5 12 H19");
        PATHS.put("refresh", "M20 12 C20 16.4 16.4 20 12 20 C7.6 20 4 16.4 4 12 C4 7.6 7.6 4 12 4 C14.6 4 16.9 5.3 18.4 7.2 M19 3.5 V7.8 H14.7");
        PATHS.put("settings", "O 12 12 3 O 12 12 7.5 M12 2.5 V4.5 M12 19.5 V21.5 M2.5 12 H4.5 M19.5 12 H21.5 M5.3 5.3 L6.7 6.7 M17.3 17.3 L18.7 18.7 M5.3 18.7 L6.7 17.3 M17.3 6.7 L18.7 5.3");
        PATHS.put("shield", "M12 3 L20 6 V12 C20 16.5 16.6 20 12 21.5 C7.4 20 4 16.5 4 12 V6 Z M8.5 12 L11 14.5 L15.5 10");
        PATHS.put("list", "M9 6 H20 M9 12 H20 M9 18 H20 D 4.8 6 1.2 D 4.8 12 1.2 D 4.8 18 1.2");
        PATHS.put("history", "O 12 12 8.5 M12 7.5 V12 L15 14");
        PATHS.put("clock", "O 12 12 8.5 M12 7.5 V12 L15 14");
        PATHS.put("download", "M12 4 V15 M7 10 L12 15 L17 10 M4 19.5 H20");
        PATHS.put("edit", "M4 20 L4.6 16.2 L15.5 5.3 L18.7 8.5 L7.8 19.4 Z M13.5 7.3 L16.7 10.5");
        PATHS.put("trash", "M4 7 H20 M9.5 7 V4 H14.5 V7 M6.5 7 L7.5 21 H16.5 L17.5 7 M10 11 V17 M14 11 V17");
        PATHS.put("x", "M6 6 L18 18 M18 6 L6 18");
        PATHS.put("info", "O 12 12 9 M12 11 V16.5 D 12 7.8 1.1");
        PATHS.put("pin", "M12 21 C12 21 5 14.6 5 9.6 C5 5.7 8.1 3 12 3 C15.9 3 19 5.7 19 9.6 C19 14.6 12 21 12 21 Z O 12 9.6 2.5");
        PATHS.put("phone", "M5 4 H9 L10.5 8.5 L8.3 10 C9.3 12.2 11.8 14.7 14 15.7 L15.5 13.5 L20 15 V19 C20 19.6 19.6 20 19 20 C11.3 20 4 12.7 4 5 C4 4.4 4.4 4 5 4 Z");
        PATHS.put("mail", "R 3 5 18 14 2.5 M3.5 7 L12 13 L20.5 7");
        PATHS.put("arrow-right", "M5 12 H19 M13 6 L19 12 L13 18");
        PATHS.put("arrow-left", "M19 12 H5 M11 6 L5 12 L11 18");
        PATHS.put("filter", "M3.5 5 H20.5 L14 12.5 V19 L10 21 V12.5 Z");
        PATHS.put("lock", "R 5 11 14 10 2 M8 11 V7.5 C8 5.3 9.8 3.5 12 3.5 C14.2 3.5 16 5.3 16 7.5 V11");
        PATHS.put("eye", "M2.5 12 C4.5 7.5 8 5 12 5 C16 5 19.5 7.5 21.5 12 C19.5 16.5 16 19 12 19 C8 19 4.5 16.5 2.5 12 Z O 12 12 3");
        PATHS.put("leaf", "M5 19.5 C5 10.5 11 5 20 4 C19.5 13 14 19 5 19.5 Z M5 19.5 L13 11.5");
        PATHS.put("activity", "M3 12 H7 L9.5 6 L13.5 18 L16 12 H21");
        PATHS.put("menu", "M4 6 H20 M4 12 H20 M4 18 H20");
        PATHS.put("globe", "O 12 12 9 M3 12 H21 M12 3 C9.5 5.5 8.5 8.7 8.5 12 C8.5 15.3 9.5 18.5 12 21 M12 3 C14.5 5.5 15.5 8.7 15.5 12 C15.5 15.3 14.5 18.5 12 21");
        PATHS.put("truck", "M2.5 6 H14.5 V17 H2.5 Z M14.5 10 H18.5 L21.5 13.5 V17 H14.5 O 7 18 2 O 17.5 18 2");
        PATHS.put("link", "M10 14 C11.2 15.2 13.1 15.2 14.3 14 L18 10.3 C19.2 9.1 19.2 7.2 18 6 C16.8 4.8 14.9 4.8 13.7 6 L12.5 7.2 M14 10 C12.8 8.8 10.9 8.8 9.7 10 L6 13.7 C4.8 14.9 4.8 16.8 6 18 C7.2 19.2 9.1 19.2 10.3 18 L11.5 16.8");
    }

    private Icons() { }

    public static Icon get(String name, int size, Color color) {
        return new VectorIcon(name, size, color, false);
    }

    public static Icon filled(String name, int size, Color color) {
        return new VectorIcon(name, size, color, true);
    }

    /** Draws a named icon directly (used by custom-painted components). */
    public static void paint(Graphics2D g, String name, double x, double y, double size, Color color, boolean fill) {
        String spec = PATHS.get(name);
        if (spec == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        double s = size / 24.0;
        g2.scale(s, s);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Parsed p = parse(spec);
        if (fill) g2.fill(p.path);
        g2.draw(p.path);
        for (Ellipse2D dot : p.dots) g2.fill(dot);
        g2.dispose();
    }

    // ------------------------------------------------------------------ parser

    private static final class Parsed {
        final Path2D.Double path = new Path2D.Double();
        final List<Ellipse2D> dots = new ArrayList<>();
    }

    private static final Map<String, Parsed> CACHE = new HashMap<>();

    private static synchronized Parsed parse(String spec) {
        Parsed cached = CACHE.get(spec);
        if (cached != null) return cached;
        Parsed p = new Parsed();
        String[] t = spec.replaceAll("([MLHVCZODR])", " $1 ").trim().split("\\s+");
        double cx = 0, cy = 0;
        int i = 0;
        while (i < t.length) {
            String cmd = t[i++];
            switch (cmd) {
                case "M": cx = d(t[i++]); cy = d(t[i++]); p.path.moveTo(cx, cy); break;
                case "L": cx = d(t[i++]); cy = d(t[i++]); p.path.lineTo(cx, cy); break;
                case "H": cx = d(t[i++]); p.path.lineTo(cx, cy); break;
                case "V": cy = d(t[i++]); p.path.lineTo(cx, cy); break;
                case "C": {
                    double x1 = d(t[i++]), y1 = d(t[i++]), x2 = d(t[i++]), y2 = d(t[i++]);
                    cx = d(t[i++]); cy = d(t[i++]);
                    p.path.curveTo(x1, y1, x2, y2, cx, cy);
                    break;
                }
                case "Z": p.path.closePath(); break;
                case "O": {
                    double ox = d(t[i++]), oy = d(t[i++]), r = d(t[i++]);
                    p.path.append(new Ellipse2D.Double(ox - r, oy - r, 2 * r, 2 * r), false);
                    break;
                }
                case "R": {
                    double rx = d(t[i++]), ry = d(t[i++]), w = d(t[i++]), h = d(t[i++]), r = d(t[i++]);
                    p.path.append(new RoundRectangle2D.Double(rx, ry, w, h, 2 * r, 2 * r), false);
                    break;
                }
                case "D": {
                    double ox = d(t[i++]), oy = d(t[i++]), r = d(t[i++]);
                    p.dots.add(new Ellipse2D.Double(ox - r, oy - r, 2 * r, 2 * r));
                    break;
                }
                default:
                    break;   // ignore unknown tokens
            }
        }
        CACHE.put(spec, p);
        return p;
    }

    private static double d(String s) {
        return Double.parseDouble(s);
    }

    // ------------------------------------------------------------------ Icon implementation

    private static final class VectorIcon implements Icon {
        private final String name;
        private final int size;
        private final Color color;
        private final boolean fill;

        VectorIcon(String name, int size, Color color, boolean fill) {
            this.name = name;
            this.size = size;
            this.color = color == null ? Theme.TEXT : color;
            this.fill = fill;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Theme.smooth(g);
            paint(g2, name, x, y, size, color, fill);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }
}

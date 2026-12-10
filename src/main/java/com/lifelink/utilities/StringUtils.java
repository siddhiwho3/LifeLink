package com.lifelink.utilities;

/**
 * String handling helpers used for searching, validating and masking contact data.
 */
public final class StringUtils {

    private StringUtils() { }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    /** "  rahul   SHARMA " -> "Rahul Sharma" */
    public static String toTitleCase(String s) {
        if (isBlank(s)) return "";
        StringBuilder sb = new StringBuilder();
        for (String word : s.trim().toLowerCase().split("\\s+")) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }

    /** Keeps a leading '+' and digits only: "+91 98765-43210" -> "+919876543210" */
    public static String normalizePhone(String phone) {
        if (phone == null) return "";
        String trimmed = phone.trim();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (Character.isDigit(c) || (c == '+' && sb.length() == 0)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** "+919876543210" -> "+91******3210" */
    public static String maskPhone(String phone) {
        if (isBlank(phone)) return "—";
        String p = phone.trim();
        if (p.length() <= 6) return "****";
        int keepStart = p.startsWith("+") ? 3 : 2;
        StringBuilder sb = new StringBuilder(p.substring(0, keepStart));
        for (int i = keepStart; i < p.length() - 4; i++) sb.append('*');
        sb.append(p.substring(p.length() - 4));
        return sb.toString();
    }

    /** "rahul.sharma@mail.com" -> "ra***@mail.com" */
    public static String maskEmail(String email) {
        if (isBlank(email) || !email.contains("@")) return "—";
        int at = email.indexOf('@');
        String local = email.substring(0, at);
        String visible = local.length() <= 2 ? local.substring(0, 1) : local.substring(0, 2);
        return visible + "***" + email.substring(at);
    }

    /** "PT-2024-0091" -> "PT******91" */
    public static String maskMiddle(String s) {
        if (isBlank(s)) return "—";
        if (s.length() <= 4) return s.charAt(0) + "***";
        StringBuilder sb = new StringBuilder(s.substring(0, 2));
        for (int i = 2; i < s.length() - 2; i++) sb.append('*');
        sb.append(s.substring(s.length() - 2));
        return sb.toString();
    }

    /** Case-insensitive "contains" that tolerates nulls. */
    public static boolean containsIgnoreCase(String haystack, String needle) {
        if (haystack == null || needle == null) return false;
        return haystack.toLowerCase().contains(needle.trim().toLowerCase());
    }

    /** Escapes one value for a CSV cell (quotes, commas, new lines). */
    public static String csvEscape(String value) {
        if (value == null) return "";
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }

    public static String padRight(String s, int width) {
        if (s == null) s = "";
        if (s.length() >= width) return s.substring(0, Math.max(0, width - 1)) + " ";
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < width) sb.append(' ');
        return sb.toString();
    }

    public static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}

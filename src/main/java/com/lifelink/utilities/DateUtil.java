package com.lifelink.utilities;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/** Date conversion and formatting helpers. */
public final class DateUtil {

    public static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern(AppConfig.DATE_PATTERN);
    public static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern(AppConfig.DISPLAY_DATE_PATTERN);
    public static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    public static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private DateUtil() { }

    public static String format(LocalDate d) {
        return d == null ? "—" : d.format(DISPLAY);
    }

    public static String format(LocalDateTime dt) {
        return dt == null ? "—" : dt.format(DISPLAY_TIME);
    }

    public static String iso(LocalDate d) {
        return d == null ? "" : d.format(ISO);
    }

    public static LocalDate toLocalDate(Date d) {
        return d == null ? null : d.toLocalDate();
    }

    public static LocalDateTime toLocalDateTime(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }

    public static Date toSqlDate(LocalDate d) {
        return d == null ? null : Date.valueOf(d);
    }

    public static Timestamp toTimestamp(LocalDateTime dt) {
        return dt == null ? null : Timestamp.valueOf(dt);
    }

    public static LocalDate fromUtilDate(java.util.Date d) {
        return d == null ? null : d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static LocalDateTime fromUtilDateTime(java.util.Date d) {
        return d == null ? null : d.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public static java.util.Date toUtilDate(LocalDate d) {
        return java.util.Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static java.util.Date toUtilDate(LocalDateTime dt) {
        return java.util.Date.from(dt.atZone(ZoneId.systemDefault()).toInstant());
    }

    /** "in 3 days", "today", "2 days ago" */
    public static String relative(LocalDate d) {
        if (d == null) return "—";
        long days = ChronoUnit.DAYS.between(LocalDate.now(), d);
        if (days == 0) return "today";
        if (days == 1) return "tomorrow";
        if (days == -1) return "yesterday";
        return days > 0 ? "in " + days + " days" : (-days) + " days ago";
    }

    /** "5 min ago", "3 h ago", "2 d ago" */
    public static String timeAgo(LocalDateTime dt) {
        if (dt == null) return "";
        long minutes = ChronoUnit.MINUTES.between(dt, LocalDateTime.now());
        if (minutes < 1) return "just now";
        if (minutes < 60) return minutes + " min ago";
        long hours = minutes / 60;
        if (hours < 24) return hours + " h ago";
        return (hours / 24) + " d ago";
    }
}

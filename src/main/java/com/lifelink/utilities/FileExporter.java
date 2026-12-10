package com.lifelink.utilities;

import com.lifelink.model.Report;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * FILE HANDLING: writes reports and receipts using BufferedWriter
 * (buffered character stream over a FileOutputStream, UTF-8).
 */
public final class FileExporter {

    private FileExporter() { }

    public static File ensureDir(String dir) throws IOException {
        File d = new File(dir);
        if (!d.exists() && !d.mkdirs()) {
            throw new IOException("Could not create folder: " + d.getAbsolutePath());
        }
        return d;
    }

    private static BufferedWriter open(File file) throws IOException {
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create folder: " + parent);
        }
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8));
    }

    /** Exports a report as comma-separated values. */
    public static void exportCsv(Report report, File file) throws IOException {
        try (BufferedWriter w = open(file)) {
            writeCsvLine(w, report.getHeaders().toArray(new String[0]));
            for (String[] row : report.getRows()) {
                writeCsvLine(w, row);
            }
            if (!report.getSummary().isEmpty()) {
                w.newLine();
                for (Map.Entry<String, String> e : report.getSummary().entrySet()) {
                    writeCsvLine(w, new String[]{e.getKey(), e.getValue()});
                }
            }
        }
    }

    /** Exports a report as an aligned plain-text table. */
    public static void exportText(Report report, File file) throws IOException {
        try (BufferedWriter w = open(file)) {
            w.write(toText(report));
        }
    }

    /** Builds the plain-text version (also used for on-screen preview). */
    public static String toText(Report report) {
        List<String> headers = report.getHeaders();
        int cols = headers.size();
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++) widths[i] = headers.get(i).length() + 2;
        for (String[] row : report.getRows()) {
            for (int i = 0; i < cols && i < row.length; i++) {
                widths[i] = Math.min(40, Math.max(widths[i], row[i].length() + 2));
            }
        }
        int total = 0;
        for (int wv : widths) total += wv;

        StringBuilder sb = new StringBuilder();
        String rule = StringUtils.repeat('=', Math.max(60, total));
        sb.append(rule).append('\n');
        sb.append(AppConfig.APP_NAME).append(" — ").append(report.getTitle()).append('\n');
        sb.append("Period: ").append(DateUtil.format(report.getFrom())).append(" to ")
          .append(DateUtil.format(report.getTo())).append('\n');
        sb.append("Generated: ").append(DateUtil.format(report.getGeneratedAt())).append('\n');
        sb.append(rule).append('\n');
        for (int i = 0; i < cols; i++) sb.append(StringUtils.padRight(headers.get(i), widths[i]));
        sb.append('\n').append(StringUtils.repeat('-', Math.max(60, total))).append('\n');
        for (String[] row : report.getRows()) {
            for (int i = 0; i < cols; i++) {
                sb.append(StringUtils.padRight(i < row.length ? row[i] : "", widths[i]));
            }
            sb.append('\n');
        }
        if (report.getRows().isEmpty()) sb.append("(no records in this period)\n");
        if (!report.getSummary().isEmpty()) {
            sb.append('\n').append("SUMMARY").append('\n');
            for (Map.Entry<String, String> e : report.getSummary().entrySet()) {
                sb.append("  ").append(StringUtils.padRight(e.getKey(), 34)).append(e.getValue()).append('\n');
            }
        }
        sb.append(rule).append('\n');
        sb.append(AppConfig.SIMULATION_NOTICE).append('\n');
        return sb.toString();
    }

    /** Writes arbitrary text (e.g. a donation receipt). */
    public static void writeText(String content, File file) throws IOException {
        try (BufferedWriter w = open(file)) {
            w.write(content);
        }
    }

    public static void writeCsvLine(BufferedWriter w, String[] values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) w.write(',');
            w.write(StringUtils.csvEscape(values[i]));
        }
        w.newLine();
    }
}

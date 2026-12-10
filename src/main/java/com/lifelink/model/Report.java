package com.lifelink.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A tabular report produced by a ReportGenerator and exported to CSV / TXT. */
public class Report {

    private final String title;
    private final LocalDate from;
    private final LocalDate to;
    private final LocalDateTime generatedAt = LocalDateTime.now();
    private final List<String> headers = new ArrayList<>();
    private final List<String[]> rows = new ArrayList<>();
    private final Map<String, String> summary = new LinkedHashMap<>();

    public Report(String title, LocalDate from, LocalDate to, String... headers) {
        this.title = title;
        this.from = from;
        this.to = to;
        for (String h : headers) this.headers.add(h);
    }

    public void addRow(Object... values) {
        String[] row = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            row[i] = values[i] == null ? "" : String.valueOf(values[i]);
        }
        rows.add(row);
    }

    public void addSummary(String key, Object value) {
        summary.put(key, String.valueOf(value));
    }

    public String getTitle() { return title; }
    public LocalDate getFrom() { return from; }
    public LocalDate getTo() { return to; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public List<String> getHeaders() { return headers; }
    public List<String[]> getRows() { return rows; }
    public Map<String, String> getSummary() { return summary; }
}

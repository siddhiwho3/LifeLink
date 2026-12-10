package com.lifelink.ui.dashboard.shared;

import com.lifelink.controller.AdminController;
import com.lifelink.controller.ReportController;
import com.lifelink.enums.ReportType;
import com.lifelink.model.Admin;
import com.lifelink.model.Report;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.WrapLabel;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.DateUtil;
import com.lifelink.utilities.FileExporter;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;

/** Generates reports, previews them in a table and exports them as CSV or TXT. */
public class ReportsPanel extends BasePanel {

    private final ReportController controller = new ReportController();
    private final ModernComboBox<ReportType> type = new ModernComboBox<>(Arrays.asList(ReportType.values()), false, "");
    private final DateField from = new DateField(LocalDate.now().minusMonths(6).withDayOfMonth(1));
    private final DateField to = new DateField(LocalDate.now());
    private final JLabel description = UIFactory.label(" ", Theme.SMALL, Theme.TEXT_MUTED);
    private final JPanel preview = new JPanel(new BorderLayout());
    private final JPanel summary = new JPanel(new GridLayout(0, 1, 0, 4));
    private final ModernButton csv = new ModernButton("Export CSV", ModernButton.Variant.SECONDARY, "download");
    private final ModernButton txt = new ModernButton("Export TXT", ModernButton.Variant.SECONDARY, "file");
    private Report current;

    public ReportsPanel(DashboardShell shell) {
        super(shell);
        boolean isAdmin = shell.getUser() instanceof Admin;
        ModernButton gen = new ModernButton("Generate", ModernButton.Variant.PRIMARY, "chart");
        gen.addActionListener(e -> generate());
        csv.addActionListener(e -> export(true));
        txt.addActionListener(e -> export(false));
        csv.setEnabled(false);
        txt.setEnabled(false);
        type.addActionListener(e -> description.setText(controller.describe(type.getSelected())));
        description.setText(controller.describe(type.getSelected()));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        ModernButton backup = new ModernButton("Create database backup", ModernButton.Variant.SECONDARY, "shield");
        backup.addActionListener(e -> load(new AdminController()::backup, (File f) ->
                Dialogs.success(this, "Backup created", "All tables were exported to CSV in:\n" + f.getAbsolutePath()
                        + "\n\nPassword hashes are redacted in backups.")));
        top.add(isAdmin ? UIFactory.pageHeader("Reports", "Generate, preview and export reports.", backup)
                : UIFactory.pageHeader("Reports", "Reports for your blood bank."), BorderLayout.NORTH);

        RoundedPanel controls = new RoundedPanel(new BorderLayout(0, 8));
        controls.padding(16, 18, 16, 18);
        type.setPreferredSize(new java.awt.Dimension(260, 42));
        controls.add(UIFactory.wrapRow(10, UIFactory.labeled("Report", type), UIFactory.labeled("From", from),
                UIFactory.labeled("To", to), UIFactory.labeled(" ", gen), UIFactory.labeled(" ", csv),
                UIFactory.labeled(" ", txt)), BorderLayout.CENTER);
        controls.add(description, BorderLayout.SOUTH);
        top.add(controls, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        preview.setOpaque(false);
        preview.add(UIFactory.banner("info", "Choose a report and period, then click Generate. Exports are written to the '"
                + AppConfig.EXPORT_DIR + "' folder by default.", Theme.INFO, Theme.INFO_SOFT), BorderLayout.NORTH);
        summary.setOpaque(false);
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        center.add(preview, BorderLayout.CENTER);
        RoundedPanel side = new RoundedPanel(new BorderLayout(0, 8));
        side.setPreferredSize(new java.awt.Dimension(300, 200));
        side.add(UIFactory.sectionHeader("Summary", null, null), BorderLayout.NORTH);
        side.add(com.lifelink.ui.components.ModernScrollBarUI.scroll(summary), BorderLayout.CENTER);
        center.add(side, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
    }

    private void generate() {
        ReportType t = type.getSelected();
        LocalDate f = from.getDate(), to2 = to.getDate();
        load(() -> controller.generate(t, f, to2), this::show);
    }

    private void show(Report r) {
        current = r;
        GenericTableModel<String[]> m = new GenericTableModel<>();
        for (int i = 0; i < r.getHeaders().size(); i++) {
            final int col = i;
            m.column(r.getHeaders().get(i), row -> col < row.length ? row[col] : "");
        }
        StyledTable<String[]> table = new StyledTable<>(m);
        table.setRows(r.getRows());
        table.setEmptyMessage("No records in this period");
        preview.removeAll();
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UIFactory.label(r.getTitle(), Theme.TITLE, Theme.TEXT), BorderLayout.WEST);
        head.add(UIFactory.muted(r.getRows().size() + " rows · " + DateUtil.format(r.getFrom()) + " – " + DateUtil.format(r.getTo())),
                BorderLayout.EAST);
        head.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 2, 8, 2));
        preview.add(head, BorderLayout.NORTH);
        preview.add(table.inCard(), BorderLayout.CENTER);
        summary.removeAll();
        for (Map.Entry<String, String> e : r.getSummary().entrySet()) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.add(new WrapLabel(e.getKey(), Theme.SMALL, Theme.TEXT_SECONDARY), BorderLayout.CENTER);
            row.add(UIFactory.label(e.getValue(), Theme.SMALL_BOLD, Theme.TEXT), BorderLayout.EAST);
            summary.add(row);
        }
        csv.setEnabled(true);
        txt.setEnabled(true);
        revalidate();
        repaint();
    }

    private void export(boolean asCsv) {
        if (current == null) return;
        String name = current.getTitle().replaceAll("[^A-Za-z0-9]+", "_").replaceAll("_+$", "")
                + "_" + LocalDateTime.now().format(DateUtil.FILE_STAMP) + (asCsv ? ".csv" : ".txt");
        try {
            FileExporter.ensureDir(AppConfig.EXPORT_DIR);
        } catch (Exception ignored) {
            // chooser will still open
        }
        JFileChooser chooser = new JFileChooser(new File(AppConfig.EXPORT_DIR).getAbsoluteFile());
        chooser.setSelectedFile(new File(new File(AppConfig.EXPORT_DIR).getAbsoluteFile(), name));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File target = chooser.getSelectedFile();
        load(() -> controller.export(current, target, asCsv), (File f) ->
                Dialogs.success(this, "Report exported", "Saved to:\n" + f.getAbsolutePath()));
    }

    @Override
    public void refresh() {
        // reports are generated on demand
    }
}

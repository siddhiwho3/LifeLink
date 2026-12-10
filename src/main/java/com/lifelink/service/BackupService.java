package com.lifelink.service;

import com.lifelink.database.BackupDAO;
import com.lifelink.exception.DataAccessException;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.DateUtil;
import com.lifelink.utilities.FileExporter;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Exports every table to CSV files in backups/backup_YYYYMMDD_HHMMSS/
 * using BufferedWriter. Password hashes are redacted.
 */
public class BackupService {

    private final BackupDAO backupDAO = new BackupDAO();
    private final AuditService audit = new AuditService();

    public File createBackup() throws DataAccessException {
        File folder = new File(AppConfig.BACKUP_DIR, "backup_" + LocalDateTime.now().format(DateUtil.FILE_STAMP));
        try {
            FileExporter.ensureDir(folder.getPath());
            int totalRows = 0;
            for (String table : BackupDAO.TABLES) {
                List<String[]> rows = backupDAO.dumpTable(table);
                try (BufferedWriter w = new BufferedWriter(new FileWriter(new File(folder, table + ".csv")))) {
                    for (String[] row : rows) FileExporter.writeCsvLine(w, row);
                }
                totalRows += rows.size() - 1;
            }
            try (BufferedWriter w = new BufferedWriter(new FileWriter(new File(folder, "README.txt")))) {
                w.write("LIFE-LINK backup created " + DateUtil.format(LocalDateTime.now()));
                w.newLine();
                w.write(BackupDAO.TABLES.length + " tables, " + totalRows + " rows. Password hashes are redacted.");
                w.newLine();
            }
            audit.log("BACKUP", "DATABASE", null, folder.getName() + " (" + totalRows + " rows)");
            return folder;
        } catch (SQLException | IOException e) {
            throw new DataAccessException("Backup failed.", e);
        }
    }
}

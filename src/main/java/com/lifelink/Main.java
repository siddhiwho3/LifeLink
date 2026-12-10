package com.lifelink;

import com.lifelink.database.DBConnection;
import com.lifelink.service.BackgroundServices;
import com.lifelink.service.InventoryManager;
import com.lifelink.ui.MainFrame;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AsyncTask;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of LIFE-LINK.
 * 1. installs the design system, 2. opens the home page,
 * 3. checks the MySQL connection, 4. starts the background threads.
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("sun.java2d.uiScale.enabled", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // default look and feel is fine
            }
            Theme.install();
            MainFrame frame = new MainFrame();
            frame.setVisible(true);

            AsyncTask.run(DBConnection::testConnection, error -> {
                if (error == null) {
                    try {
                        InventoryManager.getInstance().refreshCache();
                    } catch (Exception ignored) {
                        // cache will refresh on first use
                    }
                    BackgroundServices.startAll();
                    frame.setDatabaseOnline(true);
                } else {
                    frame.setDatabaseOnline(false);
                    Dialogs.warning(frame, "Database not connected",
                            "LIFE-LINK could not connect to MySQL (" + DBConnection.getUrl() + ").\n\n"
                          + "Reason: " + error + "\n\n"
                          + "1. Start MySQL and run database/schema.sql then database/sample_data.sql\n"
                          + "2. Put your MySQL user/password in config/db.properties\n"
                          + "3. Make sure mysql-connector-j is on the classpath (lib folder)\n\n"
                          + "Then restart the application. See README.md for details.");
                }
            }, ex -> frame.setDatabaseOnline(false));
        });
    }
}

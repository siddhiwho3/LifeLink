package com.lifelink.ui.dialogs;

import com.lifelink.controller.DonationController;
import com.lifelink.model.Donation;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.utilities.AppConfig;

import javax.swing.JFileChooser;
import java.awt.Component;
import java.io.File;

/** Shows a donation receipt and lets the user save it as a text file. */
public final class ReceiptViewer {

    private ReceiptViewer() { }

    public static void show(Component parent, Donation d) {
        DonationController controller = new DonationController();
        String text;
        try {
            text = controller.receiptText(d);
        } catch (Exception e) {
            Dialogs.error(parent, e);
            return;
        }
        ModernButton save = new ModernButton("Save as .txt", ModernButton.Variant.PRIMARY, "download");
        save.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(new File(AppConfig.EXPORT_DIR).getAbsoluteFile());
            chooser.setSelectedFile(new File(AppConfig.EXPORT_DIR, d.getReceiptNo() + ".txt"));
            if (chooser.showSaveDialog(save) == JFileChooser.APPROVE_OPTION) {
                try {
                    File f = controller.saveReceipt(d, chooser.getSelectedFile());
                    Dialogs.success(save, "Receipt saved", "Saved to:\n" + f.getAbsolutePath());
                } catch (Exception ex) {
                    Dialogs.error(save, ex);
                }
            }
        });
        Dialogs.text(parent, "Donation receipt " + d.getReceiptNo(), text, save);
    }
}

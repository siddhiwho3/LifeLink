package com.lifelink.ui.dialogs;

import com.lifelink.controller.AdminController;
import com.lifelink.controller.DonationController;
import com.lifelink.controller.DonorController;
import com.lifelink.enums.AppointmentStatus;
import com.lifelink.enums.DonationStatus;
import com.lifelink.model.Admin;
import com.lifelink.model.Appointment;
import com.lifelink.model.BloodBank;
import com.lifelink.model.Donation;
import com.lifelink.model.Donor;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.DateUtil;
import com.lifelink.utilities.Session;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Records a completed or deferred donation, linked to inventory and (optionally) an appointment. */
public final class DonationFormDialog {

    private DonationFormDialog() { }

    public static void open(Component parent, Donor presetDonor, Appointment presetAppointment, Runnable onSaved) {
        DonationController donations = new DonationController();
        DonorController donors = new DonorController();
        boolean isAdmin = Session.getCurrentUser() instanceof Admin;

        List<BloodBank> banks = new ArrayList<>();
        List<Appointment> scheduled = new ArrayList<>();
        try {
            if (isAdmin) banks = new AdminController().banks(true);
            scheduled = donations.appointments(AppointmentStatus.SCHEDULED);
        } catch (Exception e) {
            Dialogs.error(parent, e);
            return;
        }
        final List<Appointment> allScheduled = scheduled;

        ModernTextField search = new ModernTextField("Donor ID (D-12), name, phone or e-mail");
        ModernButton find = new ModernButton("Find", ModernButton.Variant.SECONDARY, "search");
        ModernComboBox<Donor> donorBox = new ModernComboBox<>();
        donorBox.setLabeler(d -> "D-" + d.getDonorId() + " · " + d.getFullName() + " · " + d.getBloodGroup() + " · " + d.getCity());
        ModernComboBox<Appointment> apptBox = new ModernComboBox<>();
        apptBox.setLabeler(a -> DateUtil.format(a.getAppointmentTime()) + " · " + a.getBankName());
        ModernComboBox<BloodBank> bankBox = new ModernComboBox<>(banks, false, "");
        bankBox.setLabeler(BloodBank::getName);
        DateField date = new DateField(LocalDate.now());
        ModernComboBox<DonationStatus> outcome = new ModernComboBox<>(Arrays.asList(DonationStatus.COMPLETED, DonationStatus.DEFERRED), false, "");
        ModernTextField volume = new ModernTextField();
        volume.setText(String.valueOf(AppConfig.DEFAULT_DONATION_VOLUME_ML));
        ModernTextField shelf = new ModernTextField();
        shelf.setText(String.valueOf(AppConfig.DEFAULT_SHELF_LIFE_DAYS));
        ModernTextField location = new ModernTextField("e.g. Refrigerator 1");
        ModernTextField notes = new ModernTextField("Optional (e.g. reason for deferral, no diagnoses)");

        Runnable donorChanged = () -> {
            Donor d = donorBox.getSelected();
            List<Appointment> mine = new ArrayList<>();
            if (d != null) for (Appointment a : allScheduled) if (a.getDonorId() == d.getDonorId()) mine.add(a);
            apptBox.setItems(mine, true, mine.isEmpty() ? "No scheduled appointment (walk-in)" : "Walk-in (no appointment)");
            if (presetAppointment != null) apptBox.setSelectedItem(presetAppointment);
            else if (!mine.isEmpty()) apptBox.setSelectedIndex(1);
        };
        donorBox.addActionListener(e -> donorChanged.run());
        apptBox.addActionListener(e -> {
            Appointment a = apptBox.getSelected();
            if (a != null && isAdmin) {
                for (int i = 0; i < bankBox.getItemCount(); i++) {
                    if (bankBox.getItemAt(i).getBankId() == a.getBankId()) bankBox.setSelectedIndex(i);
                }
            }
        });
        outcome.addActionListener(e -> {
            boolean c = outcome.getSelected() == DonationStatus.COMPLETED;
            volume.setEnabled(c);
            shelf.setEnabled(c);
            location.setEnabled(c);
        });
        Runnable doFind = () -> {
            try {
                List<Donor> found = donors.findForDonation(search.getText());
                donorBox.setItems(found, false, "");
                if (found.isEmpty()) Dialogs.info(parent, "No donor found", "Try the donor ID shown on their dashboard (e.g. D-3).");
                donorChanged.run();
            } catch (Exception ex) {
                Dialogs.error(parent, ex);
            }
        };
        find.addActionListener(e -> doFind.run());
        search.addActionListener(e -> doFind.run());

        if (presetDonor != null) {
            donorBox.setItems(Collections.singletonList(presetDonor), false, "");
            search.setText("D-" + presetDonor.getDonorId());
            donorChanged.run();
        }

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.add(search, BorderLayout.CENTER);
        searchRow.add(find, BorderLayout.EAST);

        UIFactory.FormGrid form = new UIFactory.FormGrid(2);
        form.addWide("Find donor *", searchRow).addWide("Donor *", donorBox).addWide("Appointment", apptBox);
        if (isAdmin) form.addWide("Blood bank *", bankBox);
        form.add("Donation date *", date).add("Outcome *", outcome)
            .add("Volume collected (ml)", volume).add("Shelf life (days)", shelf)
            .add("Storage location", location).add("Notes", notes);

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setOpaque(false);
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(UIFactory.banner("info", "A completed donation automatically creates an AVAILABLE inventory unit linked "
                + "to this record and generates a receipt. Eligibility on the day is confirmed by the medical officer.",
                Theme.INFO, Theme.INFO_SOFT), BorderLayout.SOUTH);

        Dialogs.form(parent, "Record donation", null, wrap, "Record donation", () -> {
            BloodBank b = bankBox.getSelected();
            Appointment a = apptBox.getSelected();
            Integer bankId = isAdmin ? (a != null ? Integer.valueOf(a.getBankId()) : b == null ? null : b.getBankId()) : null;
            Donation saved = donations.record(donorBox.getSelected(), bankId, date.getDate(), volume.getText(),
                    outcome.getSelected(), notes.getText(), a, location.getText(), shelf.getText());
            if (onSaved != null) onSaved.run();
            if (saved.getStatus() == DonationStatus.COMPLETED) {
                ReceiptViewer.show(parent, saved);
            } else {
                Dialogs.info(parent, "Visit recorded", "The visit was recorded as " + saved.getStatus() + ".");
            }
            return true;
        });
    }
}

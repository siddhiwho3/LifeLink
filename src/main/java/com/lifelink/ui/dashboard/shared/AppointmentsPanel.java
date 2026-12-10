package com.lifelink.ui.dashboard.shared;

import com.lifelink.controller.DonationController;
import com.lifelink.controller.DonorController;
import com.lifelink.enums.AppointmentStatus;
import com.lifelink.model.Appointment;
import com.lifelink.model.Donor;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.dialogs.DonationFormDialog;
import com.lifelink.utilities.CollectionUtils;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.Arrays;
import java.util.List;

/** Donation appointments booked at the blood bank (admin: all banks). */
public class AppointmentsPanel extends BasePanel {

    private final DonationController controller = new DonationController();
    private final DonorController donors = new DonorController();
    private final ModernComboBox<AppointmentStatus> status =
            new ModernComboBox<>(Arrays.asList(AppointmentStatus.values()), true, "All statuses");
    private final StyledTable<Appointment> table;

    public AppointmentsPanel(DashboardShell shell) {
        super(shell);
        status.setSelectedItem(AppointmentStatus.SCHEDULED);
        table = new StyledTable<>(new GenericTableModel<Appointment>()
                .column("When", Appointment::getAppointmentTime, 170)
                .column("Donor", a -> a.getDonorName() + " (D-" + a.getDonorId() + ")", 200)
                .column("Group", Appointment::getBloodGroup, 70)
                .column("Blood Bank", Appointment::getBankName, 200)
                .column("Notes", Appointment::getNotes, 200)
                .column("Status", Appointment::getStatus));
        table.setEmptyMessage("No appointments");
        status.addActionListener(e -> refresh());

        add(UIFactory.pageHeader("Appointments", "Upcoming and past donation appointments.",
                UIFactory.labeled("Status", status)), BorderLayout.NORTH);

        ModernButton record = new ModernButton("Record donation", ModernButton.Variant.PRIMARY, "heart");
        record.addActionListener(e -> withSelection(a -> {
            if (a.getStatus() != AppointmentStatus.SCHEDULED) {
                Dialogs.info(this, "Not scheduled", "Only scheduled appointments can be completed.");
                return;
            }
            load(() -> donors.findForDonation("D-" + a.getDonorId()), (List<Donor> list) -> {
                Donor d = CollectionUtils.firstOrNull(list);
                DonationFormDialog.open(this, d, a, this::refresh);
            });
        }));
        ModernButton missed = new ModernButton("Mark missed", ModernButton.Variant.SECONDARY, "clock");
        missed.addActionListener(e -> withSelection(a -> act(() -> controller.setAppointmentStatus(a, AppointmentStatus.MISSED),
                "Appointment marked as missed")));
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.DANGER, "x");
        cancel.addActionListener(e -> withSelection(a -> {
            if (Dialogs.confirm(this, "Cancel appointment?", a.getDonorName() + " · " + a.getBankName(), "Cancel appointment", true)) {
                act(() -> controller.setAppointmentStatus(a, AppointmentStatus.CANCELLED), "Appointment cancelled");
            }
        }));

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        center.add(table.inCard(), BorderLayout.CENTER);
        center.add(UIFactory.row(8, record, missed, cancel), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private void withSelection(java.util.function.Consumer<Appointment> action) {
        Appointment a = table.getSelectedItem();
        if (a == null) Dialogs.info(this, "Select an appointment", "Select an appointment in the table first.");
        else action.accept(a);
    }

    @Override
    public void refresh() {
        load(() -> controller.appointments(status.getSelected()), table::setRows);
    }
}

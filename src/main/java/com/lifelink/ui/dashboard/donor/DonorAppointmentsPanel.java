package com.lifelink.ui.dashboard.donor;

import com.lifelink.controller.DonorController;
import com.lifelink.controller.PublicController;
import com.lifelink.enums.AppointmentStatus;
import com.lifelink.model.Appointment;
import com.lifelink.model.BloodBank;
import com.lifelink.service.AppointmentService;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.DateUtil;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.time.LocalDateTime;
import java.util.List;

/** Book, view and cancel donation appointments. */
public class DonorAppointmentsPanel extends BasePanel {

    private final DonorController controller = new DonorController();
    private final PublicController publicController = new PublicController();
    private final ModernComboBox<BloodBank> bank = new ModernComboBox<>();
    private final DateField when = new DateField(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0));
    private final ModernTextField notes = new ModernTextField("Optional note for the blood bank");
    private final StyledTable<Appointment> table;
    private Integer preselectBank;

    public DonorAppointmentsPanel(DashboardShell shell) {
        super(shell);
        bank.setLabeler(b -> b.getName() + " · " + b.getCity());
        table = new StyledTable<>(new GenericTableModel<Appointment>()
                .column("When", Appointment::getAppointmentTime, 180)
                .column("Blood Bank", Appointment::getBankName, 240)
                .column("Notes", Appointment::getNotes, 240)
                .column("Status", Appointment::getStatus));
        table.setEmptyMessage("No appointments yet");

        RoundedPanel book = new RoundedPanel(new BorderLayout(0, 10));
        book.add(UIFactory.sectionHeader("Book an appointment", "Blood banks accept donors between "
                + AppointmentService.OPEN_HOUR + ":00 and " + AppointmentService.CLOSE_HOUR + ":00", null), BorderLayout.NORTH);
        ModernButton bookBtn = new ModernButton("Book appointment", ModernButton.Variant.PRIMARY, "calendar");
        bookBtn.addActionListener(e -> act(() -> {
            Appointment a = controller.bookAppointment(bank.getSelected(), when.getDateTime(), notes.getText());
            notes.setText("");
            Dialogs.success(this, "Appointment booked", "See you on " + DateUtil.format(a.getAppointmentTime()) + " at "
                    + bank.getSelected().getName() + ".\n\nPlease eat well, stay hydrated and bring a photo ID. "
                    + "Medical staff will confirm your eligibility before donation.");
        }, null));
        book.add(new UIFactory.FormGrid(3).add("Blood bank", bank).add("Date & time", when).add("Notes", notes),
                BorderLayout.CENTER);
        book.add(UIFactory.row(0, bookBtn), BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Appointments", "Schedule your next donation."), BorderLayout.NORTH);
        top.add(book, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        ModernButton cancel = new ModernButton("Cancel selected", ModernButton.Variant.DANGER, "x");
        cancel.addActionListener(e -> {
            Appointment a = table.getSelectedItem();
            if (a == null) {
                Dialogs.info(this, "Select an appointment", "Select an appointment first.");
            } else if (a.getStatus() != AppointmentStatus.SCHEDULED) {
                Dialogs.info(this, "Cannot cancel", "Only scheduled appointments can be cancelled.");
            } else if (Dialogs.confirm(this, "Cancel appointment?", DateUtil.format(a.getAppointmentTime()) + " at " + a.getBankName(),
                    "Cancel appointment", true)) {
                act(() -> controller.cancelMyAppointment(a), "Appointment cancelled");
            }
        });
        JPanel c = new JPanel(new BorderLayout(0, 10));
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        c.add(UIFactory.label("My appointments", Theme.H3, Theme.TEXT), BorderLayout.NORTH);
        c.add(table.inCard(), BorderLayout.CENTER);
        c.add(UIFactory.row(0, cancel), BorderLayout.SOUTH);
        add(c, BorderLayout.CENTER);
    }

    @Override
    public void receive(Object argument) {
        if (argument instanceof BloodBank) {
            preselectBank = ((BloodBank) argument).getBankId();
            select();
        }
    }

    private void select() {
        if (preselectBank == null) return;
        for (int i = 0; i < bank.getItemCount(); i++) {
            if (bank.getItemAt(i) != null && bank.getItemAt(i).getBankId() == preselectBank) bank.setSelectedIndex(i);
        }
    }

    @Override
    public void refresh() {
        load(() -> publicController.banks(null), (List<BloodBank> banks) -> {
            if (bank.getItemCount() == 0) bank.setItems(banks, false, "");
            select();
        });
        load(controller::myAppointments, table::setRows);
    }
}

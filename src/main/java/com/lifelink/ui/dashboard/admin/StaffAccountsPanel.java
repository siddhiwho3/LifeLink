package com.lifelink.ui.dashboard.admin;

import com.lifelink.controller.AdminController;
import com.lifelink.model.BloodBank;
import com.lifelink.model.HospitalStaff;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernPasswordField;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/** Administrator management of blood bank staff accounts. */
public class StaffAccountsPanel extends BasePanel {

    private final AdminController controller = new AdminController();
    private final StyledTable<HospitalStaff> table;
    private List<BloodBank> banks = new ArrayList<>();

    public StaffAccountsPanel(DashboardShell shell) {
        super(shell);
        table = new StyledTable<>(new GenericTableModel<HospitalStaff>()
                .column("Name", HospitalStaff::getFullName, 180)
                .column("Username", HospitalStaff::getUsername)
                .column("Designation", HospitalStaff::getDesignation, 160)
                .column("Blood Bank", HospitalStaff::getBankName, 200)
                .column("E-mail", HospitalStaff::getEmail, 200)
                .column("Phone", HospitalStaff::getPhone)
                .column("Last login", HospitalStaff::getLastLogin)
                .column("Active", HospitalStaff::isActive));
        table.onDoubleClick(this::edit);

        ModernButton add = new ModernButton("Add staff account", ModernButton.Variant.PRIMARY, "plus");
        add.addActionListener(e -> edit(null));
        add(UIFactory.pageHeader("Staff Accounts", "Blood bank / hospital staff can manage only their own bank's data.", add),
                BorderLayout.NORTH);

        ModernButton editBtn = new ModernButton("Edit", ModernButton.Variant.SECONDARY, "edit");
        editBtn.addActionListener(e -> withSel(this::edit));
        ModernButton reset = new ModernButton("Reset password", ModernButton.Variant.SECONDARY, "lock");
        reset.addActionListener(e -> withSel(s -> {
            String pw = Dialogs.input(this, "Reset password for " + s.getUsername(),
                    "Enter a temporary password (8+ characters with letters and digits) and share it securely.", "New password");
            if (pw != null) act(() -> controller.resetStaffPassword(s, pw), "Password reset");
        }));
        ModernButton toggle = new ModernButton("Activate / deactivate", ModernButton.Variant.DANGER, "shield");
        toggle.addActionListener(e -> withSel(s -> act(() -> controller.setStaffActive(s, !s.isActive()),
                s.isActive() ? "Account deactivated" : "Account activated")));
        JPanel c = new JPanel(new BorderLayout(0, 10));
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        c.add(table.inCard(), BorderLayout.CENTER);
        c.add(UIFactory.row(8, editBtn, reset, toggle), BorderLayout.SOUTH);
        add(c, BorderLayout.CENTER);
    }

    private void withSel(java.util.function.Consumer<HospitalStaff> a) {
        HospitalStaff s = table.getSelectedItem();
        if (s == null) Dialogs.info(this, "Select an account", "Select a staff account first.");
        else a.accept(s);
    }

    private void edit(HospitalStaff existing) {
        boolean isNew = existing == null;
        ModernTextField name = new ModernTextField(), username = new ModernTextField(), email = new ModernTextField(),
                phone = new ModernTextField(), designation = new ModernTextField("e.g. Blood Bank Officer");
        ModernPasswordField pw = new ModernPasswordField("Initial password");
        ModernComboBox<BloodBank> bank = new ModernComboBox<>(banks, true, "Select…");
        bank.setLabeler(BloodBank::getName);
        if (!isNew) {
            name.setText(existing.getFullName());
            username.setText(existing.getUsername());
            username.setEditable(false);
            email.setText(existing.getEmail());
            phone.setText(existing.getPhone());
            designation.setText(existing.getDesignation());
            for (BloodBank b : banks) if (b.getBankId() == existing.getBankId()) bank.setSelectedItem(b);
        }
        UIFactory.FormGrid form = new UIFactory.FormGrid(2).add("Full name *", name).add("Username *", username)
                .add("E-mail *", email).add("Phone *", phone).add("Blood bank *", bank).add("Designation", designation);
        if (isNew) form.add("Initial password *", pw);
        Dialogs.form(this, isNew ? "Add staff account" : "Edit " + existing.getUsername(), null, form, "Save", () -> {
            if (isNew) {
                controller.createStaff(name.getText(), username.getText(), email.getText(), phone.getText(), pw.getValue(),
                        bank.getSelected(), designation.getText());
            } else {
                controller.updateStaff(existing, name.getText(), email.getText(), phone.getText(), bank.getSelected(),
                        designation.getText());
            }
            refresh();
            return true;
        });
    }

    @Override
    public void refresh() {
        load(() -> controller.banks(true), (List<BloodBank> b) -> banks = b);
        load(controller::staff, table::setRows);
    }
}

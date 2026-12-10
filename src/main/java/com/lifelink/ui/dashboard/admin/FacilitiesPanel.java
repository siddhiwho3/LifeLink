package com.lifelink.ui.dashboard.admin;

import com.lifelink.controller.AdminController;
import com.lifelink.model.BloodBank;
import com.lifelink.model.Hospital;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.SegmentedControl;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;

/** CRUD for hospitals and blood banks (administrators only). */
public class FacilitiesPanel extends BasePanel {

    private final AdminController controller = new AdminController();
    private final StyledTable<Hospital> hospitals;
    private final StyledTable<BloodBank> banks;
    private List<Hospital> hospitalList = new ArrayList<>();

    public FacilitiesPanel(DashboardShell shell) {
        super(shell);
        hospitals = new StyledTable<>(new GenericTableModel<Hospital>()
                .column("ID", Hospital::getHospitalId, 50)
                .column("Hospital", Hospital::getName, 240)
                .column("City", Hospital::getCity)
                .column("Address", Hospital::getAddress, 240)
                .column("Phone", Hospital::getPhone)
                .column("E-mail", Hospital::getEmail, 200));
        banks = new StyledTable<>(new GenericTableModel<BloodBank>()
                .column("ID", BloodBank::getBankId, 50)
                .column("Blood Bank", BloodBank::getName, 230)
                .column("Hospital", BloodBank::getHospitalName, 200)
                .column("City", BloodBank::getCity)
                .column("Phone", BloodBank::getPhone)
                .column("Licence", BloodBank::getLicenseNo)
                .column("Active", BloodBank::isActive));
        hospitals.onDoubleClick(this::editHospital);
        banks.onDoubleClick(this::editBank);

        SegmentedControl seg = new SegmentedControl("Blood banks", "Hospitals");
        CardLayout cl = new CardLayout();
        JPanel cards = new JPanel(cl);
        cards.setOpaque(false);

        ModernButton addBank = new ModernButton("Add blood bank", ModernButton.Variant.PRIMARY, "plus");
        addBank.addActionListener(e -> editBank(null));
        ModernButton editB = new ModernButton("Edit selected", ModernButton.Variant.SECONDARY, "edit");
        editB.addActionListener(e -> {
            if (banks.getSelectedItem() != null) editBank(banks.getSelectedItem());
        });
        JPanel bankPage = new JPanel(new BorderLayout(0, 10));
        bankPage.setOpaque(false);
        bankPage.add(banks.inCard(), BorderLayout.CENTER);
        bankPage.add(UIFactory.row(8, addBank, editB), BorderLayout.SOUTH);

        ModernButton addH = new ModernButton("Add hospital", ModernButton.Variant.PRIMARY, "plus");
        addH.addActionListener(e -> editHospital(null));
        ModernButton editH = new ModernButton("Edit selected", ModernButton.Variant.SECONDARY, "edit");
        editH.addActionListener(e -> {
            if (hospitals.getSelectedItem() != null) editHospital(hospitals.getSelectedItem());
        });
        ModernButton delH = new ModernButton("Delete selected", ModernButton.Variant.DANGER, "trash");
        delH.addActionListener(e -> {
            Hospital h = hospitals.getSelectedItem();
            if (h != null && Dialogs.confirm(this, "Delete " + h.getName() + "?",
                    "Linked blood banks and requests keep their data but lose the hospital link.", "Delete", true)) {
                act(() -> controller.deleteHospital(h), "Hospital deleted");
            }
        });
        JPanel hospPage = new JPanel(new BorderLayout(0, 10));
        hospPage.setOpaque(false);
        hospPage.add(hospitals.inCard(), BorderLayout.CENTER);
        hospPage.add(UIFactory.row(8, addH, editH, delH), BorderLayout.SOUTH);

        cards.add(bankPage, "0");
        cards.add(hospPage, "1");
        seg.onChange(i -> cl.show(cards, String.valueOf(i)));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Hospitals & Blood Banks", "Participating facilities (simulated for this project)."),
                BorderLayout.NORTH);
        top.add(UIFactory.row(0, seg), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        JPanel c = new JPanel(new BorderLayout());
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        c.add(cards);
        add(c, BorderLayout.CENTER);
    }

    private void editHospital(Hospital existing) {
        Hospital h = existing == null ? new Hospital() : existing;
        ModernTextField name = new ModernTextField(), address = new ModernTextField(), city = new ModernTextField(),
                phone = new ModernTextField(), email = new ModernTextField("optional");
        if (existing != null) {
            name.setText(h.getName());
            address.setText(h.getAddress());
            city.setText(h.getCity());
            phone.setText(h.getPhone());
            email.setText(h.getEmail() == null ? "" : h.getEmail());
        }
        Dialogs.form(this, existing == null ? "Add hospital" : "Edit hospital", null,
                new UIFactory.FormGrid(2).addWide("Name *", name).addWide("Address *", address)
                        .add("City *", city).add("Phone *", phone).addWide("E-mail", email),
                "Save", () -> {
                    controller.saveHospital(h, name.getText(), address.getText(), city.getText(), phone.getText(), email.getText());
                    refresh();
                    return true;
                });
    }

    private void editBank(BloodBank existing) {
        BloodBank b = existing == null ? new BloodBank() : existing;
        ModernTextField name = new ModernTextField(), address = new ModernTextField(), city = new ModernTextField(),
                phone = new ModernTextField(), email = new ModernTextField("optional"), licence = new ModernTextField("e.g. MH/BB/2024/017");
        ModernComboBox<Hospital> hospital = new ModernComboBox<>(hospitalList, true, "Independent (no hospital)");
        JCheckBox active = UIFactory.checkBox("Active (visible to the public and donors)");
        active.setSelected(true);
        if (existing != null) {
            name.setText(b.getName());
            address.setText(b.getAddress());
            city.setText(b.getCity());
            phone.setText(b.getPhone());
            email.setText(b.getEmail() == null ? "" : b.getEmail());
            licence.setText(b.getLicenseNo());
            active.setSelected(b.isActive());
            for (Hospital h : hospitalList) if (b.getHospitalId() != null && h.getHospitalId() == b.getHospitalId()) hospital.setSelectedItem(h);
        }
        Dialogs.form(this, existing == null ? "Add blood bank" : "Edit blood bank", null,
                new UIFactory.FormGrid(2).addWide("Name *", name).addWide("Hospital", hospital).addWide("Address *", address)
                        .add("City *", city).add("Phone *", phone).add("E-mail", email).add("Licence number *", licence)
                        .addWide(null, active),
                "Save", () -> {
                    controller.saveBank(b, name.getText(), hospital.getSelected(), address.getText(), city.getText(),
                            phone.getText(), email.getText(), licence.getText(), active.isSelected());
                    refresh();
                    return true;
                });
    }

    @Override
    public void refresh() {
        load(controller::hospitals, (List<Hospital> list) -> {
            hospitalList = list;
            hospitals.setRows(list);
        });
        load(() -> controller.banks(false), banks::setRows);
    }
}

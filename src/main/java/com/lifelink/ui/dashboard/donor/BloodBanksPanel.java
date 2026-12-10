package com.lifelink.ui.dashboard.donor;

import com.lifelink.controller.PublicController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.model.BloodBank;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;

import javax.swing.JPanel;
import java.awt.BorderLayout;

/** Participating blood banks near the donor, with current stock and contact details. */
public class BloodBanksPanel extends BasePanel {

    private final PublicController controller = new PublicController();
    private final ModernTextField city = new ModernTextField("Search by city or name");
    private final StyledTable<BloodBank> table;

    public BloodBanksPanel(DashboardShell shell) {
        super(shell);
        GenericTableModel<BloodBank> m = new GenericTableModel<BloodBank>()
                .column("Blood Bank", BloodBank::getName, 220)
                .column("City", BloodBank::getCity)
                .column("Address", BloodBank::getAddress, 200)
                .column("Phone", BloodBank::getPhone);
        for (BloodGroup g : new BloodGroup[]{BloodGroup.A_POS, BloodGroup.B_POS, BloodGroup.O_POS, BloodGroup.O_NEG, BloodGroup.AB_POS}) {
            m.column(g.getLabel(), b -> b.getStock().getOrDefault(g, 0), 50);
        }
        m.column("Total units", BloodBank::getTotalStock);
        table = new StyledTable<>(m);
        table.onDoubleClick(b -> shell.open(Feature.MY_APPOINTMENTS, b));

        ModernButton search = new ModernButton("Search", ModernButton.Variant.SECONDARY, "search");
        search.addActionListener(e -> refresh());
        city.addActionListener(e -> refresh());
        city.setPreferredSize(new java.awt.Dimension(280, 42));
        ModernButton book = new ModernButton("Book at selected bank", ModernButton.Variant.PRIMARY, "calendar");
        book.addActionListener(e -> {
            BloodBank b = table.getSelectedItem();
            if (b == null) Dialogs.info(this, "Select a blood bank", "Select a blood bank first.");
            else shell.open(Feature.MY_APPOINTMENTS, b);
        });
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Blood Banks", "Participating blood banks (simulated) and their live stock.", book),
                BorderLayout.NORTH);
        top.add(UIFactory.wrapRow(10, city, search), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        JPanel c = new JPanel(new BorderLayout());
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        c.add(table.inCard());
        add(c, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        String c = city.getText();
        load(() -> controller.banks(c), table::setRows);
    }
}

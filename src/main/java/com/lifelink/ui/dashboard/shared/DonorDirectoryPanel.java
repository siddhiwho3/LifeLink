package com.lifelink.ui.dashboard.shared;

import com.lifelink.controller.DonorController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.model.Donor;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.Arrays;

/**
 * Donor availability: only donors who are AVAILABLE and have CONSENTED to be contacted
 * are listed. Filter by the recipient's blood group to see preliminarily compatible donors.
 */
public class DonorDirectoryPanel extends BasePanel {

    private final DonorController controller = new DonorController();
    private final ModernComboBox<BloodGroup> recipient = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "Any blood group");
    private final ModernTextField city = new ModernTextField("City (optional)");
    private final StyledTable<Donor> table;

    public DonorDirectoryPanel(DashboardShell shell) {
        super(shell);
        table = new StyledTable<>(new GenericTableModel<Donor>()
                .column("Donor", d -> d.getFullName() + " (D-" + d.getDonorId() + ")", 210)
                .column("Group", Donor::getBloodGroup, 70)
                .column("City", Donor::getCity)
                .column("Phone", Donor::getPhone)
                .column("E-mail", Donor::getEmail, 200)
                .column("Last donation", Donor::getLastDonationDate)
                .column("Reminder date", Donor::getNextReminderDate)
                .column("Donations", Donor::getTotalDonations, 80));
        table.setEmptyMessage("No available donors match these filters");

        ModernButton search = new ModernButton("Search", ModernButton.Variant.PRIMARY, "search");
        search.addActionListener(e -> refresh());
        city.addActionListener(e -> refresh());
        recipient.addActionListener(e -> refresh());

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Available Donors", "Donors who volunteered to be contacted about urgent needs."),
                BorderLayout.NORTH);
        top.add(UIFactory.wrapRow(10, UIFactory.labeled("Recipient blood group", recipient),
                UIFactory.labeled("City", city), UIFactory.labeled(" ", search)), BorderLayout.CENTER);
        top.add(UIFactory.banner("lock", "Contact details are shown only because these donors gave consent. Use them "
                + "solely to coordinate donations. Donors must still be screened by medical staff; compatibility shown "
                + "is preliminary.", Theme.INFO, Theme.INFO_SOFT), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        JPanel c = new JPanel(new BorderLayout());
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        c.add(table.inCard());
        add(c, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        load(() -> controller.contactableDonors(recipient.getSelected(), city.getText()), table::setRows);
    }
}

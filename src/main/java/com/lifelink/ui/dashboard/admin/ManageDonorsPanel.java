package com.lifelink.ui.dashboard.admin;

import com.lifelink.controller.DonorController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.model.DonationHistoryEntry;
import com.lifelink.model.Donor;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.utilities.DateUtil;
import com.lifelink.utilities.StringUtils;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.Arrays;
import java.util.List;

/**
 * Administrator donor management. Uses the OVERLOADED search methods:
 * search(String keyword) and search(BloodGroup, String city).
 * Contact details are masked in the list and shown only in the detail view.
 */
public class ManageDonorsPanel extends BasePanel {

    private final DonorController controller = new DonorController();
    private final ModernTextField keyword = new ModernTextField("Name, D-ID, city, e-mail or phone");
    private final ModernComboBox<BloodGroup> group = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "Any group");
    private final ModernTextField city = new ModernTextField("City");
    private final StyledTable<Donor> table;

    public ManageDonorsPanel(DashboardShell shell) {
        super(shell);
        table = new StyledTable<>(new GenericTableModel<Donor>()
                .column("ID", d -> "D-" + d.getDonorId(), 60)
                .column("Name", Donor::getFullName, 180)
                .column("Group", Donor::getBloodGroup, 70)
                .column("Age", Donor::getAge, 50)
                .column("Gender", Donor::getGender)
                .column("City", Donor::getCity)
                .column("Phone", d -> StringUtils.maskPhone(d.getPhone()))
                .column("E-mail", d -> StringUtils.maskEmail(d.getEmail()), 170)
                .column("Donations", Donor::getTotalDonations, 80)
                .column("Available", Donor::isAvailable, 90)
                .column("Active", Donor::isActive, 80));
        table.onDoubleClick(this::details);

        ModernButton byKeyword = new ModernButton("Search", ModernButton.Variant.PRIMARY, "search");
        byKeyword.addActionListener(e -> searchKeyword());
        keyword.addActionListener(e -> searchKeyword());
        keyword.setPreferredSize(new java.awt.Dimension(280, 42));
        ModernButton byGroup = new ModernButton("Search by group & city", ModernButton.Variant.SECONDARY, "filter");
        byGroup.addActionListener(e -> {
            if (group.getSelected() == null) {
                Dialogs.info(this, "Choose a blood group", "Select a blood group to use this search.");
                return;
            }
            load(() -> controller.search(group.getSelected(), city.getText()), table::setRows);
        });

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Manage Donors", "Search donors, view their history and activate or deactivate accounts."),
                BorderLayout.NORTH);
        top.add(UIFactory.wrapRow(10, keyword, byKeyword, UIFactory.muted("   or   "), group, city, byGroup), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        ModernButton view = new ModernButton("View details", ModernButton.Variant.SECONDARY, "eye");
        view.addActionListener(e -> withSelection(this::details));
        ModernButton toggle = new ModernButton("Activate / deactivate", ModernButton.Variant.DANGER, "shield");
        toggle.addActionListener(e -> withSelection(d -> {
            boolean activate = !d.isActive();
            if (Dialogs.confirm(this, (activate ? "Activate " : "Deactivate ") + d.getFullName() + "?",
                    activate ? "The donor will be able to log in again."
                             : "The donor will not be able to log in. Donation records are kept.",
                    activate ? "Activate" : "Deactivate", !activate)) {
                act(() -> controller.setAccountActive(d, activate), "Account " + (activate ? "activated" : "deactivated"));
            }
        }));
        JPanel c = new JPanel(new BorderLayout(0, 10));
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        c.add(table.inCard(), BorderLayout.CENTER);
        c.add(UIFactory.row(8, view, toggle), BorderLayout.SOUTH);
        add(c, BorderLayout.CENTER);
    }

    private void searchKeyword() {
        String k = keyword.getText();
        load(() -> controller.search(k), table::setRows);
    }

    private void withSelection(java.util.function.Consumer<Donor> a) {
        Donor d = table.getSelectedItem();
        if (d == null) Dialogs.info(this, "Select a donor", "Select a donor first.");
        else a.accept(d);
    }

    private void details(Donor d) {
        load(() -> controller.historyOf(d), (List<DonationHistoryEntry> hist) -> {
            StringBuilder sb = new StringBuilder();
            sb.append("DONOR D-").append(d.getDonorId()).append("  ·  ").append(d.getFullName()).append("\n\n");
            sb.append(StringUtils.padRight("Blood group:", 22)).append(d.getBloodGroup()).append('\n');
            sb.append(StringUtils.padRight("Age / gender:", 22)).append(d.getAge()).append(" / ").append(d.getGender()).append('\n');
            sb.append(StringUtils.padRight("Phone:", 22)).append(d.getPhone()).append('\n');
            sb.append(StringUtils.padRight("E-mail:", 22)).append(d.getEmail()).append('\n');
            sb.append(StringUtils.padRight("Address:", 22)).append(d.getAddress()).append(", ").append(d.getCity()).append('\n');
            sb.append(StringUtils.padRight("Last donation:", 22)).append(DateUtil.format(d.getLastDonationDate())).append('\n');
            sb.append(StringUtils.padRight("Total donations:", 22)).append(d.getTotalDonations()).append('\n');
            sb.append(StringUtils.padRight("Available / consent:", 22)).append(d.isAvailable() ? "Yes" : "No").append(" / ")
              .append(d.isContactConsent() ? "Yes" : "No").append('\n');
            sb.append(StringUtils.padRight("Screening status:", 22)).append(d.getEligibilityStatus())
              .append(" (").append(DateUtil.format(d.getScreenedOn())).append(")\n");
            sb.append(StringUtils.padRight("Account:", 22)).append(d.isActive() ? "Active" : "Deactivated")
              .append(" · last login ").append(DateUtil.format(d.getLastLogin())).append("\n\nACTIVITY\n");
            for (DonationHistoryEntry e : hist) {
                sb.append("  ").append(DateUtil.format(e.getEventTime())).append("  ")
                  .append(StringUtils.padRight(e.getEventType(), 24)).append(e.getDescription()).append('\n');
            }
            Dialogs.text(this, "Donor details", sb.toString());
        });
    }

    @Override
    public void refresh() {
        searchKeyword();
    }
}

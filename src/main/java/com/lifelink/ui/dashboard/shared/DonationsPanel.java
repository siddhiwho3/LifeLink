package com.lifelink.ui.dashboard.shared;

import com.lifelink.controller.DonationController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.DonationStatus;
import com.lifelink.model.Donation;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.StatCard;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.dialogs.DonationFormDialog;
import com.lifelink.ui.dialogs.ReceiptViewer;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.CollectionUtils;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Donation records: record new donations, filter history, view receipts. */
public class DonationsPanel extends BasePanel {

    private final DonationController controller = new DonationController();
    private final DateField from = new DateField(LocalDate.now().minusMonths(6));
    private final DateField to = new DateField(LocalDate.now());
    private final ModernComboBox<BloodGroup> group = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "All groups");
    private final StatCard total = new StatCard("Donations in period", "heart", Theme.PRIMARY);
    private final StatCard volume = new StatCard("Volume collected", "drop", Theme.PRIMARY_DARK);
    private final StatCard donors = new StatCard("Unique donors", "users", Theme.INFO);
    private final StatCard deferred = new StatCard("Deferred visits", "clock", Theme.WARNING);
    private final StyledTable<Donation> table;

    public DonationsPanel(DashboardShell shell) {
        super(shell);
        table = new StyledTable<>(new GenericTableModel<Donation>()
                .column("Receipt", Donation::getReceiptNo, 140)
                .column("Date", Donation::getDonationDate)
                .column("Donor", d -> d.getDonorName() + " (D-" + d.getDonorId() + ")", 190)
                .column("Group", Donation::getBloodGroup, 70)
                .column("Blood Bank", Donation::getBankName, 190)
                .column("Volume", d -> d.getVolumeMl() + " ml", 80)
                .column("Inventory unit", Donation::getUnitCode)
                .column("Status", Donation::getStatus));
        table.onDoubleClick(this::receipt);

        ModernButton record = new ModernButton("Record donation", ModernButton.Variant.PRIMARY, "plus");
        record.addActionListener(e -> DonationFormDialog.open(this, null, null, this::refresh));
        ModernButton apply = new ModernButton("Apply", ModernButton.Variant.SECONDARY, "filter");
        apply.addActionListener(e -> refresh());

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Donations", "Every recorded donation is linked to an inventory unit and a receipt.", record),
                BorderLayout.NORTH);
        JPanel cards = new JPanel(new ResponsiveGridLayout(210, 4, 14, 14));
        cards.setOpaque(false);
        cards.add(total);
        cards.add(volume);
        cards.add(donors);
        cards.add(deferred);
        top.add(cards, BorderLayout.CENTER);
        top.add(UIFactory.wrapRow(10, UIFactory.labeled("From", from), UIFactory.labeled("To", to),
                UIFactory.labeled("Blood group", group), UIFactory.labeled(" ", apply)), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        ModernButton view = new ModernButton("View receipt", ModernButton.Variant.SECONDARY, "file");
        view.addActionListener(e -> {
            Donation d = table.getSelectedItem();
            if (d == null) Dialogs.info(this, "Select a donation", "Select a donation in the table first.");
            else receipt(d);
        });
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        center.add(table.inCard(), BorderLayout.CENTER);
        center.add(UIFactory.row(8, view), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private void receipt(Donation d) {
        if (d.getStatus() != DonationStatus.COMPLETED) {
            Dialogs.info(this, "No receipt", "Receipts are issued for completed donations only.");
            return;
        }
        ReceiptViewer.show(this, d);
    }

    @Override
    public void refresh() {
        load(() -> controller.list(from.getDate(), to.getDate(), group.getSelected()), (List<Donation> list) -> {
            table.setRows(list);
            List<Donation> done = CollectionUtils.filter(list, d -> d.getStatus() == DonationStatus.COMPLETED);
            int ml = 0;
            Set<Integer> unique = new HashSet<>();      // HashSet keeps each donor once
            for (Donation d : done) {
                ml += d.getVolumeMl();
                unique.add(d.getDonorId());
            }
            total.setValue(done.size());
            total.setHint("completed");
            volume.setValue(String.format("%.1f L", ml / 1000.0));
            donors.setValue(unique.size());
            deferred.setValue(list.size() - done.size());
        });
    }
}

package com.lifelink.ui.dashboard.donor;

import com.lifelink.controller.DonationController;
import com.lifelink.controller.DonorController;
import com.lifelink.enums.DonationStatus;
import com.lifelink.model.Donation;
import com.lifelink.model.DonationHistoryEntry;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.SegmentedControl;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.dialogs.ReceiptViewer;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;

/** The donor's donations (with receipts) and full activity timeline. */
public class DonationHistoryPanel extends BasePanel {

    private final DonationController donations = new DonationController();
    private final DonorController donor = new DonorController();
    private final StyledTable<Donation> donationTable;
    private final StyledTable<DonationHistoryEntry> timeline;

    public DonationHistoryPanel(DashboardShell shell) {
        super(shell);
        donationTable = new StyledTable<>(new GenericTableModel<Donation>()
                .column("Receipt", Donation::getReceiptNo, 150)
                .column("Date", Donation::getDonationDate)
                .column("Blood Bank", Donation::getBankName, 220)
                .column("Volume", d -> d.getVolumeMl() + " ml")
                .column("Status", Donation::getStatus));
        donationTable.setEmptyMessage("No donations recorded yet — book your first appointment!");
        donationTable.onDoubleClick(this::receipt);
        timeline = new StyledTable<>(new GenericTableModel<DonationHistoryEntry>()
                .column("When", DonationHistoryEntry::getEventTime, 170)
                .column("Event", e -> e.getEventType().replace('_', ' '), 200)
                .column("Details", DonationHistoryEntry::getDescription, 480));

        SegmentedControl seg = new SegmentedControl("Donations & receipts", "Activity timeline");
        CardLayout cl = new CardLayout();
        JPanel cards = new JPanel(cl);
        cards.setOpaque(false);

        JPanel d = new JPanel(new BorderLayout(0, 10));
        d.setOpaque(false);
        d.add(donationTable.inCard(), BorderLayout.CENTER);
        ModernButton view = new ModernButton("View / download receipt", ModernButton.Variant.PRIMARY, "download");
        view.addActionListener(e -> {
            Donation x = donationTable.getSelectedItem();
            if (x == null) Dialogs.info(this, "Select a donation", "Select a donation first.");
            else receipt(x);
        });
        d.add(UIFactory.row(0, view), BorderLayout.SOUTH);
        cards.add(d, "0");
        JComponent t = timeline.inCard();
        cards.add(t, "1");
        seg.onChange(i -> cl.show(cards, String.valueOf(i)));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Donation History", "Every donation you have made, with downloadable receipts."), BorderLayout.NORTH);
        top.add(UIFactory.row(0, seg), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        JPanel c = new JPanel(new BorderLayout());
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        c.add(cards);
        add(c, BorderLayout.CENTER);
    }

    private void receipt(Donation d) {
        if (d.getStatus() != DonationStatus.COMPLETED) {
            Dialogs.info(this, "No receipt", "Receipts are issued for completed donations.");
            return;
        }
        ReceiptViewer.show(this, d);
    }

    @Override
    public void refresh() {
        load(donations::myDonations, donationTable::setRows);
        load(donor::myHistory, timeline::setRows);
    }
}

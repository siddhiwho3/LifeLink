package com.lifelink.ui.dashboard.donor;

import com.lifelink.controller.RequestController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Feature;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.model.BloodRequest;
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
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.CollectionUtils;
import com.lifelink.utilities.StringUtils;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * "Donation requests": active emergency requests whose blood group the donor's blood can
 * preliminarily help (uses BloodGroup.canDonateTo). Searchable by city and urgency.
 */
public class DonationRequestsPanel extends BasePanel {

    private final RequestController controller = new RequestController();
    private final ModernTextField city = new ModernTextField("Filter by city");
    private final ModernComboBox<UrgencyLevel> urgency = new ModernComboBox<>(Arrays.asList(UrgencyLevel.values()), true, "Any urgency");
    private final JLabel info = UIFactory.label(" ", Theme.BODY, Theme.TEXT_SECONDARY);
    private final StyledTable<BloodRequest> table;
    private List<BloodRequest> matching = new ArrayList<>();

    public DonationRequestsPanel(DashboardShell shell) {
        super(shell);
        table = new StyledTable<>(new GenericTableModel<BloodRequest>()
                .column("Urgency", BloodRequest::getUrgency, 90)
                .column("Request", BloodRequest::getRequestCode, 110)
                .column("Needs", BloodRequest::getBloodGroup, 70)
                .column("Units still needed", BloodRequest::getUnitsRemaining, 120)
                .column("Hospital", BloodRequest::getHospitalName, 220)
                .column("City", BloodRequest::getCity)
                .column("Required by", BloodRequest::getRequiredDate));
        table.setEmptyMessage("No active requests match your blood group right now");

        ModernButton search = new ModernButton("Search", ModernButton.Variant.SECONDARY, "search");
        search.addActionListener(e -> filter());
        city.addActionListener(e -> filter());
        urgency.addActionListener(e -> filter());
        ModernButton book = new ModernButton("Book a donation", ModernButton.Variant.PRIMARY, "calendar");
        book.addActionListener(e -> shell.open(Feature.MY_APPOINTMENTS));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Donation Requests", "Active requests your blood group could help with.", book),
                BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout(0, 8));
        mid.setOpaque(false);
        mid.add(info, BorderLayout.NORTH);
        mid.add(UIFactory.wrapRow(10, city, urgency, search), BorderLayout.CENTER);
        top.add(mid, BorderLayout.CENTER);
        top.add(UIFactory.banner("info", "You do not need to contact hospitals directly. Book an appointment at a participating "
                + "blood bank — staff allocate units to requests. " + AppConfig.MEDICAL_DISCLAIMER,
                Theme.INFO, Theme.INFO_SOFT), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        JPanel c = new JPanel(new BorderLayout());
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        c.add(table.inCard());
        add(c, BorderLayout.CENTER);
    }

    private void filter() {
        String c = city.getText();
        UrgencyLevel u = urgency.getSelected();
        table.setRows(CollectionUtils.filter(matching, r ->
                (StringUtils.isBlank(c) || StringUtils.containsIgnoreCase(r.getCity(), c)) && (u == null || r.getUrgency() == u)));
    }

    @Override
    public void refresh() {
        Donor me = (Donor) shell.getUser();
        BloodGroup mine = me.getBloodGroup();
        StringBuilder sb = new StringBuilder();
        for (BloodGroup g : mine.canGiveTo()) sb.append(sb.length() == 0 ? "" : ", ").append(g);
        info.setText("Your group " + mine + " can preliminarily help recipients with: " + sb);
        load(controller::activePrioritized, list -> {
            matching = CollectionUtils.filter(list, r -> mine.canDonateTo(r.getBloodGroup()));
            filter();
        });
    }
}

package com.lifelink.ui.pages;

import com.lifelink.controller.RequestController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.model.BloodRequest;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.StatCard;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dialogs.RequestFormDialog;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.CollectionUtils;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Public list of active emergency requests (priority order, contact details masked) + submit form. */
public class PublicEmergencyPage extends PublicPage {

    private final RequestController controller = new RequestController();
    private final StatCard critical = new StatCard("Critical", "alert", Theme.PRIMARY);
    private final StatCard high = new StatCard("High", "activity", Theme.WARNING);
    private final StatCard normal = new StatCard("Normal", "clock", Theme.INFO);
    private final ModernComboBox<BloodGroup> groupFilter = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "All blood groups");
    private final ModernComboBox<UrgencyLevel> urgencyFilter = new ModernComboBox<>(Arrays.asList(UrgencyLevel.values()), true, "All urgency levels");
    private final StyledTable<BloodRequest> table;
    private List<BloodRequest> all = new ArrayList<>();

    public PublicEmergencyPage(PublicSite site) {
        super(site);
        GenericTableModel<BloodRequest> m = new GenericTableModel<BloodRequest>()
                .column("Priority", r -> r.getUrgency(), 90)
                .column("Request", BloodRequest::getRequestCode, 110)
                .column("Blood Group", BloodRequest::getBloodGroup, 90)
                .column("Units (allocated / needed)", r -> r.getUnitsAllocated() + " / " + r.getUnitsRequired(), 150)
                .column("Hospital", BloodRequest::getHospitalName, 200)
                .column("City", BloodRequest::getCity)
                .column("Required by", BloodRequest::getRequiredDate)
                .column("Status", BloodRequest::getStatus)
                .column("Contact", BloodRequest::getMaskedContact);
        table = new StyledTable<>(m);
        table.setEmptyMessage("No active emergency requests right now");

        ModernButton submit = new ModernButton("Submit Emergency Request", ModernButton.Variant.PRIMARY, "plus");
        submit.addActionListener(e -> RequestFormDialog.open(this, r -> refresh()));
        ModernButton reload = new ModernButton("Refresh", ModernButton.Variant.SECONDARY, "refresh");
        reload.addActionListener(e -> refresh());

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);
        content.add(UIFactory.pageHeader("Emergency Requests",
                "Active requests, ordered by the emergency priority queue (Critical → High → Normal).", reload, submit),
                BorderLayout.NORTH);

        JPanel mid = new JPanel(new BorderLayout(0, 16));
        mid.setOpaque(false);
        JPanel stats = new JPanel(new ResponsiveGridLayout(220, 3, 16, 16));
        stats.setOpaque(false);
        stats.add(critical);
        stats.add(high);
        stats.add(normal);
        mid.add(stats, BorderLayout.NORTH);
        groupFilter.addActionListener(e -> applyFilter());
        urgencyFilter.addActionListener(e -> applyFilter());
        mid.add(UIFactory.wrapRow(10, UIFactory.labeled("Blood group", groupFilter), UIFactory.labeled("Urgency", urgencyFilter)),
                BorderLayout.CENTER);
        content.add(mid, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        JComponent card = table.inCard();
        card.setPreferredSize(new Dimension(400, 440));
        bottom.add(card, BorderLayout.CENTER);
        bottom.add(UIFactory.banner("lock", "For privacy, patient references are hidden and contact numbers are masked. "
                + "If you can donate, please register or contact a participating blood bank — staff coordinate allocation "
                + "and all compatibility testing is done by authorised medical professionals.",
                Theme.INFO, Theme.INFO_SOFT), BorderLayout.SOUTH);
        content.add(bottom, BorderLayout.SOUTH);

        band(content, Theme.BG, 36, 56);
        addFooter();
    }

    private void applyFilter() {
        BloodGroup g = groupFilter.getSelected();
        UrgencyLevel u = urgencyFilter.getSelected();
        table.setRows(CollectionUtils.filter(all, r -> (g == null || r.getBloodGroup() == g) && (u == null || r.getUrgency() == u)));
    }

    @Override
    public void refresh() {
        super.refresh();
        if (!site.getFrame().isDatabaseOnline()) return;
        load(controller::activePrioritized, list -> {
            all = list;
            critical.setValue(CollectionUtils.filter(list, r -> r.getUrgency() == UrgencyLevel.CRITICAL).size());
            high.setValue(CollectionUtils.filter(list, r -> r.getUrgency() == UrgencyLevel.HIGH).size());
            normal.setValue(CollectionUtils.filter(list, r -> r.getUrgency() == UrgencyLevel.NORMAL).size());
            critical.setHint("needs immediate attention");
            high.setHint("needed within hours");
            normal.setHint("planned requirement");
            applyFilter();
        });
    }
}

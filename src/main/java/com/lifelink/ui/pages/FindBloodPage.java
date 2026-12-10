package com.lifelink.ui.pages;

import com.lifelink.controller.PublicController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.model.BloodBank;
import com.lifelink.model.MatchResult;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Arrays;
import java.util.List;

/**
 * Public "Find Blood": choose a blood group and (optionally) a city to see which
 * participating banks hold preliminarily compatible units. No personal data is shown.
 */
public class FindBloodPage extends PublicPage {

    private final PublicController controller = new PublicController();
    private final ModernComboBox<BloodGroup> groupBox = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "Select blood group");
    private final ModernComboBox<String> cityBox = new ModernComboBox<>();
    private final JLabel compatibility = UIFactory.label(" ", Theme.BODY, Theme.TEXT_SECONDARY);
    private final JLabel resultTitle = UIFactory.label("Blood bank directory", Theme.H3, Theme.TEXT);
    private final StyledTable<MatchResult> matchTable;
    private final StyledTable<BloodBank> bankTable;
    private final JPanel resultHolder = new JPanel(new BorderLayout());

    public FindBloodPage(PublicSite site) {
        super(site);

        GenericTableModel<MatchResult> mm = new GenericTableModel<MatchResult>()
                .column("Blood Bank", MatchResult::getBankName, 220)
                .column("City", MatchResult::getCity)
                .column("Phone", MatchResult::getPhone)
                .column("Exact-match units", MatchResult::getExactMatchUnits)
                .column("Compatible units", MatchResult::getTotalCompatibleUnits)
                .column("Breakdown", MatchResult::getBreakdown, 240);
        matchTable = new StyledTable<>(mm);
        matchTable.setEmptyMessage("No participating bank currently holds compatible units");

        GenericTableModel<BloodBank> bm = new GenericTableModel<BloodBank>()
                .column("Blood Bank", BloodBank::getName, 230)
                .column("City", BloodBank::getCity)
                .column("Phone", BloodBank::getPhone);
        for (BloodGroup g : BloodGroup.values()) bm.column(g.getLabel(), b -> b.getStock().getOrDefault(g, 0), 50);
        bm.column("Total", BloodBank::getTotalStock, 60);
        bankTable = new StyledTable<>(bm);

        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setOpaque(false);
        content.add(UIFactory.pageHeader("Find Blood",
                "Check live, unexpired stock across participating blood banks."), BorderLayout.NORTH);

        RoundedPanel search = new RoundedPanel(new BorderLayout(0, 14));
        search.padding(22, 22, 22, 22);
        cityBox.setLabeler(s -> s);
        ModernButton go = new ModernButton("Search", ModernButton.Variant.PRIMARY, "search");
        go.addActionListener(e -> search());
        ModernButton reset = new ModernButton("Show all banks", ModernButton.Variant.SECONDARY, "list");
        reset.addActionListener(e -> {
            groupBox.setSelectedIndex(0);
            cityBox.setSelectedIndex(0);
            search();
        });
        JPanel form = new JPanel(new ResponsiveGridLayout(200, 4, 12, 12));
        form.setOpaque(false);
        groupBox.setPreferredSize(new Dimension(200, 42));
        form.add(UIFactory.labeled("Patient's blood group", groupBox));
        form.add(UIFactory.labeled("City", cityBox));
        JPanel b1 = new JPanel(new BorderLayout());
        b1.setOpaque(false);
        b1.add(go, BorderLayout.SOUTH);
        JPanel b2 = new JPanel(new BorderLayout());
        b2.setOpaque(false);
        b2.add(reset, BorderLayout.SOUTH);
        form.add(b1);
        form.add(b2);
        search.add(form, BorderLayout.NORTH);
        compatibility.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
        search.add(compatibility, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(search, BorderLayout.NORTH);
        top.add(UIFactory.banner("alert", AppConfig.MEDICAL_DISCLAIMER + " Contact the blood bank directly — LIFE-LINK "
                + "does not reserve units from this page.", Theme.WARNING, Theme.WARNING_SOFT), BorderLayout.CENTER);
        content.add(top, BorderLayout.CENTER);

        JPanel results = new JPanel(new BorderLayout(0, 12));
        results.setOpaque(false);
        results.add(resultTitle, BorderLayout.NORTH);
        resultHolder.setOpaque(false);
        JComponent card = bankTable.inCard();
        card.setPreferredSize(new Dimension(400, 420));
        resultHolder.add(card, BorderLayout.CENTER);
        results.add(resultHolder, BorderLayout.CENTER);
        content.add(results, BorderLayout.SOUTH);

        band(content, Theme.BG, 36, 56);
        addFooter();
        groupBox.addActionListener(e -> updateCompatibility());
    }

    private void updateCompatibility() {
        BloodGroup g = groupBox.getSelected();
        if (g == null) {
            compatibility.setText("Select a blood group to see which donor groups are preliminarily compatible.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (BloodGroup d : g.compatibleDonorGroups()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(d.getLabel());
        }
        compatibility.setText("A " + g + " recipient may preliminarily receive red cells from: " + sb + "  (exact match preferred)");
    }

    private void search() {
        BloodGroup g = groupBox.getSelected();
        String city = cityBox.getSelected();
        updateCompatibility();
        resultHolder.removeAll();
        if (g == null) {
            resultTitle.setText(city == null ? "Blood bank directory" : "Blood banks in " + city);
            JComponent card = bankTable.inCard();
            card.setPreferredSize(new Dimension(400, 420));
            resultHolder.add(card);
            load(() -> controller.banks(city), bankTable::setRows);
        } else {
            resultTitle.setText("Banks with units compatible with " + g + (city == null ? "" : " in " + city));
            JComponent card = matchTable.inCard();
            card.setPreferredSize(new Dimension(400, 420));
            resultHolder.add(card);
            load(() -> controller.findBlood(g, city), matchTable::setRows);
        }
        resultHolder.revalidate();
        resultHolder.repaint();
    }

    @Override
    public void refresh() {
        super.refresh();
        updateCompatibility();
        if (!site.getFrame().isDatabaseOnline()) return;
        load(controller::cities, (List<String> cities) -> {
            cityBox.setItems(cities, true, "All cities");
            search();
        });
    }
}

package com.lifelink.ui.dashboard.admin;

import com.lifelink.controller.InventoryController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.ui.components.Badges;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.VStack;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.EnumMap;
import java.util.Map;

/** Configurable low-stock thresholds per blood group (Low Inventory Prediction). */
public class ThresholdsPanel extends BasePanel {

    private final InventoryController controller = new InventoryController();
    private final Map<BloodGroup, ModernTextField> fields = new EnumMap<>(BloodGroup.class);
    private final Map<BloodGroup, JLabel> current = new EnumMap<>(BloodGroup.class);
    private final Map<BloodGroup, JPanel> statusHolders = new EnumMap<>(BloodGroup.class);

    public ThresholdsPanel(DashboardShell shell) {
        super(shell);
        ModernButton save = new ModernButton("Save thresholds", ModernButton.Variant.PRIMARY, "check");
        save.addActionListener(e -> act(() -> {
            for (Map.Entry<BloodGroup, ModernTextField> en : fields.entrySet()) {
                controller.saveThreshold(en.getKey(), en.getValue().getText());
            }
        }, "Thresholds saved"));

        JPanel grid = new JPanel(new ResponsiveGridLayout(240, 4, 16, 16));
        grid.setOpaque(false);
        for (BloodGroup g : BloodGroup.values()) {
            RoundedPanel c = new RoundedPanel(new BorderLayout(0, 10));
            c.padding(18, 18, 18, 18);
            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);
            head.add(UIFactory.label(g.getLabel(), Theme.H2, Theme.PRIMARY_DARK), BorderLayout.WEST);
            JPanel st = new JPanel(new BorderLayout());
            st.setOpaque(false);
            statusHolders.put(g, st);
            head.add(st, BorderLayout.EAST);
            c.add(head, BorderLayout.NORTH);
            ModernTextField f = new ModernTextField();
            fields.put(g, f);
            c.add(UIFactory.labeled("Minimum units", f), BorderLayout.CENTER);
            JLabel cur = UIFactory.muted(" ");
            current.put(g, cur);
            c.add(cur, BorderLayout.SOUTH);
            grid.add(c);
        }
        VStack stack = new VStack(18);
        stack.add(UIFactory.pageHeader("Stock Thresholds",
                "When available units of a group fall below its threshold, low-stock warnings are raised.", save));
        stack.add(UIFactory.banner("info", "The background monitor checks stock every minute and notifies administrators "
                + "once per group until stock recovers. Thresholds also drive the dashed markers on the availability chart.",
                Theme.INFO, Theme.INFO_SOFT));
        stack.add(grid);
        add(scrollable(stack), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        load(() -> new Object[]{controller.thresholds(), controller.availableByGroup()}, r -> {
            @SuppressWarnings("unchecked") Map<BloodGroup, Integer> th = (Map<BloodGroup, Integer>) r[0];
            @SuppressWarnings("unchecked") Map<BloodGroup, Integer> stock = (Map<BloodGroup, Integer>) r[1];
            for (BloodGroup g : BloodGroup.values()) {
                int t = th.getOrDefault(g, 0), s = stock.getOrDefault(g, 0);
                fields.get(g).setText(String.valueOf(t));
                current.get(g).setText("Currently available: " + s + " unit(s)");
                JPanel h = statusHolders.get(g);
                h.removeAll();
                h.add(s < t ? Badges.of("Low", Theme.WARNING, Theme.WARNING_SOFT) : Badges.of("OK", Theme.SUCCESS, Theme.SUCCESS_SOFT));
                h.revalidate();
            }
        });
    }
}

package com.lifelink.ui.dashboard.shared;

import com.lifelink.controller.AdminController;
import com.lifelink.controller.InventoryController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.UnitStatus;
import com.lifelink.model.Admin;
import com.lifelink.model.BloodBank;
import com.lifelink.model.BloodUnit;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.StatCard;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Blood inventory management: add, edit, discard, expiry check, filters and alerts. */
public class InventoryPanel extends BasePanel {

    private final InventoryController controller = new InventoryController();
    private final AdminController adminController = new AdminController();
    private final boolean isAdmin;

    private final ModernTextField keyword = new ModernTextField("Search unit code, bank or location");
    private final ModernComboBox<BloodGroup> groupBox = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "All groups");
    private final ModernComboBox<UnitStatus> statusBox = new ModernComboBox<>(Arrays.asList(UnitStatus.values()), true, "All statuses");
    private final ModernComboBox<BloodBank> bankBox = new ModernComboBox<>();
    private final Map<UnitStatus, StatCard> statusCards = new EnumMap<>(UnitStatus.class);
    private final JPanel alerts = new JPanel(new GridLayout(0, 1, 0, 8));
    private final StyledTable<BloodUnit> table;
    private List<BloodBank> banks = new ArrayList<>();

    public InventoryPanel(DashboardShell shell) {
        super(shell);
        isAdmin = shell.getUser() instanceof Admin;

        table = new StyledTable<>(new GenericTableModel<BloodUnit>()
                .column("Unit Code", BloodUnit::getUnitCode, 130)
                .column("Group", BloodUnit::getBloodGroup, 70)
                .column("Blood Bank", BloodUnit::getBankName, 190)
                .column("Volume", u -> u.getVolumeMl() + " ml", 70)
                .column("Collected", BloodUnit::getCollectionDate)
                .column("Expires", BloodUnit::getExpiryDate)
                .column("Days left", u -> u.getStatus().isUsable() ? (Object) u.daysUntilExpiry() : "—", 70)
                .column("Status", BloodUnit::getStatus, 110)
                .column("Location", BloodUnit::getStorageLocation));
        table.onDoubleClick(this::edit);

        ModernButton add = new ModernButton("Add unit", ModernButton.Variant.PRIMARY, "plus");
        add.addActionListener(e -> openForm(null));
        ModernButton check = new ModernButton("Run expiry check", ModernButton.Variant.SECONDARY, "clock");
        check.addActionListener(e -> act(() -> {
            int n = controller.runExpiryCheck();
            Dialogs.info(this, "Expiry check complete", n == 0 ? "No units needed to be marked as expired."
                    : n + " unit(s) were past their expiry date and have been marked EXPIRED.");
        }, null));

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Blood Inventory", isAdmin ? "All units across every blood bank."
                : "Units held at " + shell.getUser().getDashboardTitle() + ".", check, add), BorderLayout.NORTH);

        JPanel statuses = new JPanel(new ResponsiveGridLayout(170, 5, 12, 12));
        statuses.setOpaque(false);
        String[] icons = {"check", "lock", "link", "clock", "trash"};
        java.awt.Color[] colors = {Theme.SUCCESS, Theme.INFO, Theme.VIOLET, Theme.WARNING, Theme.TEXT_SECONDARY};
        int i = 0;
        for (UnitStatus s : UnitStatus.values()) {
            StatCard c = new StatCard(s.getLabel(), icons[i], colors[i]);
            statusCards.put(s, c);
            statuses.add(c);
            i++;
        }
        alerts.setOpaque(false);
        JPanel mid = new JPanel(new BorderLayout(0, 12));
        mid.setOpaque(false);
        mid.add(statuses, BorderLayout.NORTH);
        mid.add(alerts, BorderLayout.CENTER);

        ModernButton search = new ModernButton("Search", ModernButton.Variant.SECONDARY, "search");
        search.addActionListener(e -> loadUnits());
        keyword.addActionListener(e -> loadUnits());
        groupBox.addActionListener(e -> loadUnits());
        statusBox.addActionListener(e -> loadUnits());
        bankBox.setLabeler(BloodBank::getName);
        keyword.setPreferredSize(new java.awt.Dimension(260, 42));
        List<JComponent> f = new ArrayList<>(Arrays.asList(keyword, groupBox, statusBox));
        if (isAdmin) {
            f.add(bankBox);
            bankBox.addActionListener(e -> loadUnits());
        }
        f.add(search);
        mid.add(UIFactory.wrapRow(10, f.toArray(new JComponent[0])), BorderLayout.SOUTH);
        top.add(mid, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        center.add(table.inCard(), BorderLayout.CENTER);
        ModernButton edit = new ModernButton("Edit selected", ModernButton.Variant.SECONDARY, "edit");
        edit.addActionListener(e -> withSelection(this::edit));
        ModernButton discard = new ModernButton("Discard selected", ModernButton.Variant.DANGER, "trash");
        discard.addActionListener(e -> withSelection(this::discard));
        center.add(UIFactory.row(8, edit, discard,
                UIFactory.muted("Tip: double-click a row to edit. Units are allocated from Emergency Requests.")), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private void withSelection(java.util.function.Consumer<BloodUnit> action) {
        BloodUnit u = table.getSelectedItem();
        if (u == null) {
            Dialogs.info(this, "Select a unit", "Please select a unit in the table first.");
            return;
        }
        action.accept(u);
    }

    private void edit(BloodUnit u) {
        openForm(u);
    }

    private void discard(BloodUnit u) {
        String reason = Dialogs.input(this, "Discard " + u.getUnitCode(),
                "Units are discarded when they are expired, damaged, or fail screening. This is recorded in the wastage "
              + "report and audit log.", "Reason (e.g. bag damaged, expired)");
        if (reason == null) return;
        act(() -> controller.discard(u, reason), "Unit " + u.getUnitCode() + " discarded");
    }

    private void openForm(BloodUnit existing) {
        boolean editing = existing != null;
        ModernComboBox<BloodBank> bank = new ModernComboBox<>(banks, false, "");
        bank.setLabeler(BloodBank::getName);
        ModernComboBox<BloodGroup> group = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "Select…");
        ModernTextField volume = new ModernTextField("e.g. 450");
        DateField collected = new DateField(LocalDate.now());
        DateField expiry = new DateField(LocalDate.now().plusDays(AppConfig.DEFAULT_SHELF_LIFE_DAYS));
        ModernComboBox<UnitStatus> status = new ModernComboBox<>(Arrays.asList(UnitStatus.AVAILABLE, UnitStatus.RESERVED, UnitStatus.EXPIRED), false, "");
        ModernTextField location = new ModernTextField("e.g. Refrigerator 2, Shelf B");
        volume.setText(String.valueOf(AppConfig.DEFAULT_DONATION_VOLUME_ML));
        if (editing) {
            group.setSelectedItem(existing.getBloodGroup());
            volume.setText(String.valueOf(existing.getVolumeMl()));
            collected.setDate(existing.getCollectionDate());
            expiry.setDate(existing.getExpiryDate());
            status.setSelectedItem(existing.getStatus());
            location.setText(existing.getStorageLocation());
        } else {
            collected.addChangeListener(e -> expiry.setDate(collected.getDate().plusDays(AppConfig.DEFAULT_SHELF_LIFE_DAYS)));
        }
        UIFactory.FormGrid form = new UIFactory.FormGrid(2);
        if (isAdmin && !editing) form.addWide("Blood bank *", bank);
        form.add("Blood group *", group).add("Volume (ml) *", volume)
            .add("Collection date *", collected).add("Expiry date *", expiry);
        if (editing) form.add("Status *", status);
        form.add("Storage location", location);
        Dialogs.form(this, editing ? "Edit unit " + existing.getUnitCode() : "Add blood unit",
                "Expiry is pre-filled with a " + AppConfig.DEFAULT_SHELF_LIFE_DAYS + "-day shelf life for whole blood; "
              + "adjust it to the component's actual expiry.", form, editing ? "Save changes" : "Add unit", () -> {
                    if (editing) {
                        controller.updateUnit(existing, group.getSelected(), volume.getText(), collected.getDate(),
                                expiry.getDate(), status.getSelected(), location.getText());
                    } else {
                        BloodBank b = bank.getSelected();
                        BloodUnit u = controller.addUnit(b == null ? null : b.getBankId(), group.getSelected(), volume.getText(),
                                collected.getDate(), expiry.getDate(), location.getText());
                        Dialogs.success(this, "Unit added", "Unit " + u.getUnitCode() + " (" + u.getBloodGroup() + ") is now available.");
                    }
                    refresh();
                    return true;
                });
    }

    private void loadUnits() {
        BloodBank b = bankBox.getSelected();
        load(() -> controller.list(b == null ? null : b.getBankId(), groupBox.getSelected(), statusBox.getSelected(), keyword.getText()),
                table::setRows);
    }

    @Override
    public void refresh() {
        load(() -> {
            Object[] r = new Object[4];
            r[0] = controller.statusCounts(null);
            r[1] = controller.lowStock();
            r[2] = controller.expiring(AppConfig.EXPIRY_ALERT_DAYS);
            r[3] = adminController.banks(true);
            return r;
        }, r -> {
            @SuppressWarnings("unchecked") Map<UnitStatus, Integer> counts = (Map<UnitStatus, Integer>) r[0];
            @SuppressWarnings("unchecked") Map<BloodGroup, Integer> low = (Map<BloodGroup, Integer>) r[1];
            @SuppressWarnings("unchecked") List<BloodUnit> exp = (List<BloodUnit>) r[2];
            @SuppressWarnings("unchecked") List<BloodBank> bl = (List<BloodBank>) r[3];
            for (Map.Entry<UnitStatus, StatCard> e : statusCards.entrySet()) e.getValue().setValue(counts.getOrDefault(e.getKey(), 0));
            statusCards.get(UnitStatus.AVAILABLE).setHint("ready for allocation");
            statusCards.get(UnitStatus.EXPIRED).setHint("review & discard");
            banks = bl;
            if (isAdmin && bankBox.getItemCount() == 0) bankBox.setItems(bl, true, "All blood banks");
            alerts.removeAll();
            if (!low.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<BloodGroup, Integer> e : low.entrySet()) {
                    if (sb.length() > 0) sb.append(",  ");
                    sb.append(e.getKey()).append(" (").append(e.getValue()).append(")");
                }
                alerts.add(UIFactory.banner("alert", "Low-stock warning — below threshold: " + sb, Theme.PRIMARY, Theme.PRIMARY_SOFT));
            }
            if (!exp.isEmpty()) {
                alerts.add(UIFactory.banner("clock", exp.size() + " unit(s) expire within " + AppConfig.EXPIRY_ALERT_DAYS
                        + " days. The earliest is " + exp.get(0).getUnitCode() + " (" + exp.get(0).getBloodGroup()
                        + ", expires " + com.lifelink.utilities.DateUtil.relative(exp.get(0).getExpiryDate())
                        + "). Allocate these first.", Theme.WARNING, Theme.WARNING_SOFT));
            }
            alerts.revalidate();
            alerts.repaint();
            loadUnits();
        });
    }
}

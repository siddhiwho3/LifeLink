package com.lifelink.ui.dashboard.shared;

import com.lifelink.controller.RequestController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.exception.InsufficientBloodInventoryException;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.HospitalStaff;
import com.lifelink.model.MatchResult;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.SegmentedControl;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.Toast;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.dialogs.RequestFormDialog;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;
import com.lifelink.utilities.DateUtil;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Emergency request processing: priority queue, request history, smart matching,
 * allocation and status updates (Pending → Processing → Fulfilled / Cancelled).
 */
public class EmergencyRequestsPanel extends BasePanel {

    private final RequestController controller = new RequestController();
    private final SegmentedControl mode = new SegmentedControl("Active · priority queue", "Request history");
    private final ModernComboBox<RequestStatus> statusBox = new ModernComboBox<>(Arrays.asList(RequestStatus.values()), true, "All statuses");
    private final ModernComboBox<UrgencyLevel> urgencyBox = new ModernComboBox<>(Arrays.asList(UrgencyLevel.values()), true, "All urgency");
    private final ModernComboBox<BloodGroup> groupBox = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "All groups");
    private final DateField from = new DateField(LocalDate.now().minusMonths(3));
    private final DateField to = new DateField(LocalDate.now());
    private final ModernTextField keyword = new ModernTextField("Code, hospital or city");
    private final JPanel historyFilters;
    private final StyledTable<BloodRequest> table;

    public EmergencyRequestsPanel(DashboardShell shell) {
        super(shell);
        table = new StyledTable<>(new GenericTableModel<BloodRequest>()
                .column("Code", BloodRequest::getRequestCode, 110)
                .column("Urgency", BloodRequest::getUrgency, 90)
                .column("Group", BloodRequest::getBloodGroup, 70)
                .column("Allocated / Needed", r -> r.getUnitsAllocated() + " / " + r.getUnitsRequired(), 120)
                .column("Hospital", BloodRequest::getHospitalName, 190)
                .column("City", BloodRequest::getCity)
                .column("Required by", BloodRequest::getRequiredDate)
                .column("Patient ref", BloodRequest::getPatientRef)
                .column("Contact", r -> r.getContactName() + " · " + r.getContactPhone(), 190)
                .column("Status", BloodRequest::getStatus, 100)
                .column("Submitted", BloodRequest::getCreatedAt));
        table.onDoubleClick(this::openMatching);

        ModernButton create = new ModernButton("New request", ModernButton.Variant.PRIMARY, "plus");
        create.addActionListener(e -> RequestFormDialog.open(this, r -> refresh()));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Emergency Requests",
                "Critical requests are always processed first. Double-click a request to match and allocate.", create),
                BorderLayout.NORTH);
        ModernButton apply = new ModernButton("Apply", ModernButton.Variant.SECONDARY, "filter");
        apply.addActionListener(e -> refresh());
        keyword.setPreferredSize(new Dimension(200, 42));
        historyFilters = UIFactory.wrapRow(10, statusBox, urgencyBox, groupBox, from, to, keyword, apply);
        historyFilters.setVisible(false);
        mode.onChange(i -> {
            historyFilters.setVisible(i == 1);
            refresh();
        });
        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.setOpaque(false);
        controls.add(UIFactory.row(0, mode), BorderLayout.NORTH);
        controls.add(historyFilters, BorderLayout.CENTER);
        top.add(controls, BorderLayout.CENTER);
        top.add(UIFactory.banner("alert", AppConfig.MEDICAL_DISCLAIMER, Theme.WARNING, Theme.WARNING_SOFT), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        ModernButton match = new ModernButton("Match & allocate", ModernButton.Variant.PRIMARY, "link");
        match.addActionListener(e -> withSelection(this::openMatching));
        ModernButton processing = new ModernButton("Mark processing", ModernButton.Variant.SECONDARY, "activity");
        processing.addActionListener(e -> withSelection(r -> changeStatus(r, RequestStatus.PROCESSING)));
        ModernButton fulfilled = new ModernButton("Mark fulfilled", ModernButton.Variant.SUCCESS, "check");
        fulfilled.addActionListener(e -> withSelection(r -> changeStatus(r, RequestStatus.FULFILLED)));
        ModernButton cancel = new ModernButton("Cancel request", ModernButton.Variant.DANGER, "x");
        cancel.addActionListener(e -> withSelection(r -> changeStatus(r, RequestStatus.CANCELLED)));

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        center.add(table.inCard(), BorderLayout.CENTER);
        center.add(UIFactory.wrapRow(8, match, processing, fulfilled, cancel), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private void withSelection(java.util.function.Consumer<BloodRequest> action) {
        BloodRequest r = table.getSelectedItem();
        if (r == null) {
            Dialogs.info(this, "Select a request", "Please select a request in the table first.");
            return;
        }
        action.accept(r);
    }

    private void changeStatus(BloodRequest r, RequestStatus status) {
        if (!Dialogs.confirm(this, "Change status of " + r.getRequestCode() + "?",
                r.getStatus() + " → " + status + ". The requester (if registered) will be notified.",
                "Change to " + status, status == RequestStatus.CANCELLED)) return;
        act(() -> controller.changeStatus(r, status), r.getRequestCode() + " is now " + status);
    }

    /** Smart Blood Matching dialog: compatible stock per bank, then allocate. */
    private void openMatching(BloodRequest r) {
        if (!r.getStatus().isActive()) {
            Dialogs.info(this, "Request closed", "This request is " + r.getStatus() + " and cannot receive units.");
            return;
        }
        load(() -> controller.matches(r), (List<MatchResult> matches) -> showMatches(r, matches));
    }

    private void showMatches(BloodRequest r, List<MatchResult> matches) {
        StyledTable<MatchResult> mt = new StyledTable<>(new GenericTableModel<MatchResult>()
                .column("Blood Bank", MatchResult::getBankName, 200)
                .column("City", MatchResult::getCity)
                .column("Same city", MatchResult::isSameCity)
                .column("Exact", MatchResult::getExactMatchUnits, 60)
                .column("Compatible", MatchResult::getTotalCompatibleUnits, 80)
                .column("Can cover all", m -> m.canFulfil(r.getUnitsRemaining()))
                .column("Breakdown", MatchResult::getBreakdown, 200));
        mt.setRows(matches);
        mt.setEmptyMessage("No bank currently holds compatible units");
        if (!matches.isEmpty()) mt.setRowSelectionInterval(0, 0);
        Integer myBank = shell.getUser() instanceof HospitalStaff ? ((HospitalStaff) shell.getUser()).getBankId() : null;
        if (myBank != null) {
            for (int i = 0; i < mt.getRowCount(); i++) {
                if (mt.getGenericModel().getRow(mt.convertRowIndexToModel(i)).getBankId() == myBank) mt.setRowSelectionInterval(i, i);
            }
        }
        ModernTextField units = new ModernTextField();
        units.setText(String.valueOf(r.getUnitsRemaining()));
        JComponent card = mt.inCard();
        card.setPreferredSize(new Dimension(760, 260));

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        StringBuilder compat = new StringBuilder();
        for (BloodGroup g : r.getBloodGroup().compatibleDonorGroups()) compat.append(compat.length() == 0 ? "" : ", ").append(g);
        JLabel info = UIFactory.label("<html><b>" + r.getBloodGroup() + " × " + r.getUnitsRemaining() + " remaining</b> · "
                + r.getHospitalName() + ", " + r.getCity() + " · required " + DateUtil.format(r.getRequiredDate())
                + "<br>Preliminarily compatible donor groups (exact first): " + compat + "</html>", Theme.BODY, Theme.TEXT_SECONDARY);
        body.add(info, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.add(UIFactory.labeled("Units to allocate from the selected bank", units), BorderLayout.NORTH);
        south.add(UIFactory.banner("info", "Units are picked exact-group first, then by earliest expiry (FEFO) to reduce "
                + "wastage. " + (myBank != null ? "You can allocate only from your own blood bank. " : "")
                + "Cross-matching must be performed by authorised professionals before transfusion.",
                Theme.INFO, Theme.INFO_SOFT), BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);

        Dialogs.form(this, "Smart matching · " + r.getRequestCode(), null, body, "Allocate units", () -> {
            MatchResult m = mt.getSelectedItem();
            if (m == null) throw new com.lifelink.exception.ValidationException("Select a blood bank.");
            int n = com.lifelink.utilities.Validator.parsePositiveInt(units.getText(), "Units", 1, AppConfig.MAX_UNITS_PER_REQUEST);
            try {
                int done = controller.allocate(r, m.getBankId(), n);
                Toast.show(this, done + " unit(s) allocated to " + r.getRequestCode());
            } catch (InsufficientBloodInventoryException ex) {
                if (ex.getAvailable() > 0 && Dialogs.confirm(this, "Not enough units", ex.getMessage()
                        + "\n\nAllocate the " + ex.getAvailable() + " available unit(s) now and keep the request open?",
                        "Allocate " + ex.getAvailable(), false)) {
                    controller.allocate(r, m.getBankId(), ex.getAvailable());
                    Toast.show(this, ex.getAvailable() + " unit(s) allocated (partial)");
                } else {
                    throw ex;
                }
            }
            refresh();
            shell.refreshBell();
            return true;
        });
    }

    @Override
    public void refresh() {
        if (mode.getSelected() == 0) {
            load(controller::activePrioritized, table::setRows);
        } else {
            load(() -> controller.history(statusBox.getSelected(), urgencyBox.getSelected(), groupBox.getSelected(),
                    from.getDate(), to.getDate(), keyword.getText()), table::setRows);
        }
    }
}

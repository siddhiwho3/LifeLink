package com.lifelink.ui.dashboard.admin;

import com.lifelink.controller.AdminController;
import com.lifelink.model.AuditLog;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.GenericTableModel;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.StyledTable;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.time.LocalDate;

/** Read-only audit trail of important actions. */
public class AuditLogPanel extends BasePanel {

    private final AdminController controller = new AdminController();
    private final DateField from = new DateField(LocalDate.now().minusDays(30));
    private final DateField to = new DateField(LocalDate.now());
    private final ModernTextField keyword = new ModernTextField("Action, entity, user or details");
    private final StyledTable<AuditLog> table;

    public AuditLogPanel(DashboardShell shell) {
        super(shell);
        table = new StyledTable<>(new GenericTableModel<AuditLog>()
                .column("Time", AuditLog::getCreatedAt, 170)
                .column("User", AuditLog::getUsername, 120)
                .column("Action", AuditLog::getAction, 160)
                .column("Entity", AuditLog::getEntity, 120)
                .column("ID", AuditLog::getEntityId, 60)
                .column("Details", AuditLog::getDetails, 420));
        ModernButton apply = new ModernButton("Search", ModernButton.Variant.PRIMARY, "search");
        apply.addActionListener(e -> refresh());
        keyword.addActionListener(e -> refresh());
        keyword.setPreferredSize(new java.awt.Dimension(280, 42));
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(UIFactory.pageHeader("Audit Logs", "Who did what, and when. Entries cannot be edited from the application."),
                BorderLayout.NORTH);
        top.add(UIFactory.wrapRow(10, UIFactory.labeled("From", from), UIFactory.labeled("To", to),
                UIFactory.labeled("Keyword", keyword), UIFactory.labeled(" ", apply)), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        JPanel c = new JPanel(new BorderLayout());
        c.setOpaque(false);
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        c.add(table.inCard());
        add(c, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        load(() -> controller.auditLogs(from.getDate(), to.getDate(), keyword.getText()), table::setRows);
    }
}

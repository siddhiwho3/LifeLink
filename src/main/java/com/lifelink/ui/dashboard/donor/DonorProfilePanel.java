package com.lifelink.ui.dashboard.donor;

import com.lifelink.controller.AuthController;
import com.lifelink.controller.DonorController;
import com.lifelink.enums.Gender;
import com.lifelink.model.Donor;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernPasswordField;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.ResponsiveGridLayout;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.VStack;
import com.lifelink.ui.dashboard.BasePanel;
import com.lifelink.ui.dashboard.DashboardShell;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.DateUtil;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;

/** Personal profile, availability / contact consent and password change. */
public class DonorProfilePanel extends BasePanel {

    private final DonorController controller = new DonorController();
    private final AuthController auth = new AuthController();

    private final ModernTextField fullName = new ModernTextField();
    private final ModernTextField email = new ModernTextField();
    private final ModernTextField phone = new ModernTextField();
    private final DateField dob = new DateField(java.time.LocalDate.now().minusYears(25));
    private final ModernComboBox<Gender> gender = new ModernComboBox<>(Arrays.asList(Gender.values()), false, "");
    private final ModernTextField address = new ModernTextField();
    private final ModernTextField city = new ModernTextField();
    private final ModernTextField group = new ModernTextField();
    private final JCheckBox available = UIFactory.checkBox("I am available to donate");
    private final JCheckBox consent = UIFactory.checkBox("Blood bank staff may contact me about urgent needs");
    private final ModernPasswordField oldPw = new ModernPasswordField("Current password");
    private final ModernPasswordField newPw = new ModernPasswordField("New password");
    private final ModernPasswordField confirmPw = new ModernPasswordField("Confirm new password");
    private final JLabel meta = UIFactory.muted(" ");

    public DonorProfilePanel(DashboardShell shell) {
        super(shell);
        group.setEditable(false);

        RoundedPanel profile = new RoundedPanel(new BorderLayout(0, 8));
        ModernButton save = new ModernButton("Save profile", ModernButton.Variant.PRIMARY, "check");
        save.addActionListener(e -> act(() -> controller.updateProfile(fullName.getText(), email.getText(), phone.getText(),
                dob.getDate(), gender.getSelected(), address.getText(), city.getText()), "Profile updated"));
        profile.add(UIFactory.sectionHeader("Personal details", "Keep your contact information up to date", null), BorderLayout.NORTH);
        profile.add(new UIFactory.FormGrid(2)
                .add("Full name", fullName).add("Blood group (set at registration)", group)
                .add("E-mail", email).add("Phone", phone)
                .add("Date of birth", dob).add("Gender", gender)
                .add("City", city).add("Address", address), BorderLayout.CENTER);
        JPanel ps = new JPanel(new BorderLayout());
        ps.setOpaque(false);
        ps.add(save, BorderLayout.WEST);
        ps.add(meta, BorderLayout.EAST);
        profile.add(ps, BorderLayout.SOUTH);

        RoundedPanel avail = new RoundedPanel(new BorderLayout(0, 10));
        avail.add(UIFactory.sectionHeader("Availability & privacy", "You decide whether staff can see your contact details", null),
                BorderLayout.NORTH);
        JPanel checks = new JPanel(new GridLayout(0, 1, 0, 8));
        checks.setOpaque(false);
        checks.add(available);
        checks.add(consent);
        checks.add(UIFactory.banner("lock", "When both are ticked, your name, group, city and phone appear in the 'Available "
                + "Donors' list for blood bank staff. Untick either to hide your details.", Theme.INFO, Theme.INFO_SOFT));
        avail.add(checks, BorderLayout.CENTER);
        ModernButton saveAvail = new ModernButton("Update availability", ModernButton.Variant.PRIMARY, "activity");
        saveAvail.addActionListener(e -> act(() -> controller.setAvailability(available.isSelected(), consent.isSelected()),
                "Availability updated"));
        avail.add(UIFactory.row(0, saveAvail), BorderLayout.SOUTH);

        RoundedPanel pw = new RoundedPanel(new BorderLayout(0, 10));
        pw.add(UIFactory.sectionHeader("Change password", "At least 8 characters with letters and digits", null), BorderLayout.NORTH);
        pw.add(new UIFactory.FormGrid(1).add("Current password", oldPw).add("New password", newPw).add("Confirm", confirmPw),
                BorderLayout.CENTER);
        ModernButton change = new ModernButton("Change password", ModernButton.Variant.SECONDARY, "lock");
        change.addActionListener(e -> act(() -> {
            auth.changePassword(oldPw.getValue(), newPw.getValue(), confirmPw.getValue());
            oldPw.setText("");
            newPw.setText("");
            confirmPw.setText("");
        }, "Password changed"));
        pw.add(UIFactory.row(0, change), BorderLayout.SOUTH);

        JPanel grid = new JPanel(new ResponsiveGridLayout(380, 2, 18, 18));
        grid.setOpaque(false);
        grid.add(avail);
        grid.add(pw);

        VStack stack = new VStack(18);
        stack.add(UIFactory.pageHeader("My Profile", "Manage your personal details, availability and security."));
        stack.add(profile);
        stack.add(grid);
        add(scrollable(stack), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        load(controller::reloadCurrentDonor, (Donor d) -> {
            fullName.setText(d.getFullName());
            email.setText(d.getEmail());
            phone.setText(d.getPhone());
            if (d.getDateOfBirth() != null) dob.setDate(d.getDateOfBirth());
            gender.setSelectedItem(d.getGender());
            address.setText(d.getAddress());
            city.setText(d.getCity());
            group.setText(d.getBloodGroup().getLabel());
            available.setSelected(d.isAvailable());
            consent.setSelected(d.isContactConsent());
            meta.setText("Donor ID D-" + d.getDonorId() + " · member since " + DateUtil.format(
                    d.getCreatedAt() == null ? null : d.getCreatedAt().toLocalDate()) + " · age " + d.getAge());
        });
    }
}

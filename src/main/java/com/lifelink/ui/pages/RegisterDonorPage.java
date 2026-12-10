package com.lifelink.ui.pages;

import com.lifelink.controller.AuthController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.Gender;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Donor;
import com.lifelink.model.EligibilityQuestionnaire;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.Icons;
import com.lifelink.ui.components.ModernButton;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernPasswordField;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.RoundedPanel;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.components.WrapLabel;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AsyncTask;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** "Become a Donor": registration form with a preliminary eligibility questionnaire. */
public class RegisterDonorPage extends PublicPage {

    private final AuthController auth = new AuthController();

    private final ModernTextField fullName = new ModernTextField("e.g. Ananya Rao");
    private final ModernTextField username = new ModernTextField("4–30 letters/digits");
    private final ModernTextField email = new ModernTextField("name@example.com");
    private final ModernTextField phone = new ModernTextField("+91 98765 43210");
    private final ModernPasswordField password = new ModernPasswordField("At least 8 characters, letters + digits");
    private final ModernPasswordField confirm = new ModernPasswordField("Repeat password");
    private final DateField dob = new DateField(LocalDate.now().minusYears(25));
    private final ModernComboBox<Gender> gender = new ModernComboBox<>(Arrays.asList(Gender.values()), true, "Select…");
    private final ModernComboBox<BloodGroup> bloodGroup = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "Select…");
    private final ModernTextField address = new ModernTextField("House / street / area");
    private final ModernTextField city = new ModernTextField("e.g. Pune");
    private final JCheckBox donatedBefore = UIFactory.checkBox("I have donated blood before");
    private final DateField lastDonation = new DateField(LocalDate.now().minusMonths(6));
    private final JCheckBox available = UIFactory.checkBox("I am currently available to donate");
    private final JCheckBox consent = UIFactory.checkBox("Blood bank staff may contact me about urgent needs (you can change this any time)");
    private final JCheckBox disclaimer = UIFactory.checkBox("I understand this is a preliminary check and final eligibility is decided by medical professionals");
    private final List<ButtonGroup> answerGroups = new ArrayList<>();
    private final List<JRadioButton> yesButtons = new ArrayList<>();
    private final ModernButton submit = new ModernButton("Create donor account", ModernButton.Variant.PRIMARY, "heart");

    public RegisterDonorPage(PublicSite site) {
        super(site);
        available.setSelected(true);
        lastDonation.setEnabled(false);
        donatedBefore.addActionListener(e -> lastDonation.setEnabled(donatedBefore.isSelected()));

        JPanel layout = new JPanel(new GridBagLayout());
        layout.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.BOTH;
        g.anchor = GridBagConstraints.NORTH;
        g.gridx = 0;
        g.weightx = 1;
        g.insets = new Insets(0, 0, 0, 20);
        layout.add(buildForm(), g);
        g.gridx = 1;
        g.weightx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 0);
        layout.add(buildSide(), g);

        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setOpaque(false);
        content.add(UIFactory.pageHeader("Become a Donor",
                "Join the LIFE-LINK donor community in a few minutes."), BorderLayout.NORTH);
        content.add(layout, BorderLayout.CENTER);
        band(content, Theme.BG, 36, 56);
        addFooter();
        submit.addActionListener(e -> register());
    }

    private JComponent buildForm() {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.padding(26, 28, 26, 28);
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        stack.add(section("1", "Account"));
        stack.add(new UIFactory.FormGrid(2)
                .add("Full name *", fullName).add("Username *", username)
                .add("E-mail *", email).add("Phone *", phone)
                .add("Password *", password).add("Confirm password *", confirm));

        stack.add(section("2", "Personal details"));
        stack.add(new UIFactory.FormGrid(2)
                .add("Date of birth *", dob).add("Gender *", gender)
                .add("Blood group *", bloodGroup).add("City *", city)
                .addWide("Address *", address));

        stack.add(section("3", "Donation history & availability"));
        JPanel hist = new UIFactory.FormGrid(2).add((String) null, donatedBefore).add("Last donation date", lastDonation);
        stack.add(hist);
        JPanel checks = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        checks.setOpaque(false);
        checks.add(available);
        checks.add(consent);
        stack.add(checks);

        stack.add(section("4", "Preliminary screening"));
        stack.add(UIFactory.banner("info", EligibilityQuestionnaire.DISCLAIMER, Theme.INFO, Theme.INFO_SOFT));
        stack.add(Box.createVerticalStrut(10));
        int i = 1;
        for (EligibilityQuestionnaire.Question q : EligibilityQuestionnaire.getQuestions()) {
            stack.add(questionRow(i++, q.getText()));
        }
        stack.add(Box.createVerticalStrut(14));
        stack.add(disclaimer);
        stack.add(Box.createVerticalStrut(18));
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        b.setOpaque(false);
        b.add(submit);
        ModernButton login = new ModernButton("Already registered? Log in", ModernButton.Variant.GHOST);
        login.addActionListener(e -> site.navigate(PublicSite.LOGIN));
        b.add(Box.createHorizontalStrut(10));
        b.add(login);
        stack.add(b);
        for (java.awt.Component c : stack.getComponents()) ((JComponent) c).setAlignmentX(0f);
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private JComponent section(String num, String title) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(num.equals("1") ? 0 : 18, 0, 14, 0));
        JLabel n = new JLabel(num, JLabel.CENTER) {
            @Override protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = Theme.smooth(g);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        n.setPreferredSize(new java.awt.Dimension(26, 26));
        n.setFont(Theme.SMALL_BOLD);
        n.setForeground(Color.WHITE);
        p.add(n);
        p.add(UIFactory.label(title, Theme.H3, Theme.TEXT));
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    private JComponent questionRow(int n, String text) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 2, 10, 2)));
        row.add(new WrapLabel(n + ".  " + text, Theme.BODY, Theme.TEXT), BorderLayout.CENTER);
        JRadioButton yes = radio("Yes");
        JRadioButton no = radio("No");
        ButtonGroup bg = new ButtonGroup();
        bg.add(yes);
        bg.add(no);
        answerGroups.add(bg);
        yesButtons.add(yes);
        JPanel r = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        r.setOpaque(false);
        r.add(yes);
        r.add(no);
        row.add(r, BorderLayout.EAST);
        return row;
    }

    private JRadioButton radio(String text) {
        JRadioButton r = new JRadioButton(text);
        r.setFont(Theme.BODY);
        r.setOpaque(false);
        r.setFocusPainted(false);
        return r;
    }

    private JComponent buildSide() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.add(Box.createRigidArea(new java.awt.Dimension(320, 0)));
        

        RoundedPanel why = new RoundedPanel(new BorderLayout(0, 12), Theme.PRIMARY, Theme.RADIUS, true);
        why.setBorderColor(null);
        why.padding(24, 22, 24, 22);
        JLabel t = UIFactory.label("Why your donation matters", Theme.H3, Color.WHITE);
        t.setIcon(Icons.get("heart", 22, Color.WHITE));
        t.setIconTextGap(10);
        why.add(t, BorderLayout.NORTH);
        why.add(new WrapLabel("A single whole-blood donation can be separated into components that help more than one "
                + "patient. Regular voluntary donors keep blood banks stocked for accidents, surgeries and childbirth.",
                Theme.BODY, Theme.PRIMARY_SOFT), BorderLayout.CENTER);
        side.add(why);
        side.add(Box.createVerticalStrut(16));

        RoundedPanel steps = new RoundedPanel(new BorderLayout(0, 10));
        steps.padding(22, 22, 22, 22);
        steps.add(UIFactory.label("What happens next?", Theme.TITLE, Theme.TEXT), BorderLayout.NORTH);
        JPanel list = new JPanel(new java.awt.GridLayout(0, 1, 0, 10));
        list.setOpaque(false);
        for (String s : new String[]{"Log in to your donor dashboard", "Book an appointment at a blood bank",
                "Medical staff confirm your eligibility on the day", "Donate and download your receipt"}) {
            JLabel l = UIFactory.label(s, Theme.SMALL, Theme.TEXT_SECONDARY);
            l.setIcon(Icons.get("check", 16, Theme.SUCCESS));
            l.setIconTextGap(8);
            list.add(l);
        }
        steps.add(list, BorderLayout.CENTER);
        side.add(steps);
        side.add(Box.createVerticalStrut(16));
        side.add(UIFactory.banner("lock", "Your questionnaire answers are never stored. Your phone number is only "
                + "visible to blood bank staff if you agree to be contacted.", Theme.SUCCESS, Theme.SUCCESS_SOFT));
        for (java.awt.Component c : side.getComponents()) ((JComponent) c).setAlignmentX(0f);
        return side;
    }

    private void register() {
        boolean[] answers;
        try {
            answers = new boolean[answerGroups.size()];
            for (int i = 0; i < answerGroups.size(); i++) {
                if (answerGroups.get(i).getSelection() == null) {
                    throw new ValidationException("Please answer screening question " + (i + 1) + ".");
                }
                answers[i] = yesButtons.get(i).isSelected();
            }
        } catch (ValidationException ex) {
            Dialogs.error(this, ex);
            return;
        }
        submit.setEnabled(false);
        submit.setText("Creating account…");
        final boolean[] a = answers;
        AsyncTask.run(() -> auth.registerDonor(fullName.getText(), username.getText(), email.getText(), phone.getText(),
                        password.getValue(), confirm.getValue(), dob.getDate(), gender.getSelected(),
                        bloodGroup.getSelected() == null ? null : bloodGroup.getSelected().getLabel(),
                        address.getText(), city.getText(), donatedBefore.isSelected() ? lastDonation.getDate() : null,
                        available.isSelected(), consent.isSelected(), a, disclaimer.isSelected()),
                (Donor d) -> {
                    resetButton();
                    Dialogs.success(this, "Welcome to LIFE-LINK, " + d.getFullName() + "!",
                            "Your donor account (D-" + d.getDonorId() + ", " + d.getBloodGroup() + ") has been created.\n\n"
                          + "Log in with username '" + d.getUsername() + "' to book your first appointment.");
                    clear();
                    site.getLoginPage().prefill(d.getUsername());
                    site.navigate(PublicSite.LOGIN);
                },
                ex -> {
                    resetButton();
                    Dialogs.error(this, ex);
                });
    }

    private void resetButton() {
        submit.setEnabled(true);
        submit.setText("Create donor account");
    }

    private void clear() {
        for (ModernTextField f : new ModernTextField[]{fullName, username, email, phone, address, city}) f.setText("");
        password.setText("");
        confirm.setText("");
        gender.setSelectedIndex(0);
        bloodGroup.setSelectedIndex(0);
        for (ButtonGroup bg : answerGroups) bg.clearSelection();
        disclaimer.setSelected(false);
    }
}

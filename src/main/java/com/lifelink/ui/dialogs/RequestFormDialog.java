package com.lifelink.ui.dialogs;

import com.lifelink.controller.PublicController;
import com.lifelink.controller.RequestController;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.Hospital;
import com.lifelink.ui.components.DateField;
import com.lifelink.ui.components.Dialogs;
import com.lifelink.ui.components.ModernComboBox;
import com.lifelink.ui.components.ModernTextField;
import com.lifelink.ui.components.UIFactory;
import com.lifelink.ui.theme.Theme;
import com.lifelink.utilities.AppConfig;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/** Form to submit an emergency blood request (used on the public site and by staff). */
public final class RequestFormDialog {

    private RequestFormDialog() { }

    public static void open(Component parent, Consumer<BloodRequest> onSubmitted) {
        List<Hospital> hospitals = new ArrayList<>();
        try {
            hospitals = new PublicController().hospitals();
        } catch (Exception ignored) {
            // the user can still type the hospital name
        }
        ModernTextField patientRef = new ModernTextField("e.g. CGH-PT-2291 (no medical details)");
        ModernComboBox<BloodGroup> group = new ModernComboBox<>(Arrays.asList(BloodGroup.values()), true, "Select…");
        ModernTextField units = new ModernTextField("1 – " + AppConfig.MAX_UNITS_PER_REQUEST);
        ModernComboBox<Hospital> hospital = new ModernComboBox<>(hospitals, true, "Other (type below)");
        ModernTextField hospitalName = new ModernTextField("Hospital name");
        ModernTextField city = new ModernTextField("City");
        ModernTextField contactName = new ModernTextField("Requesting doctor / coordinator");
        ModernTextField phone = new ModernTextField("+91 98xxxxxxxx");
        DateField required = new DateField(LocalDate.now());
        ModernComboBox<UrgencyLevel> urgency = new ModernComboBox<>(Arrays.asList(UrgencyLevel.values()), false, "");
        ModernTextField notes = new ModernTextField("Optional logistics note (no diagnosis)");

        hospital.addActionListener(e -> {
            boolean other = hospital.getSelected() == null;
            hospitalName.setEnabled(other);
            city.setEnabled(other);
            if (!other) {
                hospitalName.setText(hospital.getSelected().getName());
                city.setText(hospital.getSelected().getCity());
            }
        });

        UIFactory.FormGrid form = new UIFactory.FormGrid(2);
        form.add("Patient reference ID *", patientRef)
            .add("Required blood group *", group)
            .add("Units required *", units)
            .add("Urgency *", urgency)
            .addWide("Hospital", hospital)
            .add("Hospital name *", hospitalName)
            .add("City *", city)
            .add("Contact person *", contactName)
            .add("Contact phone *", phone)
            .add("Required by *", required)
            .add("Notes", notes);

        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setOpaque(false);
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(UIFactory.banner("info", "Requests start as PENDING and are verified by blood bank staff. "
                + "Do not enter diagnoses or other medical information. " + AppConfig.MEDICAL_DISCLAIMER,
                Theme.INFO, Theme.INFO_SOFT), BorderLayout.SOUTH);

        RequestController controller = new RequestController();
        Dialogs.form(parent, "Submit Emergency Blood Request",
                "Critical requests are placed at the front of the priority queue and trigger in-app alerts.",
                wrap, "Submit request", () -> {
                    BloodRequest r = controller.submit(patientRef.getText(), group.getSelected(), units.getText(),
                            hospital.getSelected(), hospitalName.getText(), city.getText(), contactName.getText(),
                            phone.getText(), required.getDate(), urgency.getSelected(), notes.getText());
                    Dialogs.success(parent, "Request submitted",
                            "Your request " + r.getRequestCode() + " (" + r.getBloodGroup() + " × " + r.getUnitsRequired()
                          + ", " + r.getUrgency() + ") has been recorded and staff have been alerted.\n\n"
                          + "Keep the request code for follow-up.");
                    if (onSubmitted != null) onSubmitted.accept(r);
                    return true;
                });
    }
}

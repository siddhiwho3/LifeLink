package com.lifelink;

import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.exception.DonorNotEligibleException;
import com.lifelink.exception.InvalidBloodGroupException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Admin;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.BloodUnit;
import com.lifelink.model.Donor;
import com.lifelink.model.EligibilityQuestionnaire;
import com.lifelink.model.HospitalStaff;
import com.lifelink.model.Report;
import com.lifelink.model.User;
import com.lifelink.enums.Feature;
import com.lifelink.utilities.CollectionUtils;
import com.lifelink.utilities.FileExporter;
import com.lifelink.utilities.PasswordUtil;
import com.lifelink.utilities.StringUtils;
import com.lifelink.utilities.Validator;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Offline self-test of the core business logic (no MySQL needed).
 * Run:  java -cp out com.lifelink.SelfTest
 */
public class SelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) passed++;
        else failed++;
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
    }

    private interface Thrower { void run() throws Exception; }

    private static void expectThrows(String name, Class<? extends Exception> type, Thrower t) {
        try {
            t.run();
            check(name + " (expected " + type.getSimpleName() + ")", false);
        } catch (Exception e) {
            check(name, type.isInstance(e));
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("LIFE-LINK self test\n");

        System.out.println("Blood-group compatibility (preliminary rules)");
        check("O- can donate to every group", BloodGroup.O_NEG.canGiveTo().size() == 8);
        check("AB+ can receive from every group", BloodGroup.AB_POS.compatibleDonorGroups().size() == 8);
        check("O- receives only O-", BloodGroup.O_NEG.compatibleDonorGroups().equals(Arrays.asList(BloodGroup.O_NEG)));
        check("A+ cannot donate to O+", !BloodGroup.A_POS.canDonateTo(BloodGroup.O_POS));
        check("Rh+ cannot donate to Rh-", !BloodGroup.O_POS.canDonateTo(BloodGroup.O_NEG));
        check("Exact match is listed first", BloodGroup.B_POS.compatibleDonorGroups().get(0) == BloodGroup.B_POS);
        check("fromLabel parses ' ab- '", parse(" ab- ") == BloodGroup.AB_NEG);
        expectThrows("fromLabel rejects 'C+'", InvalidBloodGroupException.class, () -> BloodGroup.fromLabel("C+"));

        System.out.println("\nPassword hashing");
        String hash = PasswordUtil.hashPassword("Secret123");
        check("correct password verifies", PasswordUtil.verifyPassword("Secret123", hash));
        check("wrong password rejected", !PasswordUtil.verifyPassword("secret123", hash));
        check("same password -> different salted hashes", !hash.equals(PasswordUtil.hashPassword("Secret123")));

        System.out.println("\nValidation & string handling");
        check("phone normalised", Validator.validatePhone("+91 98765-43210").equals("+919876543210"));
        expectThrows("bad e-mail rejected", ValidationException.class, () -> Validator.validateEmail("abc@"));
        expectThrows("short phone rejected", ValidationException.class, () -> Validator.validatePhone("12345"));
        expectThrows("weak password rejected", ValidationException.class, () -> Validator.validatePassword("password", null));
        expectThrows("negative units rejected", ValidationException.class, () -> Validator.parsePositiveInt("-2", "Units", 1, 20));
        check("name title-cased", Validator.validateName("  ananya   rao ", "Name").equals("Ananya Rao"));
        check("phone masked", StringUtils.maskPhone("+919876543210").equals("+91******3210"));
        check("CSV escaping", StringUtils.csvEscape("a,\"b\"").equals("\"a,\"\"b\"\"\""));

        System.out.println("\nEligibility questionnaire");
        boolean[] good = {true, true, false, false, false, false, false};
        try {
            EligibilityQuestionnaire.evaluate(good, 30);
            check("eligible answers accepted", true);
        } catch (DonorNotEligibleException e) {
            check("eligible answers accepted", false);
        }
        expectThrows("under-age rejected", DonorNotEligibleException.class, () -> EligibilityQuestionnaire.evaluate(good, 16));
        boolean[] tattoo = good.clone();
        tattoo[3] = true;
        expectThrows("recent tattoo rejected", DonorNotEligibleException.class, () -> EligibilityQuestionnaire.evaluate(tattoo, 30));

        System.out.println("\nPolymorphism & permissions");
        List<User> users = new ArrayList<>(Arrays.asList(new Donor(), new HospitalStaff(), new Admin()));
        for (User u : users) System.out.println("    " + u.getClass().getSimpleName() + " -> " + u.getDashboardTitle()
                + " (" + u.getAccessibleFeatures().size() + " features)");
        check("donor cannot manage inventory", !users.get(0).hasPermission(Feature.INVENTORY));
        check("staff can manage inventory", users.get(1).hasPermission(Feature.INVENTORY));
        check("staff cannot view audit logs", !users.get(1).hasPermission(Feature.AUDIT_LOGS));
        check("admin can do everything", users.get(2).hasPermission(Feature.AUDIT_LOGS));

        System.out.println("\nEmergency priority queue");
        PriorityQueue<BloodRequest> queue = new PriorityQueue<>();
        queue.add(request("N", UrgencyLevel.NORMAL, 0));
        queue.add(request("H", UrgencyLevel.HIGH, 2));
        queue.add(request("C2", UrgencyLevel.CRITICAL, 1));
        queue.add(request("C1", UrgencyLevel.CRITICAL, 0));
        StringBuilder order = new StringBuilder();
        while (!queue.isEmpty()) order.append(queue.poll().getRequestCode()).append(' ');
        check("Critical first, then by required date: " + order.toString().trim(), order.toString().equals("C1 C2 H N "));
        check("status rules: FULFILLED is final", !RequestStatus.FULFILLED.canTransitionTo(RequestStatus.PENDING));
        check("status rules: PENDING -> PROCESSING", RequestStatus.PENDING.canTransitionTo(RequestStatus.PROCESSING));

        System.out.println("\nInventory model & generics");
        BloodUnit unit = new BloodUnit(1, BloodGroup.O_POS, 450, LocalDate.now().minusDays(32), LocalDate.now().plusDays(3), "R1");
        check("unit expiring within 7 days detected", unit.isExpiringSoon(7));
        check("unit not yet expired", !unit.isExpired());
        List<Integer> nums = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6));
        check("generic filter", CollectionUtils.filter(nums, n -> n % 2 == 0).equals(Arrays.asList(2, 4, 6)));
        check("Iterator.remove via removeIf", CollectionUtils.removeIf(nums, n -> n > 3) == 3 && nums.size() == 3);

        System.out.println("\nFile handling");
        Report r = new Report("Self-test report", LocalDate.now(), LocalDate.now(), "A", "B");
        r.addRow("x", 1);
        r.addRow("y, z", 2);
        r.addSummary("Total", 3);
        File tmp = File.createTempFile("lifelink", ".csv");
        FileExporter.exportCsv(r, tmp);
        String csv = new String(Files.readAllBytes(tmp.toPath()), "UTF-8");
        check("CSV written with buffered writer", csv.startsWith("A,B") && csv.contains("\"y, z\",2"));
        tmp.delete();

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static BloodGroup parse(String s) {
        try {
            return BloodGroup.fromLabel(s);
        } catch (InvalidBloodGroupException e) {
            return null;
        }
    }

    private static BloodRequest request(String code, UrgencyLevel u, int daysAhead) {
        BloodRequest r = new BloodRequest();
        r.setRequestCode(code);
        r.setUrgency(u);
        r.setRequiredDate(LocalDate.now().plusDays(daysAhead));
        r.setCreatedAt(LocalDateTime.now());
        return r;
    }
}

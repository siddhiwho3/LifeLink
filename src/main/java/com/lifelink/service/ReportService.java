package com.lifelink.service;

import com.lifelink.database.DonationDAO;
import com.lifelink.database.InventoryDAO;
import com.lifelink.database.RequestDAO;
import com.lifelink.enums.BloodGroup;
import com.lifelink.enums.DonationStatus;
import com.lifelink.enums.ReportType;
import com.lifelink.enums.RequestStatus;
import com.lifelink.enums.UnitStatus;
import com.lifelink.enums.UrgencyLevel;
import com.lifelink.exception.DataAccessException;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.interfaces.ReportGenerator;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.BloodUnit;
import com.lifelink.model.Donation;
import com.lifelink.model.Report;
import com.lifelink.utilities.CollectionUtils;
import com.lifelink.utilities.FileExporter;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Report generation.
 * Each report is a separate class implementing ReportGenerator; they are stored in an
 * EnumMap and invoked POLYMORPHICALLY through the interface reference.
 */
public class ReportService {

    private final Map<ReportType, ReportGenerator> generators = new EnumMap<>(ReportType.class);
    private final Integer bankScope;   // null = whole platform (admin)
    private final DonationDAO donationDAO = new DonationDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final AuditService audit = new AuditService();

    public ReportService(Integer bankScope) {
        this.bankScope = bankScope;
        generators.put(ReportType.DONATIONS, new DonationsReport());
        generators.put(ReportType.INVENTORY, new InventoryReport());
        generators.put(ReportType.WASTAGE, new WastageReport());
        generators.put(ReportType.EMERGENCY_REQUESTS, new RequestsReport());
        generators.put(ReportType.DONOR_ACTIVITY, new DonorActivityReport());
        generators.put(ReportType.MONTHLY_STATISTICS, new MonthlyStatsReport());
    }

    public Report generate(ReportType type, LocalDate from, LocalDate to) throws LifeLinkException {
        ReportGenerator generator = generators.get(type);     // interface reference
        Report report = generator.generate(from, to);         // runtime polymorphism
        audit.log("GENERATE_REPORT", "REPORT", null, generator.getReportName() + " " + from + ".." + to);
        return report;
    }

    public String getDescription(ReportType type) {
        return generators.get(type).getDescription();
    }

    public File export(Report report, File file, boolean csv) throws DataAccessException {
        try {
            if (csv) FileExporter.exportCsv(report, file);
            else FileExporter.exportText(report, file);
        } catch (IOException e) {
            throw new DataAccessException("Could not write report file.", e);
        }
        audit.log("EXPORT_REPORT", "REPORT", null, report.getTitle() + " -> " + file.getName());
        return file;
    }

    private String scopeSuffix() {
        return bankScope == null ? " (all blood banks)" : " (blood bank #" + bankScope + ")";
    }

    // ===================================================================== generators

    private class DonationsReport implements ReportGenerator {
        @Override
        public Report generate(LocalDate from, LocalDate to) throws LifeLinkException {
            Report r = new Report(getReportName() + scopeSuffix(), from, to,
                    "Receipt", "Date", "Donor", "Blood Group", "Blood Bank", "Volume (ml)", "Status", "Unit Code");
            try {
                List<Donation> list = donationDAO.find(bankScope, null, from, to, null);
                int completed = 0, volume = 0;
                for (Donation d : list) {
                    r.addRow(d.getReceiptNo(), d.getDonationDate(), d.getDonorName(), d.getBloodGroup(), d.getBankName(),
                            d.getVolumeMl(), d.getStatus(), d.getUnitCode());
                    if (d.getStatus() == DonationStatus.COMPLETED) { completed++; volume += d.getVolumeMl(); }
                }
                r.addSummary("Total records", list.size());
                r.addSummary("Completed donations", completed);
                r.addSummary("Total volume collected (ml)", volume);
                for (Map.Entry<BloodGroup, Integer> e :
                        CollectionUtils.countBy(CollectionUtils.filter(list, d -> d.getStatus() == DonationStatus.COMPLETED),
                                Donation::getBloodGroup).entrySet()) {
                    r.addSummary("Completed · " + e.getKey(), e.getValue());
                }
            } catch (SQLException e) {
                throw new DataAccessException("Report failed.", e);
            }
            return r;
        }

        @Override public String getReportName() { return ReportType.DONATIONS.getLabel(); }
        @Override public String getDescription() { return "Every donation recorded in the period, with totals by blood group."; }
    }

    private class InventoryReport implements ReportGenerator {
        @Override
        public Report generate(LocalDate from, LocalDate to) throws LifeLinkException {
            Report r = new Report(getReportName() + scopeSuffix(), from, to,
                    "Unit Code", "Blood Group", "Blood Bank", "Collected", "Expires", "Days Left", "Status", "Location");
            try {
                List<BloodUnit> units = inventoryDAO.find(bankScope, null, null, null);
                int inPeriod = 0;
                for (BloodUnit u : units) {
                    if (u.getCollectionDate().isBefore(from) || u.getCollectionDate().isAfter(to)) continue;
                    inPeriod++;
                    r.addRow(u.getUnitCode(), u.getBloodGroup(), u.getBankName(), u.getCollectionDate(), u.getExpiryDate(),
                            u.getStatus().isUsable() ? String.valueOf(u.daysUntilExpiry()) : "—", u.getStatus(), u.getStorageLocation());
                }
                r.addSummary("Units collected in period", inPeriod);
                Map<UnitStatus, Integer> status = inventoryDAO.countByStatus(bankScope, null);
                for (Map.Entry<UnitStatus, Integer> e : status.entrySet()) {
                    r.addSummary("Current " + e.getKey().getLabel().toLowerCase() + " units", e.getValue());
                }
                for (Map.Entry<BloodGroup, Integer> e : inventoryDAO.countAvailableByGroup(bankScope).entrySet()) {
                    r.addSummary("Available now · " + e.getKey(), e.getValue());
                }
            } catch (SQLException e) {
                throw new DataAccessException("Report failed.", e);
            }
            return r;
        }

        @Override public String getReportName() { return ReportType.INVENTORY.getLabel(); }
        @Override public String getDescription() { return "Units collected in the period plus current stock by status and blood group."; }
    }

    private class WastageReport implements ReportGenerator {
        @Override
        public Report generate(LocalDate from, LocalDate to) throws LifeLinkException {
            Report r = new Report(getReportName() + scopeSuffix(), from, to,
                    "Unit Code", "Blood Group", "Blood Bank", "Collected", "Expiry", "Status", "Reason");
            try {
                List<BloodUnit> units = inventoryDAO.findWasted(from, to, bankScope);
                int expired = 0, discarded = 0, volume = 0;
                for (BloodUnit u : units) {
                    r.addRow(u.getUnitCode(), u.getBloodGroup(), u.getBankName(), u.getCollectionDate(), u.getExpiryDate(),
                            u.getStatus(), u.getStatus() == UnitStatus.EXPIRED ? "Passed expiry date" : u.getDiscardReason());
                    if (u.getStatus() == UnitStatus.EXPIRED) expired++; else discarded++;
                    volume += u.getVolumeMl();
                }
                Map<UnitStatus, Integer> all = inventoryDAO.countByStatus(bankScope, null);
                int total = 0;
                for (int v : all.values()) total += v;
                r.addSummary("Expired units", expired);
                r.addSummary("Discarded units", discarded);
                r.addSummary("Volume wasted (ml)", volume);
                r.addSummary("Wastage rate (all-time)", total == 0 ? "0%"
                        : String.format("%.1f%%", 100.0 * (all.get(UnitStatus.EXPIRED) + all.get(UnitStatus.DISCARDED)) / total));
                r.addSummary("SDG 12 note", "Lower is better: FEFO allocation and expiry alerts reduce wastage");
            } catch (SQLException e) {
                throw new DataAccessException("Report failed.", e);
            }
            return r;
        }

        @Override public String getReportName() { return ReportType.WASTAGE.getLabel(); }
        @Override public String getDescription() { return "Expired and discarded units — supports SDG 12 (reducing wastage)."; }
    }

    private class RequestsReport implements ReportGenerator {
        @Override
        public Report generate(LocalDate from, LocalDate to) throws LifeLinkException {
            Report r = new Report(getReportName(), from, to,
                    "Code", "Created", "Blood Group", "Units", "Allocated", "Hospital", "City", "Urgency", "Status");
            try {
                List<BloodRequest> list = requestDAO.find(null, null, null, from, to, null);
                for (BloodRequest q : list) {
                    r.addRow(q.getRequestCode(), q.getCreatedAt() == null ? "" : q.getCreatedAt().toLocalDate(),
                            q.getBloodGroup(), q.getUnitsRequired(), q.getUnitsAllocated(), q.getHospitalName(), q.getCity(),
                            q.getUrgency(), q.getStatus());
                }
                r.addSummary("Total requests", list.size());
                for (Map.Entry<RequestStatus, Integer> e : CollectionUtils.countBy(list, BloodRequest::getStatus).entrySet()) {
                    r.addSummary("Status · " + e.getKey(), e.getValue());
                }
                for (Map.Entry<UrgencyLevel, Integer> e : CollectionUtils.countBy(list, BloodRequest::getUrgency).entrySet()) {
                    r.addSummary("Urgency · " + e.getKey(), e.getValue());
                }
                long fulfilled = CollectionUtils.filter(list, q -> q.getStatus() == RequestStatus.FULFILLED).size();
                r.addSummary("Fulfilment rate", list.isEmpty() ? "—" : String.format("%.1f%%", 100.0 * fulfilled / list.size()));
            } catch (SQLException e) {
                throw new DataAccessException("Report failed.", e);
            }
            return r;
        }

        @Override public String getReportName() { return ReportType.EMERGENCY_REQUESTS.getLabel(); }
        @Override public String getDescription() { return "Emergency requests created in the period (patient references omitted)."; }
    }

    private class DonorActivityReport implements ReportGenerator {
        @Override
        public Report generate(LocalDate from, LocalDate to) throws LifeLinkException {
            Report r = new Report(getReportName(), from, to,
                    "Donor ID", "Name", "Blood Group", "City", "Available", "Donations in Period", "Total Donations", "Last Donation");
            try {
                List<String[]> rows = donationDAO.donorActivity(from, to);
                int active = 0;
                for (String[] row : rows) {
                    r.addRow((Object[]) row);
                    if (!"0".equals(row[5])) active++;
                }
                r.addSummary("Registered donors", rows.size());
                r.addSummary("Donors active in period", active);
            } catch (SQLException e) {
                throw new DataAccessException("Report failed.", e);
            }
            return r;
        }

        @Override public String getReportName() { return ReportType.DONOR_ACTIVITY.getLabel(); }
        @Override public String getDescription() { return "Donations per donor in the period (no contact details are exported)."; }
    }

    private class MonthlyStatsReport implements ReportGenerator {
        @Override
        public Report generate(LocalDate from, LocalDate to) throws LifeLinkException {
            Report r = new Report(getReportName() + scopeSuffix(), from, to,
                    "Month", "Donations", "Units Wasted");
            StatsService stats = new StatsService();
            Map<String, Integer> donations = stats.monthlyDonations(from, to, bankScope, null);
            Map<String, Integer> wastage = stats.monthlyWastage(from, to, bankScope, null);
            int td = 0, tw = 0;
            for (Map.Entry<String, Integer> e : donations.entrySet()) {
                int w = wastage.getOrDefault(e.getKey(), 0);
                r.addRow(e.getKey(), e.getValue(), w);
                td += e.getValue();
                tw += w;
            }
            r.addSummary("Total donations", td);
            r.addSummary("Total units wasted", tw);
            r.addSummary("Average donations / month", donations.isEmpty() ? "0" : String.format("%.1f", (double) td / donations.size()));
            return r;
        }

        @Override public String getReportName() { return ReportType.MONTHLY_STATISTICS.getLabel(); }
        @Override public String getDescription() { return "Month-by-month donations and wastage."; }
    }
}

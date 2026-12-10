package com.lifelink.controller;

import com.lifelink.enums.Feature;
import com.lifelink.enums.ReportType;
import com.lifelink.exception.LifeLinkException;
import com.lifelink.exception.ValidationException;
import com.lifelink.model.Report;
import com.lifelink.service.ReportService;

import java.io.File;
import java.time.LocalDate;

/** Report generation and CSV / TXT export. */
public class ReportController extends BaseController {

    private ReportService service() {
        return new ReportService(bankScope());
    }

    public Report generate(ReportType type, LocalDate from, LocalDate to) throws LifeLinkException {
        requirePermission(Feature.REPORTS);
        if (type == null) throw new ValidationException("Please choose a report.");
        if (from == null || to == null) throw new ValidationException("Please choose both dates.");
        if (from.isAfter(to)) throw new ValidationException("'From' date must be before 'To' date.");
        if (from.isBefore(to.minusYears(5))) throw new ValidationException("Please choose a period of at most 5 years.");
        return service().generate(type, from, to);
    }

    public String describe(ReportType type) {
        return service().getDescription(type);
    }

    public File export(Report report, File file, boolean csv) throws LifeLinkException {
        requirePermission(Feature.REPORTS);
        return service().export(report, file, csv);
    }
}

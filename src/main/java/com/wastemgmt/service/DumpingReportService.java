package com.wastemgmt.service;

import com.wastemgmt.dto.DumpingReportForm;
import com.wastemgmt.exception.ReportNotFoundException;
import com.wastemgmt.model.DumpingReport;
import com.wastemgmt.model.User;
import com.wastemgmt.repository.DumpingReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DumpingReportService {

    private final DumpingReportRepository reportRepository;
    private final UserService userService;

    public DumpingReportService(DumpingReportRepository reportRepository, UserService userService) {
        this.reportRepository = reportRepository;
        this.userService = userService;
    }

    @Transactional
    public DumpingReport submit(String reporterEmail, DumpingReportForm form) {
        User reporter = userService.getByEmail(reporterEmail);
        DumpingReport report = new DumpingReport(
                reporter,
                form.getLatitude(),
                form.getLongitude(),
                form.getDescription().trim());
        return reportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public List<DumpingReport> listForReporter(String reporterEmail) {
        User reporter = userService.getByEmail(reporterEmail);
        return reportRepository.findByReporterOrderByCreatedAtDesc(reporter);
    }

    @Transactional(readOnly = true)
    public List<DumpingReport> listAll() {
        return reportRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void verify(Long id) {
        findReport(id).verify();
    }

    @Transactional
    public void resolve(Long id) {
        findReport(id).resolve();
    }

    @Transactional
    public void reject(Long id) {
        findReport(id).reject();
    }

    /** All reports as CSV text (opens in Excel). */
    @Transactional(readOnly = true)
    public String exportCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append("Report ID,Date,Area,Reporter,Latitude,Longitude,Description,Status\n");
        for (DumpingReport r : reportRepository.findAllByOrderByCreatedAtDesc()) {
            csv.append(r.getId()).append(',')
                    .append(cell(r.getCreatedAt().toString())).append(',')
                    .append(cell(r.getArea().getFullName())).append(',')
                    .append(cell(r.getReporter().getFullName())).append(',')
                    .append(r.getLatitude()).append(',')
                    .append(r.getLongitude()).append(',')
                    .append(cell(r.getDescription())).append(',')
                    .append(cell(r.getStatus().getDisplayName())).append('\n');
        }
        return csv.toString();
    }

    /** Quotes a value for CSV and neutralises spreadsheet formulas such as =1+1. */
    private String cell(String value) {
        if (value == null) {
            return "";
        }
        String safe = value;
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) {
            safe = "'" + safe;
        }
        safe = safe.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private DumpingReport findReport(Long id) {
        return reportRepository.findById(id).orElseThrow(() -> new ReportNotFoundException(id));
    }
}

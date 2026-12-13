package com.carddemo.report;

import com.carddemo.batch.BatchJobService;
import com.carddemo.batch.BatchJobs;
import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.common.DateUtil;
import com.carddemo.domain.BatchReport;
import com.carddemo.report.ReportDtos.ReportRequest;
import com.carddemo.report.ReportDtos.ReportSubmission;
import com.carddemo.report.ReportDtos.ReportSummary;
import com.carddemo.repository.BatchReportRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Port of CORPT00C. Instead of writing the TRANREPT JCL to the JOBS TDQ (internal reader),
 * the CBTRN03C equivalent Spring Batch job is launched asynchronously with the date range.
 */
@Service
public class ReportService {

    private final BatchJobService batchJobService;
    private final BatchReportRepository reports;
    private final Clock clock;

    @Autowired
    public ReportService(BatchJobService batchJobService, BatchReportRepository reports) {
        this(batchJobService, reports, Clock.systemDefaultZone());
    }

    ReportService(BatchJobService batchJobService, BatchReportRepository reports, Clock clock) {
        this.batchJobService = batchJobService;
        this.reports = reports;
        this.clock = clock;
    }

    /** Returns {@code null} when the user answered 'N' (screen is cleared). */
    public ReportSubmission submit(ReportRequest r, String userId) {
        String type = r.reportType() == null ? "" : r.reportType().strip().toLowerCase(Locale.ROOT);
        LocalDate today = LocalDate.now(clock);
        String reportName;
        LocalDate start;
        LocalDate end;
        switch (type) {
            case "monthly" -> {
                reportName = "Monthly";
                start = today.withDayOfMonth(1);
                end = start.plusMonths(1).minusDays(1);
            }
            case "yearly" -> {
                reportName = "Yearly";
                start = LocalDate.of(today.getYear(), 1, 1);
                end = LocalDate.of(today.getYear(), 12, 31);
            }
            case "custom" -> {
                reportName = "Custom";
                LocalDate[] range = editCustomRange(r);
                start = range[0];
                end = range[1];
            }
            default -> throw BusinessException.badRequest("Select a report type to print report...", "reportType");
        }

        // SUBMIT-JOB-TO-INTRDR confirmation
        String confirm = r.confirm() == null ? "" : r.confirm().strip();
        if (confirm.isEmpty()) {
            throw BusinessException.badRequest("Please confirm to print the " + reportName + " report...", "confirm");
        }
        if (confirm.equalsIgnoreCase("N")) {
            return null;
        }
        if (!confirm.equalsIgnoreCase("Y")) {
            throw BusinessException.badRequest("\"" + confirm + "\" is not a valid value to confirm...", "confirm");
        }
        Long executionId = batchJobService.launchAsync(BatchJobs.TRANSACTION_REPORT, Map.of(
                "startDate", start.toString(), "endDate", end.toString(), "requestedBy", userId == null ? "" : userId,
                "reportName", reportName));
        return new ReportSubmission(reportName, start.toString(), end.toString(), executionId);
    }

    /** CORPT00C custom date edits (empty checks, numeric/range checks, then CSUTLDTC). */
    private LocalDate[] editCustomRange(ReportRequest r) {
        required(r.startMonth(), "Start Date - Month can NOT be empty...", "startMonth");
        required(r.startDay(), "Start Date - Day can NOT be empty...", "startDay");
        required(r.startYear(), "Start Date - Year can NOT be empty...", "startYear");
        required(r.endMonth(), "End Date - Month can NOT be empty...", "endMonth");
        required(r.endDay(), "End Date - Day can NOT be empty...", "endDay");
        required(r.endYear(), "End Date - Year can NOT be empty...", "endYear");

        // The legacy program keeps evaluating every edit and the last failing one wins.
        String message = null;
        String field = null;
        Integer sm = number(r.startMonth(), 2);
        Integer sd = number(r.startDay(), 2);
        Integer sy = number(r.startYear(), 4);
        Integer em = number(r.endMonth(), 2);
        Integer ed = number(r.endDay(), 2);
        Integer ey = number(r.endYear(), 4);
        if (sm == null || sm > 12) {
            message = "Start Date - Not a valid Month...";
            field = "startMonth";
        }
        if (sd == null || sd > 31) {
            message = "Start Date - Not a valid Day...";
            field = "startDay";
        }
        if (sy == null) {
            message = "Start Date - Not a valid Year...";
            field = "startYear";
        }
        if (em == null || em > 12) {
            message = "End Date - Not a valid Month...";
            field = "endMonth";
        }
        if (ed == null || ed > 31) {
            message = "End Date - Not a valid Day...";
            field = "endDay";
        }
        if (ey == null) {
            message = "End Date - Not a valid Year...";
            field = "endYear";
        }
        if (message != null) {
            throw BusinessException.badRequest(message, field);
        }
        String startIso = String.format("%04d-%02d-%02d", sy, sm, sd);
        String endIso = String.format("%04d-%02d-%02d", ey, em, ed);
        if (!DateUtil.validate(startIso, DateUtil.FORMAT_ISO).isAcceptable()) {
            throw BusinessException.badRequest("Start Date - Not a valid date...", "startMonth");
        }
        if (!DateUtil.validate(endIso, DateUtil.FORMAT_ISO).isAcceptable()) {
            throw BusinessException.badRequest("End Date - Not a valid date...", "endMonth");
        }
        return new LocalDate[] {LocalDate.parse(startIso), LocalDate.parse(endIso)};
    }

    public List<ReportSummary> list() {
        return reports.findTop50ByOrderByCreatedAtDescReportIdDesc().stream().map(ReportSummary::of).toList();
    }

    public BatchReport get(Long id) {
        return reports.findById(id).orElseThrow(() -> BusinessException.notFound("Report not found...", "reportId"));
    }

    private static void required(String value, String message, String field) {
        if (Cobol.isBlank(value)) {
            throw BusinessException.badRequest(message, field);
        }
    }

    /** FUNCTION NUMVAL-C into PIC 99 / 9999, then IS NUMERIC. */
    private static Integer number(String value, int digits) {
        if (!Cobol.isNumvalC(value)) {
            return null;
        }
        java.math.BigDecimal n = Cobol.numvalC(value);
        if (n.signum() < 0 || n.scale() > 0 && n.stripTrailingZeros().scale() > 0) {
            return null;
        }
        int v = n.intValue();
        return String.valueOf(v).length() > digits ? null : v;
    }
}

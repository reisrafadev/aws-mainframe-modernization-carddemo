package com.carddemo.report;

import com.carddemo.domain.BatchReport;
import java.time.LocalDateTime;

public final class ReportDtos {

    private ReportDtos() {
    }

    /** CORPT00 input: one of monthly / yearly / custom plus the custom date range and confirmation. */
    public record ReportRequest(String reportType, String startMonth, String startDay, String startYear,
                                String endMonth, String endDay, String endYear, String confirm) {
    }

    public record ReportSubmission(String reportName, String startDate, String endDate, Long jobExecutionId) {
    }

    public record ReportSummary(Long reportId, String jobName, String reportName, String fileName,
                                String contentType, Long jobExecutionId, String requestedBy,
                                LocalDateTime createdAt) {
        public static ReportSummary of(BatchReport r) {
            return new ReportSummary(r.getReportId(), r.getJobName(), r.getReportName(), r.getFileName(),
                    r.getContentType(), r.getJobExecutionId(), r.getRequestedBy(), r.getCreatedAt());
        }
    }
}

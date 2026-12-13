package com.carddemo.report;

import com.carddemo.common.ScreenResponse;
import com.carddemo.domain.BatchReport;
import com.carddemo.report.ReportDtos.ReportRequest;
import com.carddemo.report.ReportDtos.ReportSubmission;
import com.carddemo.report.ReportDtos.ReportSummary;
import com.carddemo.security.CurrentUser;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** CR00 / CORPT00C plus access to the produced report datasets. */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/transactions")
    public ResponseEntity<ScreenResponse<ReportSubmission>> submit(@RequestBody ReportRequest request,
                                                                   @AuthenticationPrincipal CurrentUser user) {
        ReportSubmission submission = reportService.submit(request, user == null ? null : user.userId());
        if (submission == null) {
            return ResponseEntity.ok(ScreenResponse.of(null));
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(ScreenResponse.success(submission,
                submission.reportName() + " report submitted for printing ..."));
    }

    @GetMapping
    public List<ReportSummary> list() {
        return reportService.list();
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<String> content(@PathVariable Long reportId) {
        BatchReport report = reportService.get(reportId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(report.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + report.getFileName() + "\"")
                .body(report.getContent());
    }
}

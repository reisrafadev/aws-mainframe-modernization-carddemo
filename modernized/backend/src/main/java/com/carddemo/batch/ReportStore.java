package com.carddemo.batch;

import com.carddemo.config.CardDemoProperties;
import com.carddemo.domain.BatchReport;
import com.carddemo.repository.BatchReportRepository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** Persists batch outputs (the GDG / SYSOUT datasets of the legacy jobs) to the database and the output dir. */
@Component
public class ReportStore {

    private final BatchReportRepository reports;
    private final Path outputDir;

    public ReportStore(BatchReportRepository reports, CardDemoProperties properties) {
        this.reports = reports;
        this.outputDir = Path.of(properties.batch().outputDir());
    }

    public BatchReport save(String jobName, String reportName, String fileName, String contentType, String content,
                            Long jobExecutionId, String requestedBy) {
        BatchReport report = new BatchReport();
        report.setJobName(jobName);
        report.setReportName(reportName);
        report.setFileName(fileName);
        report.setContentType(contentType);
        report.setContent(content);
        report.setJobExecutionId(jobExecutionId);
        report.setRequestedBy(requestedBy == null || requestedBy.isBlank() ? null : requestedBy);
        report.setCreatedAt(LocalDateTime.now());
        BatchReport saved = reports.save(report);
        try {
            Path dir = outputDir.resolve(jobName);
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(saved.getReportId() + "-" + fileName), content, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return saved;
    }
}

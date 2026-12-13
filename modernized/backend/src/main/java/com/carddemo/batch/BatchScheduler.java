package com.carddemo.batch;

import java.time.LocalDate;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Nightly / monthly cycle equivalent to the CA7 / Control-M schedules in app/scheduler:
 * validation and posting of daily transactions, the daily report, monthly interest and statements,
 * and weekly master file listings.
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(prefix = "carddemo.batch", name = "scheduling-enabled", havingValue = "true")
public class BatchScheduler {

    private static final Logger log = LoggerFactory.getLogger(BatchScheduler.class);

    private final BatchJobService jobs;

    public BatchScheduler(BatchJobService jobs) {
        this.jobs = jobs;
    }

    @Scheduled(cron = "${carddemo.batch.schedule.transaction-validation}")
    public void transactionValidation() {
        run(BatchJobs.TRANSACTION_VALIDATION, Map.of());
    }

    @Scheduled(cron = "${carddemo.batch.schedule.transaction-posting}")
    public void transactionPosting() {
        run(BatchJobs.TRANSACTION_POSTING, Map.of());
    }

    @Scheduled(cron = "${carddemo.batch.schedule.transaction-report}")
    public void transactionReport() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        run(BatchJobs.TRANSACTION_REPORT, Map.of("startDate", yesterday.toString(), "endDate", yesterday.toString(),
                "reportName", "Daily"));
    }

    @Scheduled(cron = "${carddemo.batch.schedule.interest-calculation}")
    public void interestCalculation() {
        run(BatchJobs.INTEREST_CALCULATION, Map.of("parmDate", LocalDate.now().toString()));
    }

    @Scheduled(cron = "${carddemo.batch.schedule.statements}")
    public void statements() {
        run(BatchJobs.STATEMENTS, Map.of());
    }

    @Scheduled(cron = "${carddemo.batch.schedule.account-reports}")
    public void accountReports() {
        run(BatchJobs.ACCOUNT_REPORTS, Map.of());
        run(BatchJobs.CUSTOMER_LOAD, Map.of("inputFile", "-"));
    }

    private void run(String job, Map<String, String> params) {
        try {
            var execution = jobs.launch(job, params);
            log.info("Scheduled job {} finished with {}", job, execution.exitCode());
        } catch (RuntimeException ex) {
            log.error("Scheduled job {} failed", job, ex);
        }
    }
}

package com.carddemo.batch;

import com.carddemo.domain.DailyTransaction;
import com.carddemo.repository.DailyTransactionRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/** Spring Batch job definitions replacing the CardDemo batch JCL (app/jcl) and programs (app/cbl/CB*). */
@Configuration
public class BatchJobConfig {

    private static final Logger log = LoggerFactory.getLogger(BatchJobConfig.class);
    private static final String TEXT = "text/plain";

    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;
    private final ReportStore reportStore;

    public BatchJobConfig(JobRepository jobRepository, PlatformTransactionManager tx, ReportStore reportStore) {
        this.jobRepository = jobRepository;
        this.tx = tx;
        this.reportStore = reportStore;
    }

    // ---------------------------------------------------------------- CBTRN01C
    @Bean
    public Job transactionValidationJob(TransactionPostingService service, DailyTransactionRepository daily) {
        Tasklet tasklet = (contribution, ctx) -> {
            String listing = service.validationListing(daily.findByStatusOrderByTranId(DailyTransaction.STATUS_PENDING));
            save(ctx, BatchJobs.TRANSACTION_VALIDATION, "CBTRN01C Daily transaction validation", "CBTRN01C.txt", TEXT,
                    listing);
            return RepeatStatus.FINISHED;
        };
        return new JobBuilder(BatchJobs.TRANSACTION_VALIDATION, jobRepository).incrementer(new RunIdIncrementer())
                .start(step("cbtrn01cValidateStep", tasklet)).build();
    }

    // ---------------------------------------------------------------- CBTRN02C
    @Bean
    @StepScope
    public ListItemReader<DailyTransaction> pendingDailyTransactionReader(DailyTransactionRepository daily) {
        return new ListItemReader<>(daily.findByStatusOrderByTranId(DailyTransaction.STATUS_PENDING));
    }

    @Bean
    public Job transactionPostingJob(ListItemReader<DailyTransaction> pendingDailyTransactionReader,
                                     TransactionPostingService service, DailyTransactionRepository daily) {
        // Items are validated and posted one by one inside the chunk transaction so that a posting
        // influences the overlimit check of the next record, as in the sequential COBOL loop.
        ItemWriter<DailyTransaction> writer = chunk -> {
            LocalDateTime now = LocalDateTime.now();
            for (DailyTransaction d : chunk) {
                service.process(d, now);
            }
        };
        Step post = new StepBuilder("cbtrn02cPostStep", jobRepository)
                .<DailyTransaction, DailyTransaction>chunk(50, tx)
                .reader(pendingDailyTransactionReader)
                .writer(writer)
                .build();
        Tasklet summary = (contribution, ctx) -> {
            long rejected = daily.countByStatus(DailyTransaction.STATUS_REJECTED);
            long posted = daily.countByStatus(DailyTransaction.STATUS_POSTED);
            StringBuilder out = new StringBuilder();
            out.append("TRANSACTIONS POSTED   :").append(String.format("%09d", posted)).append('\n');
            out.append("TRANSACTIONS REJECTED :").append(String.format("%09d", rejected)).append('\n');
            out.append("\nDALYREJS (rejected daily transactions)\n");
            for (DailyTransaction d : daily.findByStatusOrderByTranId(DailyTransaction.STATUS_REJECTED)) {
                out.append(String.format("%-16s %-16s %15s %04d %s%n", d.getTranId(), d.getCardNum(), d.getAmount(),
                        d.getRejectCode(), d.getRejectReason()));
            }
            save(ctx, BatchJobs.TRANSACTION_POSTING, "CBTRN02C Posting summary / DALYREJS", "CBTRN02C-DALYREJS.txt",
                    TEXT, out.toString());
            if (rejected > 0) {
                // IF WS-REJECT-COUNT > 0 MOVE 4 TO RETURN-CODE
                contribution.setExitStatus(new ExitStatus("COMPLETED_WITH_REJECTS"));
            }
            return RepeatStatus.FINISHED;
        };
        return new JobBuilder(BatchJobs.TRANSACTION_POSTING, jobRepository).incrementer(new RunIdIncrementer())
                .start(post).next(step("cbtrn02cSummaryStep", summary)).build();
    }

    // ---------------------------------------------------------------- CBTRN03C
    @Bean
    public Job transactionReportJob(TransactionReportService service) {
        Tasklet tasklet = (contribution, ctx) -> {
            var params = ctx.getStepContext().getJobParameters();
            LocalDate today = LocalDate.now();
            LocalDate start = parseDate(params.get("startDate"), today.withDayOfMonth(1));
            LocalDate end = parseDate(params.get("endDate"), today);
            String name = params.get("reportName") == null ? "Daily" : params.get("reportName").toString();
            String content = service.generate(start, end);
            save(ctx, BatchJobs.TRANSACTION_REPORT, name + " Transaction Report " + start + " to " + end,
                    "TRANREPT-" + start + "-" + end + ".txt", TEXT, content);
            return RepeatStatus.FINISHED;
        };
        return new JobBuilder(BatchJobs.TRANSACTION_REPORT, jobRepository).incrementer(new RunIdIncrementer())
                .start(step("cbtrn03cReportStep", tasklet)).build();
    }

    // ---------------------------------------------------------------- CBACT04C
    @Bean
    public Job interestCalculationJob(InterestCalculationService service) {
        Tasklet tasklet = (contribution, ctx) -> {
            var params = ctx.getStepContext().getJobParameters();
            LocalDate parmDate = parseDate(params.get("parmDate"), LocalDate.now());
            InterestCalculationService.Result result = service.run(parmDate);
            String summary = result.listing() + String.format(
                    "RECORDS READ: %d%nINTEREST TRANSACTIONS WRITTEN: %d%nACCOUNTS UPDATED: %d%nTOTAL INTEREST: %s%n",
                    result.recordsRead(), result.interestTransactions(), result.accountsUpdated(),
                    result.totalInterest());
            save(ctx, BatchJobs.INTEREST_CALCULATION, "CBACT04C Interest calculation " + parmDate,
                    "CBACT04C-" + parmDate + ".txt", TEXT, summary);
            return RepeatStatus.FINISHED;
        };
        return new JobBuilder(BatchJobs.INTEREST_CALCULATION, jobRepository).incrementer(new RunIdIncrementer())
                .start(step("cbact04cInterestStep", tasklet)).build();
    }

    // ---------------------------------------------------------------- CBSTM03A / CBSTM03B
    @Bean
    public Job statementJob(StatementService service) {
        Tasklet tasklet = (contribution, ctx) -> {
            StatementService.Statements statements = service.generate();
            save(ctx, BatchJobs.STATEMENTS, "CBSTM03A Account statements (text)", "STATEMNT.txt", TEXT,
                    statements.text());
            save(ctx, BatchJobs.STATEMENTS, "CBSTM03A Account statements (HTML)", "STATEMNT.html", "text/html",
                    statements.html());
            return RepeatStatus.FINISHED;
        };
        return new JobBuilder(BatchJobs.STATEMENTS, jobRepository).incrementer(new RunIdIncrementer())
                .start(step("cbstm03aStatementStep", tasklet)).build();
    }

    // ---------------------------------------------------------------- CBACT01C / 02C / 03C
    @Bean
    public Job accountReportJob(ListingService listings) {
        return new JobBuilder(BatchJobs.ACCOUNT_REPORTS, jobRepository).incrementer(new RunIdIncrementer())
                .start(step("cbact01cAccountStep", (c, ctx) -> {
                    save(ctx, BatchJobs.ACCOUNT_REPORTS, "CBACT01C Account file listing", "CBACT01C.txt", TEXT,
                            listings.accounts());
                    return RepeatStatus.FINISHED;
                }))
                .next(step("cbact02cCardStep", (c, ctx) -> {
                    save(ctx, BatchJobs.ACCOUNT_REPORTS, "CBACT02C Card file listing", "CBACT02C.txt", TEXT,
                            listings.cards());
                    return RepeatStatus.FINISHED;
                }))
                .next(step("cbact03cXrefStep", (c, ctx) -> {
                    save(ctx, BatchJobs.ACCOUNT_REPORTS, "CBACT03C Card cross reference listing", "CBACT03C.txt",
                            TEXT, listings.xrefs());
                    return RepeatStatus.FINISHED;
                }))
                .build();
    }

    // ---------------------------------------------------------------- CBCUS01C
    @Bean
    public Job customerLoadJob(CustomerLoadService loader, ListingService listings,
                               @Value("${carddemo.import.ascii-dir}") String asciiDir) {
        Tasklet load = (contribution, ctx) -> {
            Object input = ctx.getStepContext().getJobParameters().get("inputFile");
            Path file = input == null ? Path.of(asciiDir, "custdata.txt") : Path.of(input.toString());
            if (Files.exists(file)) {
                int count = loader.load(file);
                contribution.incrementWriteCount(count);
                log.info("CBCUS01C loaded {} customer records from {}", count, file);
            } else {
                log.info("CBCUS01C input file {} not found, listing only", file);
            }
            return RepeatStatus.FINISHED;
        };
        Tasklet list = (contribution, ctx) -> {
            save(ctx, BatchJobs.CUSTOMER_LOAD, "CBCUS01C Customer file listing", "CBCUS01C.txt", TEXT,
                    listings.customers());
            return RepeatStatus.FINISHED;
        };
        return new JobBuilder(BatchJobs.CUSTOMER_LOAD, jobRepository).incrementer(new RunIdIncrementer())
                .start(step("cbcus01cLoadStep", load)).next(step("cbcus01cListStep", list)).build();
    }

    private Step step(String name, Tasklet tasklet) {
        return new StepBuilder(name, jobRepository).tasklet(tasklet, tx).listener(new StepExecutionListener() {
            @Override
            public ExitStatus afterStep(StepExecution stepExecution) {
                return stepExecution.getExitStatus();
            }
        }).build();
    }

    private void save(ChunkContext ctx, String job, String name, String file, String type, String content) {
        var params = ctx.getStepContext().getJobParameters();
        Object requestedBy = params.get("requestedBy");
        Long executionId = ctx.getStepContext().getStepExecution().getJobExecutionId();
        reportStore.save(job, name, file, type, content, executionId, requestedBy == null ? null : requestedBy.toString());
    }

    private static LocalDate parseDate(Object value, LocalDate fallback) {
        return value == null || value.toString().isBlank() ? fallback : LocalDate.parse(value.toString());
    }
}

package com.carddemo.batch;

import com.carddemo.common.BusinessException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.stereotype.Service;

/** Launches the batch jobs synchronously (scheduler, import) or asynchronously (online submissions). */
@Service
public class BatchJobService {

    public record JobInfo(String name, String legacyPrograms, String description) {
    }

    public record ExecutionView(Long executionId, String jobName, String status, String exitCode,
                                LocalDateTime startTime, LocalDateTime endTime, Map<String, String> parameters) {
        static ExecutionView of(JobExecution e) {
            Map<String, String> params = new java.util.LinkedHashMap<>();
            e.getJobParameters().getParameters().forEach((k, v) -> params.put(k, String.valueOf(v.getValue())));
            return new ExecutionView(e.getId(), e.getJobInstance().getJobName(), e.getStatus().name(),
                    e.getExitStatus().getExitCode(), e.getStartTime(), e.getEndTime(), params);
        }
    }

    public static final List<JobInfo> JOBS = List.of(
            new JobInfo(BatchJobs.TRANSACTION_VALIDATION, "CBTRN01C", "Validate pending daily transactions"),
            new JobInfo(BatchJobs.TRANSACTION_POSTING, "CBTRN02C", "Post daily transactions (POSTTRAN)"),
            new JobInfo(BatchJobs.TRANSACTION_REPORT, "CBTRN03C", "Transaction detail report (TRANREPT)"),
            new JobInfo(BatchJobs.INTEREST_CALCULATION, "CBACT04C", "Interest calculation (INTCALC)"),
            new JobInfo(BatchJobs.STATEMENTS, "CBSTM03A, CBSTM03B", "Account statements text/HTML (CREASTMT)"),
            new JobInfo(BatchJobs.ACCOUNT_REPORTS, "CBACT01C, CBACT02C, CBACT03C", "Account, card and xref listings"),
            new JobInfo(BatchJobs.CUSTOMER_LOAD, "CBCUS01C", "Customer file load and listing (READCUST)"));

    private final Map<String, Job> jobs;
    private final JobLauncher syncLauncher;
    private final TaskExecutorJobLauncher asyncLauncher;
    private final JobExplorer explorer;

    public BatchJobService(List<Job> jobList, JobLauncher jobLauncher, JobRepository jobRepository,
                           JobExplorer explorer) throws Exception {
        this.jobs = new java.util.HashMap<>();
        jobList.forEach(j -> jobs.put(j.getName(), j));
        this.syncLauncher = jobLauncher;
        this.explorer = explorer;
        this.asyncLauncher = new TaskExecutorJobLauncher();
        this.asyncLauncher.setJobRepository(jobRepository);
        SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor("carddemo-batch-");
        this.asyncLauncher.setTaskExecutor(executor);
        this.asyncLauncher.afterPropertiesSet();
    }

    public List<JobInfo> list() {
        return JOBS;
    }

    public ExecutionView launch(String jobName, Map<String, String> params) {
        return ExecutionView.of(run(syncLauncher, jobName, params));
    }

    public Long launchAsync(String jobName, Map<String, String> params) {
        return run(asyncLauncher, jobName, params).getId();
    }

    public List<ExecutionView> recentExecutions() {
        return jobs.keySet().stream()
                .flatMap(name -> explorer.getJobInstances(name, 0, 10).stream())
                .flatMap(instance -> explorer.getJobExecutions(instance).stream())
                .sorted(Comparator.comparing(JobExecution::getId).reversed())
                .limit(50)
                .map(ExecutionView::of)
                .toList();
    }

    public ExecutionView execution(Long id) {
        JobExecution e = explorer.getJobExecution(id);
        if (e == null) {
            throw BusinessException.notFound("Job execution not found", "executionId");
        }
        return ExecutionView.of(e);
    }

    private JobExecution run(JobLauncher launcher, String jobName, Map<String, String> params) {
        Job job = jobs.get(jobName);
        if (job == null) {
            throw BusinessException.notFound("Unknown batch job " + jobName, "jobName");
        }
        JobParametersBuilder builder = new JobParametersBuilder();
        params.forEach(builder::addString);
        builder.addLong("run.ts", System.currentTimeMillis());
        JobParameters jobParameters = builder.toJobParameters();
        try {
            return launcher.run(job, jobParameters);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to launch " + jobName + ": " + ex.getMessage(), ex);
        }
    }
}

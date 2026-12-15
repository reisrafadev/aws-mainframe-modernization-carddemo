package com.carddemo.batch;

import com.carddemo.batch.BatchJobService.ExecutionView;
import com.carddemo.batch.BatchJobService.JobInfo;
import com.carddemo.security.CurrentUser;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Admin operations on the batch jobs (manual submission, like submitting the JCL from TSO). */
@RestController
@RequestMapping("/api/batch")
public class BatchController {

    private final BatchJobService jobs;

    public BatchController(BatchJobService jobs) {
        this.jobs = jobs;
    }

    @GetMapping("/jobs")
    public List<JobInfo> list() {
        return jobs.list();
    }

    @PostMapping("/jobs/{jobName}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> run(@PathVariable String jobName,
                                   @RequestBody(required = false) Map<String, String> params,
                                   @AuthenticationPrincipal CurrentUser user) {
        Map<String, String> p = new HashMap<>(params == null ? Map.of() : params);
        if (user != null) {
            p.put("requestedBy", user.userId());
        }
        Long id = jobs.launchAsync(jobName, p);
        return Map.of("executionId", id, "jobName", jobName);
    }

    @GetMapping("/executions")
    public List<ExecutionView> executions() {
        return jobs.recentExecutions();
    }

    @GetMapping("/executions/{id}")
    public ExecutionView execution(@PathVariable Long id) {
        return jobs.execution(id);
    }
}

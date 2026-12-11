package com.sanjay.javapulse.api;

import com.sanjay.javapulse.application.JobExecutionService;
import com.sanjay.javapulse.application.JobSnapshot;
import com.sanjay.javapulse.domain.JobPriority;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {
    private final JobExecutionService jobs;

    public JobController(JobExecutionService jobs) {
        this.jobs = jobs;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public JobSnapshot create(@Valid @RequestBody CreateJobRequest request) {
        return jobs.submit(
                request.name(),
                request.description(),
                request.handler(),
                request.payload() == null ? Map.of() : request.payload(),
                request.priority() == null ? JobPriority.NORMAL : request.priority(),
                request.maxAttempts() == null ? 3 : request.maxAttempts()
        );
    }

    @GetMapping
    public List<JobSnapshot> list() {
        return jobs.findAll();
    }

    @GetMapping("/{id}")
    public JobSnapshot get(@PathVariable UUID id) {
        return jobs.findById(id);
    }

    @PostMapping("/{id}/cancel")
    public JobSnapshot cancel(@PathVariable UUID id) {
        return jobs.cancel(id);
    }

    @PostMapping("/{id}/retry")
    public JobSnapshot retry(@PathVariable UUID id) {
        return jobs.retry(id);
    }
}

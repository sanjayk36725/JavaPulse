package com.sanjay.javapulse.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Snapshot of one attempt to execute a job definition.
 */
public record JobExecution(
        UUID id,
        UUID jobId,
        JobStatus status,
        int attemptNumber,
        Instant queuedAt,
        Instant startedAt,
        Instant completedAt,
        String errorMessage
) {
    public JobExecution {
        id = id == null ? UUID.randomUUID() : id;

        if (jobId == null) {
            throw new IllegalArgumentException("jobId is required");
        }
        if (status == null) {
            throw new IllegalArgumentException("Job status is required");
        }
        if (attemptNumber < 1) {
            throw new IllegalArgumentException("attemptNumber must be at least 1");
        }

        queuedAt = queuedAt == null ? Instant.now() : queuedAt;
    }

    public static JobExecution queued(UUID jobId, int attemptNumber) {
        return new JobExecution(
                null,
                jobId,
                JobStatus.QUEUED,
                attemptNumber,
                null,
                null,
                null,
                null
        );
    }
}

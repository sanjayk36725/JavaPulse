package com.sanjay.javapulse.application;

import com.sanjay.javapulse.domain.JobPriority;
import com.sanjay.javapulse.domain.JobStatus;

import java.time.Instant;
import java.util.UUID;

/** Read-only view returned by the job management API. */
public record JobSnapshot(
        UUID id,
        String name,
        String description,
        String handler,
        JobPriority priority,
        JobStatus status,
        int attempt,
        int maxAttempts,
        Instant createdAt,
        Instant startedAt,
        Instant completedAt,
        String result,
        String error
) { }

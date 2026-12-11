package com.sanjay.javapulse.domain;

/**
 * Lifecycle states for a job execution.
 */
public enum JobStatus {
    QUEUED,
    RUNNING,
    RETRY_WAIT,
    SUCCEEDED,
    FAILED,
    CANCELLED
}

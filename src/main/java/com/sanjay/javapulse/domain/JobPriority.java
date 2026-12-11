package com.sanjay.javapulse.domain;

/**
 * Higher-priority jobs should be selected before lower-priority jobs
 * when they are otherwise eligible to run.
 */
public enum JobPriority {
    LOW,
    NORMAL,
    HIGH,
    CRITICAL
}

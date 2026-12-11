package com.sanjay.javapulse.infrastructure.persistence;

import com.sanjay.javapulse.application.JobSnapshot;
import com.sanjay.javapulse.domain.JobPriority;
import com.sanjay.javapulse.domain.JobStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "jobs", indexes = {
        @Index(name = "idx_jobs_status_created", columnList = "status, created_at")
})
public class JobEntity {
    @Id
    private UUID id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(length = 500)
    private String description;
    @Column(nullable = false, length = 80)
    private String handler;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobPriority priority;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatus status;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> payload;
    @Column(nullable = false)
    private int attempt;
    @Column(nullable = false)
    private int maxAttempts;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column(length = 4000)
    private String result;
    @Column(length = 2000)
    private String error;

    protected JobEntity() { }

    public JobEntity(UUID id, String name, String description, String handler,
                     JobPriority priority, JobStatus status, Map<String, Object> payload,
                     int attempt, int maxAttempts, Instant createdAt, Instant startedAt,
                     Instant completedAt, String result, String error) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.handler = handler;
        this.priority = priority;
        this.status = status;
        this.payload = payload;
        this.attempt = attempt;
        this.maxAttempts = maxAttempts;
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.result = result;
        this.error = error;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getHandler() { return handler; }
    public JobPriority getPriority() { return priority; }
    public JobStatus getStatus() { return status; }
    public Map<String, Object> getPayload() { return payload == null ? Map.of() : payload; }
    public int getAttempt() { return attempt; }
    public int getMaxAttempts() { return maxAttempts; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public String getResult() { return result; }
    public String getError() { return error; }
}

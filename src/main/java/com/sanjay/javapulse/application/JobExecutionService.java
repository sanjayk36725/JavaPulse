package com.sanjay.javapulse.application;

import com.sanjay.javapulse.domain.JobDefinition;
import com.sanjay.javapulse.domain.JobPriority;
import com.sanjay.javapulse.domain.JobStatus;
import com.sanjay.javapulse.infrastructure.persistence.JobEntity;
import com.sanjay.javapulse.infrastructure.persistence.JobJpaRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory execution engine for the first runnable JavaPulse milestone.
 * Queue ordering is priority-first and FIFO within the same priority.
 */
@Service
public class JobExecutionService {
    private final JobHandlerRegistry handlers;
    private final JobJpaRepository repository;
    private final Map<UUID, JobRecord> jobs = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    private final PriorityBlockingQueue<QueuedJob> queue = new PriorityBlockingQueue<>(
            32,
            Comparator.<QueuedJob>comparingInt(item -> item.priority().ordinal()).reversed()
                    .thenComparingLong(QueuedJob::sequence)
    );

    private final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();
    private final ScheduledExecutorService retryScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "javapulse-retry-scheduler");
        thread.setDaemon(true);
        return thread;
    });

    private volatile boolean running = true;
    private Thread dispatcher;

    public JobExecutionService(JobHandlerRegistry handlers, JobJpaRepository repository) {
        this.handlers = handlers;
        this.repository = repository;
    }

    @PostConstruct
    void start() {
        repository.findAll().forEach(entity -> {
            JobRecord record = new JobRecord(entity);
            if (record.status == JobStatus.QUEUED || record.status == JobStatus.RUNNING
                    || record.status == JobStatus.RETRY_WAIT) {
                record.status = JobStatus.QUEUED;
                persist(record);
                jobs.put(entity.getId(), record);
                enqueue(record);
            } else {
                jobs.put(entity.getId(), record);
            }
        });
        dispatcher = Thread.ofVirtual().name("javapulse-dispatcher").start(() -> {
            while (running) {
                try {
                    QueuedJob queued = queue.take();
                    workers.submit(() -> execute(queued.jobId()));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    public JobSnapshot submit(String name, String description, String handler,
                              Map<String, Object> payload, JobPriority priority, int maxAttempts) {
        if (!handlers.contains(handler)) {
            throw new IllegalArgumentException("Unknown handler: " + handler);
        }
        JobDefinition definition = JobDefinition.create(name, description, payload, priority, maxAttempts);
        JobRecord record = new JobRecord(definition, handler);
        jobs.put(definition.id(), record);
        persist(record);
        enqueue(record);
        return record.snapshot();
    }

    public List<JobSnapshot> findAll() {
        return jobs.values().stream()
                .map(JobRecord::snapshot)
                .sorted(Comparator.comparing(JobSnapshot::createdAt).reversed())
                .toList();
    }

    public JobSnapshot findById(UUID id) {
        JobRecord record = jobs.get(id);
        if (record == null) {
            throw new JobNotFoundException(id);
        }
        return record.snapshot();
    }

    public JobSnapshot cancel(UUID id) {
        JobRecord record = jobs.get(id);
        if (record == null) {
            throw new JobNotFoundException(id);
        }
        synchronized (record) {
            if (record.status == JobStatus.QUEUED || record.status == JobStatus.RETRY_WAIT) {
                record.status = JobStatus.CANCELLED;
                record.completedAt = Instant.now();
                persist(record);
            } else if (record.status == JobStatus.RUNNING) {
                throw new IllegalStateException("A running job cannot be cancelled in this version");
            }
        }
        return record.snapshot();
    }

    public JobSnapshot retry(UUID id) {
        JobRecord record = jobs.get(id);
        if (record == null) {
            throw new JobNotFoundException(id);
        }
        synchronized (record) {
            if (record.status != JobStatus.FAILED) {
                throw new IllegalStateException("Only failed jobs can be retried manually");
            }
            record.status = JobStatus.QUEUED;
            record.attempt = 0;
            record.startedAt = null;
            record.completedAt = null;
            record.result = null;
            record.error = null;
            persist(record);
        }
        enqueue(record);
        return record.snapshot();
    }

    private void enqueue(JobRecord record) {
        queue.offer(new QueuedJob(record.definition.id(), record.definition.priority(),
                sequence.getAndIncrement()));
    }

    private void execute(UUID id) {
        JobRecord record = jobs.get(id);
        if (record == null) return;

        synchronized (record) {
            if (record.status == JobStatus.CANCELLED || record.status == JobStatus.SUCCEEDED
                    || record.status == JobStatus.FAILED) return;
            record.status = JobStatus.RUNNING;
            record.attempt++;
            if (record.startedAt == null) record.startedAt = Instant.now();
            persist(record);
        }

        try {
            String result = handlers.getRequired(record.handler).execute(record.definition.payload());
            synchronized (record) {
                record.result = result;
                record.status = JobStatus.SUCCEEDED;
                record.completedAt = Instant.now();
                record.error = null;
                persist(record);
            }
        } catch (Exception failure) {
            synchronized (record) {
                record.error = failure.getMessage() == null ? failure.getClass().getSimpleName()
                        : failure.getMessage();
                if (record.attempt < record.definition.maxAttempts()) {
                    record.status = JobStatus.RETRY_WAIT;
                    long delaySeconds = Math.min(30L, 1L << Math.min(record.attempt - 1, 5));
                    retryScheduler.schedule(() -> {
                        synchronized (record) {
                            if (record.status != JobStatus.RETRY_WAIT) return;
                            record.status = JobStatus.QUEUED;
                            persist(record);
                        }
                        enqueue(record);
                    }, delaySeconds, TimeUnit.SECONDS);
                } else {
                    record.status = JobStatus.FAILED;
                    record.completedAt = Instant.now();
                }
                persist(record);
            }
        }
    }

    private void persist(JobRecord record) {
        repository.save(record.toEntity());
    }

    @PreDestroy
    void stop() {
        running = false;
        if (dispatcher != null) dispatcher.interrupt();
        workers.shutdown();
        retryScheduler.shutdown();
    }

    private record QueuedJob(UUID jobId, JobPriority priority, long sequence) { }

    private static final class JobRecord {
        private final JobDefinition definition;
        private final String handler;
        private JobStatus status = JobStatus.QUEUED;
        private int attempt;
        private Instant startedAt;
        private Instant completedAt;
        private String result;
        private String error;

        private JobRecord(JobDefinition definition, String handler) {
            this.definition = definition;
            this.handler = handler;
        }

        private JobRecord(JobEntity entity) {
            this.definition = new JobDefinition(entity.getId(), entity.getName(),
                    entity.getDescription(), entity.getPayload(), entity.getPriority(),
                    entity.getMaxAttempts(), entity.getCreatedAt());
            this.handler = entity.getHandler();
            this.status = entity.getStatus();
            this.attempt = entity.getAttempt();
            this.startedAt = entity.getStartedAt();
            this.completedAt = entity.getCompletedAt();
            this.result = entity.getResult();
            this.error = entity.getError();
        }

        private JobEntity toEntity() {
            return new JobEntity(definition.id(), definition.name(), definition.description(),
                    handler, definition.priority(), status, definition.payload(), attempt,
                    definition.maxAttempts(), definition.createdAt(), startedAt, completedAt,
                    result, error);
        }

        private synchronized JobSnapshot snapshot() {
            return new JobSnapshot(definition.id(), definition.name(), definition.description(),
                    handler, definition.priority(), status, attempt, definition.maxAttempts(),
                    definition.createdAt(), startedAt, completedAt, result, error);
        }
    }
}

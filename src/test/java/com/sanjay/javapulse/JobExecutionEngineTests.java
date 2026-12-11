package com.sanjay.javapulse;

import com.sanjay.javapulse.application.JobExecutionService;
import com.sanjay.javapulse.application.JobSnapshot;
import com.sanjay.javapulse.domain.JobPriority;
import com.sanjay.javapulse.domain.JobStatus;
import com.sanjay.javapulse.infrastructure.persistence.JobJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@ActiveProfiles("test")
class JobExecutionEngineTests {

    @Autowired
    private JobExecutionService jobs;

    @Autowired
    private JobJpaRepository jobRepository;

    @Test
    void echoJobEventuallySucceedsAndStoresItsResult() {
        JobSnapshot submitted = jobs.submit(
                "Engine success test",
                "Verifies asynchronous execution",
                "echo",
                Map.of("message", "engine-test-result"),
                JobPriority.HIGH,
                1
        );

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            JobSnapshot completed = jobs.findById(submitted.id());
            assertThat(completed.status()).isEqualTo(JobStatus.SUCCEEDED);
            assertThat(completed.attempt()).isEqualTo(1);
            assertThat(completed.result()).isEqualTo("engine-test-result");
            assertThat(completed.completedAt()).isNotNull();
        });
    }

    @Test
    void failingJobStopsAfterConfiguredMaximumAttempts() {
        JobSnapshot submitted = jobs.submit(
                "Engine retry test",
                "Verifies bounded retries",
                "simulate-failure",
                Map.of(),
                JobPriority.NORMAL,
                2
        );

        await().atMost(Duration.ofSeconds(8)).untilAsserted(() -> {
            JobSnapshot failed = jobs.findById(submitted.id());
            assertThat(failed.status()).isEqualTo(JobStatus.FAILED);
            assertThat(failed.attempt()).isEqualTo(2);
            assertThat(failed.error()).contains("intentionally");
            assertThat(failed.completedAt()).isNotNull();
        });
    }

    @Test
    void failedJobCanBeManuallyRetried() {
        JobSnapshot submitted = jobs.submit(
                "Engine manual retry test",
                "Verifies manual retry of a terminal failure",
                "simulate-failure",
                Map.of(),
                JobPriority.NORMAL,
                1
        );

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(jobs.findById(submitted.id()).status()).isEqualTo(JobStatus.FAILED));

        JobSnapshot retried = jobs.retry(submitted.id());
        assertThat(retried.status()).isIn(JobStatus.QUEUED, JobStatus.RUNNING);

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            JobSnapshot failedAgain = jobs.findById(submitted.id());
            assertThat(failedAgain.status()).isEqualTo(JobStatus.FAILED);
            assertThat(failedAgain.attempt()).isEqualTo(1);
        });
    }

    @Test
    void submittedJobIsStoredInTheDatabase() {
        JobSnapshot submitted = jobs.submit(
                "Persistence test",
                "Verifies durable job record",
                "echo",
                Map.of("message", "persisted"),
                JobPriority.NORMAL,
                1
        );

        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(jobRepository.findById(submitted.id())).isPresent());
        assertThat(jobRepository.findById(submitted.id()).orElseThrow().getName())
                .isEqualTo("Persistence test");
    }

    @Test
    void unknownJobIdentifierReturnsNotFound() {
        UUID unknownId = UUID.randomUUID();

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> jobs.findById(unknownId))
                .isInstanceOf(com.sanjay.javapulse.application.JobNotFoundException.class);
    }
}

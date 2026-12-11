package com.sanjay.javapulse.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable description of work that can be scheduled for execution.
 * A definition is separate from each attempt to execute that work.
 */
public record JobDefinition(
        UUID id,
        String name,
        String description,
        Map<String, Object> payload,
        JobPriority priority,
        int maxAttempts,
        Instant createdAt
) {
    public JobDefinition {
        id = id == null ? UUID.randomUUID() : id;

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Job name must not be blank");
        }
        name = name.trim();

        payload = payload == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(payload));
        priority = Objects.requireNonNull(priority, "Job priority is required");

        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }

        createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public static JobDefinition create(
            String name,
            String description,
            Map<String, Object> payload,
            JobPriority priority,
            int maxAttempts
    ) {
        return new JobDefinition(
                null,
                name,
                description,
                payload,
                priority,
                maxAttempts,
                null
        );
    }
}

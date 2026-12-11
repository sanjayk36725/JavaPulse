package com.sanjay.javapulse.api;

import com.sanjay.javapulse.domain.JobPriority;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record CreateJobRequest(
        @NotBlank String name,
        String description,
        @NotBlank String handler,
        Map<String, Object> payload,
        JobPriority priority,
        @Min(1) @Max(10) Integer maxAttempts
) { }

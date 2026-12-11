package com.sanjay.javapulse.infrastructure;

import com.sanjay.javapulse.application.JobHandler;
import com.sanjay.javapulse.application.JobHandlerRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;
import java.util.Map;

@Configuration
public class DemoJobHandlers {
    @Bean
    JobHandlerRegistry jobHandlerRegistry() {
        return new JobHandlerRegistry(Map.of(
                "echo", payload -> String.valueOf(payload.getOrDefault("message", "Hello from JavaPulse")),
                "uppercase", payload -> String.valueOf(payload.getOrDefault("text", "")).toUpperCase(Locale.ROOT),
                "simulate-failure", payload -> {
                    throw new IllegalStateException("This handler fails intentionally for retry demonstration");
                }
        ));
    }
}

package com.sanjay.javapulse.application;

import java.util.Map;

/** Executes one registered type of job. Implementations should be thread-safe. */
@FunctionalInterface
public interface JobHandler {
    String execute(Map<String, Object> payload) throws Exception;
}

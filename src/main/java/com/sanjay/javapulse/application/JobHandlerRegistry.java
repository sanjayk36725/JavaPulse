package com.sanjay.javapulse.application;

import java.util.Map;

/** Immutable registry of supported job handler implementations. */
public final class JobHandlerRegistry {
    private final Map<String, JobHandler> handlers;

    public JobHandlerRegistry(Map<String, JobHandler> handlers) {
        this.handlers = Map.copyOf(handlers);
    }

    public boolean contains(String name) {
        return handlers.containsKey(name);
    }

    public JobHandler getRequired(String name) {
        JobHandler handler = handlers.get(name);
        if (handler == null) {
            throw new IllegalArgumentException("Unknown handler: " + name);
        }
        return handler;
    }
}

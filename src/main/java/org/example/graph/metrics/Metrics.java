package org.example.graph.metrics;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple metrics collector: counters and timing.
 */
public class Metrics {
    private final Map<String, Long> counters = new HashMap<>();
    private long startTime = 0;
    private long elapsedNanos = 0;

    public void startTimer() {
        startTime = System.nanoTime();
    }

    public void stopTimer() {
        if (startTime != 0) {
            elapsedNanos += System.nanoTime() - startTime;
            startTime = 0;
        }
    }

    public long getElapsedNanos() {
        return elapsedNanos;
    }

    public void incrementCounter(String name) {
        counters.put(name, counters.getOrDefault(name, 0L) + 1);
    }

    public void addCounter(String name, long v) {
        counters.put(name, counters.getOrDefault(name, 0L) + v);
    }

    public long getCounter(String name) {
        return counters.getOrDefault(name, 0L);
    }

    public Map<String, Long> allCounters() {
        return new HashMap<>(counters);
    }
}


package com.sit.ipmanager.application.monitoring;

import com.sit.ipmanager.core.model.Subnet;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Periodically executes {@link MonitoringService#runMonitoringCycle(Subnet)} on a
 * daemon background thread while the interactive CLI is running.
 */
public class BackgroundMonitorScheduler implements AutoCloseable {

    private final MonitoringService monitoringService;
    private final Subnet subnet;
    private final Duration interval;
    private final AtomicReference<MonitoringService.CycleSummary> latestSummary = new AtomicReference<>();
    private ScheduledExecutorService scheduler;

    public BackgroundMonitorScheduler(MonitoringService monitoringService, Subnet subnet, Duration interval) {
        this.monitoringService = Objects.requireNonNull(monitoringService, "monitoringService must not be null");
        this.subnet = Objects.requireNonNull(subnet, "subnet must not be null");
        this.interval = Objects.requireNonNull(interval, "interval must not be null");
        if (interval.isNegative() || interval.isZero()) {
            throw new IllegalArgumentException("interval must be positive");
        }
    }

    public synchronized void start() {
        if (scheduler != null) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "background-subnet-monitor");
            t.setDaemon(true);
            return t;
        });
        long periodMillis = Math.max(1000L, interval.toMillis());
        scheduler.scheduleWithFixedDelay(this::runSafeCycle, periodMillis, periodMillis, TimeUnit.MILLISECONDS);
    }

    private void runSafeCycle() {
        try {
            latestSummary.set(monitoringService.runMonitoringCycle(subnet));
        } catch (Exception ignored) {
            // Keep scheduler alive across transient network probe errors
        }
    }

    public Optional<MonitoringService.CycleSummary> getLatestSummary() {
        return Optional.ofNullable(latestSummary.get());
    }

    public synchronized boolean isRunning() {
        return scheduler != null && !scheduler.isShutdown();
    }

    @Override
    public synchronized void close() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }
}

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
 * Runs network monitoring automatically at regular time intervals in the
 * background.
 *
 * <p>This class uses a separate daemon thread to execute monitoring cycles
 * through {@link MonitoringService#runMonitoringCycle(Subnet)}. It keeps the
 * most recent monitoring result so that other parts of the application can
 * access it without waiting for another monitoring cycle.
 *
 * <p>The scheduler can be started, checked for its running status, and stopped
 * when monitoring is no longer needed. It also handles temporary errors during
 * monitoring without stopping the background scheduler.
 */
public class BackgroundMonitorScheduler implements AutoCloseable {

    private final MonitoringService monitoringService;
    private final Subnet subnet;
    private final Duration interval;
    private final AtomicReference<MonitoringService.CycleSummary> latestSummary = new AtomicReference<>();
    private ScheduledExecutorService scheduler;

    /**
     * Creates a background monitoring scheduler for a specific subnet.
     *
     * <p>The scheduler uses the provided monitoring service to perform
     * monitoring cycles at the specified interval. The interval must be
     * greater than zero.
     *
     * @param monitoringService the service responsible for performing
     *                          monitoring cycles
     * @param subnet the subnet that will be monitored
     * @param interval the time to wait between monitoring cycles
     * @throws NullPointerException if the monitoring service, subnet, or
     *                              interval is null
     * @throws IllegalArgumentException if the interval is zero or negative
     */
    public BackgroundMonitorScheduler(MonitoringService monitoringService, Subnet subnet, Duration interval) {
        this.monitoringService = Objects.requireNonNull(monitoringService, "monitoringService must not be null");
        this.subnet = Objects.requireNonNull(subnet, "subnet must not be null");
        this.interval = Objects.requireNonNull(interval, "interval must not be null");
        if (interval.isNegative() || interval.isZero()) {
            throw new IllegalArgumentException("interval must be positive");
        }
    }

    /**
     * Starts the background monitoring scheduler.
     *
     * <p>A single daemon thread is created to execute monitoring cycles
     * repeatedly. The first cycle is scheduled after the configured interval,
     * and later cycles are scheduled after the previous cycle finishes.
     *
     * <p>The minimum scheduling delay is one second. If the scheduler is
     * already running, this method does nothing and does not create another
     * thread.
     */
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

    /**
     * Executes one monitoring cycle and stores its result as the latest
     * monitoring summary.
     *
     * <p>If an exception occurs while the monitoring cycle is running, it is
     * ignored so that a temporary network or monitoring error does not stop
     * future scheduled cycles.
     */
    private void runSafeCycle() {
        try {
            latestSummary.set(monitoringService.runMonitoringCycle(subnet));
        } catch (Exception ignored) {
            // Keep scheduler alive across transient network probe errors
        }
    }

    /**
     * Returns the most recently completed monitoring summary, if one is
     * available.
     *
     * <p>No summary is available before the first successful monitoring cycle.
     *
     * @return an {@link Optional} containing the latest monitoring summary,
     *         or an empty value if no successful cycle has completed yet
     */
    public Optional<MonitoringService.CycleSummary> getLatestSummary() {
        return Optional.ofNullable(latestSummary.get());
    }

    /**
     * Checks whether the background scheduler is currently running.
     *
     * @return {@code true} if the scheduler has been created and has not been
     *         shut down, or {@code false} otherwise
     */
    public synchronized boolean isRunning() {
        return scheduler != null && !scheduler.isShutdown();
    }

    /**
     * Stops the background scheduler and interrupts any currently running
     * monitoring task.
     *
     * <p>If the scheduler has already been stopped or was never started, no
     * action is taken. After closing, the scheduler reference is cleared.
     */
    @Override
    public synchronized void close() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }
}

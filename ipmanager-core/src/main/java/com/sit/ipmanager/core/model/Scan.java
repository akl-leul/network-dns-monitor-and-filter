package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a subnet discovery scan execution and its summary metadata.
 *
 * <p>Implements {@link NetworkEntity} and records the scanned CIDR range, how the
 * scan was triggered, start and completion timestamps, discovered host count,
 * and final success status.
 */
public class Scan implements NetworkEntity {

    private final String id;
    private final String subnetCidr;
    private final ScanTrigger trigger;
    private final Instant startedAt;
    private Instant completedAt;
    private int hostsFound;
    private boolean succeeded;

    /**
     * Creates a scan record with initial execution metadata and results.
     *
     * @param id unique identifier for this scan run; must not be {@code null}
     * @param subnetCidr CIDR notation of the target subnet (for example, {@code "192.168.1.0/24"}); must not be {@code null}
     * @param trigger how the scan was initiated; defaults to {@link ScanTrigger#MANUAL} if {@code null}
     * @param startedAt timestamp when the scan started; defaults to {@link Instant#now()} if {@code null}
     * @param completedAt timestamp when the scan finished, or {@code null} if still running
     * @param hostsFound number of active hosts detected during the scan
     * @param succeeded {@code true} if the scan completed without fatal errors, {@code false} otherwise
     * @throws NullPointerException if {@code id} or {@code subnetCidr} is {@code null}
     */
    public Scan(
            String id,
            String subnetCidr,
            ScanTrigger trigger,
            Instant startedAt,
            Instant completedAt,
            int hostsFound,
            boolean succeeded) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.subnetCidr = Objects.requireNonNull(subnetCidr, "subnetCidr must not be null");
        this.trigger = trigger != null ? trigger : ScanTrigger.MANUAL;
        this.startedAt = startedAt != null ? startedAt : Instant.now();
        this.completedAt = completedAt;
        this.hostsFound = hostsFound;
        this.succeeded = succeeded;
    }

    /**
     * Returns the unique identifier for this scan record.
     *
     * @return the entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the CIDR string identifying the subnet that was scanned.
     *
     * @return the target subnet CIDR
     */
    public String getSubnetCidr() {
        return subnetCidr;
    }

    /**
     * Returns how this scan was triggered.
     *
     * @return the {@link ScanTrigger}
     */
    public ScanTrigger getTrigger() {
        return trigger;
    }

    /**
     * Returns the timestamp when this scan started.
     *
     * @return the start time
     */
    public Instant getStartedAt() {
        return startedAt;
    }

    /**
     * Returns the timestamp when this scan completed, if finished.
     *
     * @return the completion time, or {@code null} if not yet completed
     */
    public Instant getCompletedAt() {
        return completedAt;
    }

    /**
     * Marks this scan as finished and records its completion time, discovered
     * host count, and outcome.
     *
     * @param completedAt completion timestamp; defaults to {@link Instant#now()} if {@code null}
     * @param hostsFound number of hosts discovered during the scan
     * @param succeeded {@code true} if the scan succeeded, {@code false} if it failed
     */
    public void markCompleted(Instant completedAt, int hostsFound, boolean succeeded) {
        this.completedAt = completedAt != null ? completedAt : Instant.now();
        this.hostsFound = hostsFound;
        this.succeeded = succeeded;
    }

    /**
     * Returns the number of hosts discovered by this scan.
     *
     * @return count of hosts found
     */
    public int getHostsFound() {
        return hostsFound;
    }

    /**
     * Indicates whether this scan completed successfully.
     *
     * @return {@code true} if succeeded, {@code false} otherwise
     */
    public boolean isSucceeded() {
        return succeeded;
    }
}

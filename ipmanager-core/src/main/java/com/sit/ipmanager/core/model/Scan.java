
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a record of a subnet discovery scan performed by the network
 * monitoring system.
 *
 * <p>Each scan record stores information about the subnet that was scanned,
 * how the scan was started, when it began, and when it finished. It also
 * keeps track of the number of hosts discovered and whether the scan
 * completed successfully.
 *
 * <p>A scan may still be running if its completion timestamp is {@code null}.
 * When the scan finishes, its result information can be updated using
 * {@link #markCompleted(Instant, int, boolean)}.
 *
 * <p>Implements {@link NetworkEntity} so each scan can be identified by
 * its unique ID.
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
     * Creates a new scan record with the supplied subnet, trigger information,
     * timestamps, and initial scan results.
     *
     * <p>The scan ID and subnet CIDR are required and cannot be {@code null}.
     * If no trigger is provided, the scan is considered to have been started
     * manually using {@link ScanTrigger#MANUAL}. If the start timestamp is
     * {@code null}, the current time is used.
     *
     * <p>The completion timestamp may be {@code null} when the scan has not
     * finished yet. The discovered host count and success status are stored
     * exactly as provided.
     *
     * @param id unique identifier for this scan record; must not be {@code null}
     * @param subnetCidr CIDR notation of the subnet being scanned, such as {@code "192.168.1.0/24"}; must not be {@code null}
     * @param trigger indicates how the scan was started; defaults to {@link ScanTrigger#MANUAL} if {@code null}
     * @param startedAt date and time when the scan started; defaults to the current time if {@code null}
     * @param completedAt date and time when the scan finished, or {@code null} if it has not finished
     * @param hostsFound number of hosts discovered during the scan
     * @param succeeded indicates whether the scan completed successfully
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
     * Returns the unique identifier assigned to this scan record.
     *
     * <p>This ID can be used to distinguish this scan from other scan records
     * stored by the application.
     *
     * @return the unique entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the CIDR notation of the subnet targeted by this scan.
     *
     * <p>The value identifies the network address range that the discovery
     * operation was intended to examine.
     *
     * @return the CIDR string of the scanned subnet
     */
    public String getSubnetCidr() {
        return subnetCidr;
    }

    /**
     * Returns the method or source that initiated this scan.
     *
     * <p>This value indicates whether the scan was started manually or
     * through another supported trigger.
     *
     * @return the {@link ScanTrigger} that initiated the scan
     */
    public ScanTrigger getTrigger() {
        return trigger;
    }

    /**
     * Returns the date and time when this scan started.
     *
     * <p>This timestamp is assigned when the scan record is created and
     * cannot be changed through this class.
     *
     * @return the scan start timestamp
     */
    public Instant getStartedAt() {
        return startedAt;
    }

    /**
     * Returns the date and time when this scan finished.
     *
     * <p>The value is {@code null} if the scan has not yet been marked
     * as completed.
     *
     * @return the completion timestamp, or {@code null} if the scan is still running
     */
    public Instant getCompletedAt() {
        return completedAt;
    }

    /**
     * Marks this scan as completed and updates its final result information.
     *
     * <p>This method records the completion timestamp, the number of hosts
     * discovered, and whether the scan succeeded. If the supplied completion
     * timestamp is {@code null}, the current time is recorded instead.
     *
     * @param completedAt date and time when the scan finished; defaults to the current time if {@code null}
     * @param hostsFound total number of hosts discovered during the scan
     * @param succeeded {@code true} if the scan completed successfully, or {@code false} if it failed
     */
    public void markCompleted(Instant completedAt, int hostsFound, boolean succeeded) {
        this.completedAt = completedAt != null ? completedAt : Instant.now();
        this.hostsFound = hostsFound;
        this.succeeded = succeeded;
    }

    /**
     * Returns the total number of hosts discovered during this scan.
     *
     * <p>The value represents the host count currently stored in this
     * scan record.
     *
     * @return the number of discovered hosts
     */
    public int getHostsFound() {
        return hostsFound;
    }

    /**
     * Checks whether this scan is recorded as successfully completed.
     *
     * <p>A value of {@code true} means the scan is marked as successful.
     * A value of {@code false} means it is not recorded as successful.
     *
     * @return {@code true} if the scan succeeded; {@code false} otherwise
     */
    public boolean isSucceeded() {
        return succeeded;
    }
}

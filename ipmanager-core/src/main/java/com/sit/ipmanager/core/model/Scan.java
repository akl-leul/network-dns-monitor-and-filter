package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Keeps a record of a subnet discovery scan run by the network monitoring
 * system.
 *
 * <p>Each scan record tracks which subnet was scanned, how the scan was
 * started, when it began, and when it finished. It also records how many hosts
 * were found and whether the scan succeeded.
 *
 * <p>If the completion timestamp is still {@code null}, the scan has not
 * finished yet. Once it wraps up, you can save the final results by calling
 * {@link #markCompleted(Instant, int, boolean)}.
 *
 * <p>Because this class implements {@link NetworkEntity}, every scan record can
 * be uniquely identified by its ID.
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
     * Creates a new scan record using the given subnet, trigger, timestamps,
     * and starting results.
     *
     * <p>The scan ID and subnet CIDR are required and cannot be {@code null}.
     * If no trigger is given ({@code null}), it defaults to
     * {@link ScanTrigger#MANUAL}. If no start timestamp is given ({@code null}),
     * the current date and time are recorded automatically.
     *
     * <p>The completion timestamp can be left {@code null} when the scan is
     * still in progress. The host count and success flag are saved exactly as
     * passed in.
     *
     * @param id          the unique identifier for this scan record; cannot be
     *                    {@code null}
     * @param subnetCidr  the CIDR notation of the subnet being scanned (for
     *                    example, {@code "192.168.1.0/24"}); cannot be
     *                    {@code null}
     * @param trigger     what started this scan; defaults to
     *                    {@link ScanTrigger#MANUAL} if {@code null}
     * @param startedAt   the date and time when the scan began; defaults to the
     *                    current time if {@code null}
     * @param completedAt the date and time when the scan finished, or
     *                    {@code null} if it is still running
     * @param hostsFound  the number of hosts discovered during the scan
     * @param succeeded   {@code true} if the scan finished successfully, or
     *                    {@code false} if it did not
     * @throws NullPointerException if either {@code id} or {@code subnetCidr}
     *                              is {@code null}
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
     * Gets the unique identifier assigned to this scan record so it can be told
     * apart from other scans stored by the application.
     *
     * @return the scan's unique entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Gets the CIDR notation of the subnet that this scan targeted, identifying
     * the IP address range that was checked.
     *
     * @return the CIDR string of the scanned subnet
     */
    public String getSubnetCidr() {
        return subnetCidr;
    }

    /**
     * Gets the trigger that kicked off this scan (such as a manual run or
     * another supported trigger).
     *
     * @return the {@link ScanTrigger} that started the scan
     */
    public ScanTrigger getTrigger() {
        return trigger;
    }

    /**
     * Gets the date and time when this scan began.
     *
     * <p>This value is set when the record is created and cannot be changed
     * later.
     *
     * @return the scan's start timestamp
     */
    public Instant getStartedAt() {
        return startedAt;
    }

    /**
     * Gets the date and time when this scan finished, or {@code null} if it
     * has not been marked complete yet.
     *
     * @return the completion timestamp, or {@code null} if the scan is still
     *         running
     */
    public Instant getCompletedAt() {
        return completedAt;
    }

    /**
     * Marks this scan as finished and saves its final outcome.
     *
     * <p>This updates the completion timestamp, how many hosts were discovered,
     * and whether the scan succeeded. If {@code completedAt} is {@code null},
     * the current date and time are used automatically.
     *
     * @param completedAt the date and time when the scan finished; defaults to
     *                    the current time if {@code null}
     * @param hostsFound  the total number of hosts found during the scan
     * @param succeeded   {@code true} if the scan completed successfully, or
     *                    {@code false} if it failed
     */
    public void markCompleted(Instant completedAt, int hostsFound, boolean succeeded) {
        this.completedAt = completedAt != null ? completedAt : Instant.now();
        this.hostsFound = hostsFound;
        this.succeeded = succeeded;
    }

    /**
     * Gets the total number of hosts currently recorded as found during this
     * scan.
     *
     * @return the number of discovered hosts
     */
    public int getHostsFound() {
        return hostsFound;
    }

    /**
     * Checks whether this scan is marked as having completed successfully.
     *
     * @return {@code true} if the scan succeeded, or {@code false} otherwise
     */
    public boolean isSucceeded() {
        return succeeded;
    }
}

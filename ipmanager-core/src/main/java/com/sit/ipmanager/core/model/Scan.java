package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Represents a subnet discovery scan execution and its summary metadata. */
public class Scan implements NetworkEntity {

    private final String id;
    private final String subnetCidr;
    private final ScanTrigger trigger;
    private final Instant startedAt;
    private Instant completedAt;
    private int hostsFound;
    private boolean succeeded;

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

    @Override
    public String getId() {
        return id;
    }

    public String getSubnetCidr() {
        return subnetCidr;
    }

    public ScanTrigger getTrigger() {
        return trigger;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void markCompleted(Instant completedAt, int hostsFound, boolean succeeded) {
        this.completedAt = completedAt != null ? completedAt : Instant.now();
        this.hostsFound = hostsFound;
        this.succeeded = succeeded;
    }

    public int getHostsFound() {
        return hostsFound;
    }

    public boolean isSucceeded() {
        return succeeded;
    }
}

package com.sit.ipmanager.application.scan;

import com.sit.ipmanager.core.model.ScanTrigger;
import com.sit.ipmanager.core.model.Subnet;
import java.time.Instant;
import java.util.Objects;

/**
 * Stores the information needed to describe a single subnet scanning operation.
 *
 * <p>Each scan context identifies the scan, specifies the subnet being scanned,
 * records what triggered the scan, and keeps track of when the scan started.
 *
 * <p>The record also provides default values for optional information. If no
 * trigger is supplied, the scan is treated as a manual scan. If no start time
 * is provided, the current time is used.
 *
 * @param scanId the unique identifier assigned to the scan
 * @param subnet the subnet that will be scanned
 * @param trigger the event or action that started the scan
 * @param startedAt the date and time when the scan started
 */
public record ScanContext(
        String scanId,
        Subnet subnet,
        ScanTrigger trigger,
        Instant startedAt
) {
    /**
     * Creates a scan context and ensures that all required information is
     * available.
     *
     * <p>The scan ID and subnet must not be null. If the trigger is null,
     * {@link ScanTrigger#MANUAL} is used. If the start time is null, the
     * current date and time are recorded automatically.
     *
     * @param scanId the unique identifier of the scan; must not be null
     * @param subnet the subnet being scanned; must not be null
     * @param trigger the reason for starting the scan, or null to use
     *                {@code MANUAL}
     * @param startedAt the scan start time, or null to use the current time
     * @throws NullPointerException if the scan ID or subnet is null
     */
    public ScanContext {
        Objects.requireNonNull(scanId, "scanId must not be null");
        Objects.requireNonNull(subnet, "subnet must not be null");
        trigger = trigger != null ? trigger : ScanTrigger.MANUAL;
        startedAt = startedAt != null ? startedAt : Instant.now();
    }
}

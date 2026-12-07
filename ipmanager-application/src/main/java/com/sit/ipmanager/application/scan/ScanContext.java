package com.sit.ipmanager.application.scan;

import com.sit.ipmanager.core.model.ScanTrigger;
import com.sit.ipmanager.core.model.Subnet;
import java.time.Instant;
import java.util.Objects;

/** Immutable context describing a single subnet scan invocation. */
public record ScanContext(
        String scanId,
        Subnet subnet,
        ScanTrigger trigger,
        Instant startedAt
) {
    public ScanContext {
        Objects.requireNonNull(scanId, "scanId must not be null");
        Objects.requireNonNull(subnet, "subnet must not be null");
        trigger = trigger != null ? trigger : ScanTrigger.MANUAL;
        startedAt = startedAt != null ? startedAt : Instant.now();
    }
}

package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.port.DnsLogRepository;
import com.sit.ipmanager.core.port.DnsQueryRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Enforces data retention policies by purging expired DNS query and imported log records. */
public class RetentionService {

    private final DnsQueryRepository queryRepository;
    private final DnsLogRepository logRepository;

    public RetentionService(DnsQueryRepository queryRepository, DnsLogRepository logRepository) {
        this.queryRepository = Objects.requireNonNull(queryRepository, "queryRepository must not be null");
        this.logRepository = Objects.requireNonNull(logRepository, "logRepository must not be null");
    }

    public int purgeOlderThan(Duration retentionPeriod) {
        Objects.requireNonNull(retentionPeriod, "retentionPeriod must not be null");
        if (retentionPeriod.isNegative() || retentionPeriod.isZero()) {
            throw new IllegalArgumentException("retentionPeriod must be positive");
        }
        Instant cutoff = Instant.now().minus(retentionPeriod);
        return queryRepository.deleteOlderThan(cutoff) + logRepository.deleteOlderThan(cutoff);
    }
}

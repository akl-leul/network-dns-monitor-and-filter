package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.port.DnsLogRepository;
import com.sit.ipmanager.core.port.DnsQueryRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Manages data retention by removing DNS records that are older than a
 * specified time period.
 *
 * This service applies the same retention period to both stored DNS queries
 * and imported DNS log records. It uses the corresponding repositories to
 * delete records that were created before the calculated cutoff time.
 */
public class RetentionService {

    private final DnsQueryRepository queryRepository;
    private final DnsLogRepository logRepository;

    /**
     * Creates a retention service using the repositories for DNS queries
     * and imported DNS logs.
     *
     * @param queryRepository repository used to delete expired DNS query records;
     *                        must not be null
     * @param logRepository repository used to delete expired DNS log records;
     *                      must not be null
     * @throws NullPointerException if either repository is null
     */
    public RetentionService(DnsQueryRepository queryRepository, DnsLogRepository logRepository) {
        this.queryRepository = Objects.requireNonNull(queryRepository, "queryRepository must not be null");
        this.logRepository = Objects.requireNonNull(logRepository, "logRepository must not be null");
    }

    /**
     * Deletes DNS query and imported log records older than the given
     * retention period.
     *
     * The method calculates a cutoff time by subtracting the retention period
     * from the current time. Both repositories are then asked to delete records
     * older than that cutoff. The number of deleted records from both
     * repositories is added together and returned.
     *
     * @param retentionPeriod how long records should be kept; must be positive
     *                        and not null
     * @return the total number of records deleted from both repositories
     * @throws NullPointerException if the retention period is null
     * @throws IllegalArgumentException if the retention period is zero or negative
     */
    public int purgeOlderThan(Duration retentionPeriod) {
        Objects.requireNonNull(retentionPeriod, "retentionPeriod must not be null");
        if (retentionPeriod.isNegative() || retentionPeriod.isZero()) {
            throw new IllegalArgumentException("retentionPeriod must be positive");
        }
        Instant cutoff = Instant.now().minus(retentionPeriod);
        return queryRepository.deleteOlderThan(cutoff) + logRepository.deleteOlderThan(cutoff);
    }
}

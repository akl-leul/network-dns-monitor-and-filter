package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.util.Validators;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe TTL-aware DNS resolution cache mapping normalized domain names
 * to resolved IPv4 addresses with bounded capacity and hit/miss tracking.
 */
public class DnsCache {

    public record CacheEntry(List<IPAddress> addresses, Instant expiresAt) {
        public boolean isExpired(Instant now) {
            return !now.isBefore(expiresAt);
        }
    }

    private final int maxEntries;
    private final Clock clock;
    private final Map<String, CacheEntry> entries = new ConcurrentHashMap<>();
    private final AtomicLong hits = new AtomicLong();
    private final AtomicLong misses = new AtomicLong();

    public DnsCache(int maxEntries, Clock clock) {
        if (maxEntries <= 0) {
            throw new IllegalArgumentException("maxEntries must be positive");
        }
        this.maxEntries = maxEntries;
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public DnsCache(int maxEntries) {
        this(maxEntries, Clock.systemUTC());
    }

    public DnsCache() {
        this(1024, Clock.systemUTC());
    }

    public void put(String domain, List<IPAddress> addresses, Duration ttl) {
        Objects.requireNonNull(addresses, "addresses must not be null");
        Objects.requireNonNull(ttl, "ttl must not be null");
        if (ttl.isNegative() || ttl.isZero() || addresses.isEmpty()) {
            return;
        }
        String key = Validators.normalizeDomain(domain);
        if (entries.size() >= maxEntries && !entries.containsKey(key)) {
            evictExpired();
            if (entries.size() >= maxEntries) {
                entries.keySet().stream().findFirst().ifPresent(entries::remove);
            }
        }
        List<IPAddress> copy = List.copyOf(addresses);
        entries.put(key, new CacheEntry(copy, clock.instant().plus(ttl)));
    }

    public Optional<List<IPAddress>> get(String domain) {
        String key = Validators.normalizeDomain(domain);
        CacheEntry entry = entries.get(key);
        if (entry == null) {
            misses.incrementAndGet();
            return Optional.empty();
        }
        if (entry.isExpired(clock.instant())) {
            entries.remove(key, entry);
            misses.incrementAndGet();
            return Optional.empty();
        }
        hits.incrementAndGet();
        return Optional.of(Collections.unmodifiableList(entry.addresses()));
    }

    public void invalidate(String domain) {
        if (domain != null) {
            entries.remove(Validators.normalizeDomain(domain));
        }
    }

    public int evictExpired() {
        Instant now = clock.instant();
        int removed = 0;
        for (Map.Entry<String, CacheEntry> e : entries.entrySet()) {
            if (e.getValue().isExpired(now) && entries.remove(e.getKey(), e.getValue())) {
                removed++;
            }
        }
        return removed;
    }

    public int size() {
        return entries.size();
    }

    public long getHitCount() {
        return hits.get();
    }

    public long getMissCount() {
        return misses.get();
    }
}

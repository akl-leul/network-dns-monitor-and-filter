package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-client sliding-window rate limiter used to throttle excessive DNS queries
 * from misbehaving or flooding hosts on the local network.
 */
public class ClientRateLimiter {

    private final int maxRequestsPerWindow;
    private final Duration window;
    private final Clock clock;
    private final Map<IPAddress, Deque<Instant>> requestTimestamps = new ConcurrentHashMap<>();

    public ClientRateLimiter(int maxRequestsPerWindow, Duration window, Clock clock) {
        if (maxRequestsPerWindow <= 0) {
            throw new IllegalArgumentException("maxRequestsPerWindow must be positive");
        }
        this.maxRequestsPerWindow = maxRequestsPerWindow;
        this.window = Objects.requireNonNull(window, "window must not be null");
        if (window.isNegative() || window.isZero()) {
            throw new IllegalArgumentException("window must be positive");
        }
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public ClientRateLimiter(int maxRequestsPerWindow, Duration window) {
        this(maxRequestsPerWindow, window, Clock.systemUTC());
    }

    public boolean tryAcquire(IPAddress clientIp) {
        Objects.requireNonNull(clientIp, "clientIp must not be null");
        Instant now = clock.instant();
        Instant cutoff = now.minus(window);
        Deque<Instant> timestamps = requestTimestamps.computeIfAbsent(clientIp, k -> new ArrayDeque<>());

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && !timestamps.peekFirst().isAfter(cutoff)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequestsPerWindow) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }

    public int currentCount(IPAddress clientIp) {
        if (clientIp == null) {
            return 0;
        }
        Deque<Instant> timestamps = requestTimestamps.get(clientIp);
        if (timestamps == null) {
            return 0;
        }
        Instant cutoff = clock.instant().minus(window);
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && !timestamps.peekFirst().isAfter(cutoff)) {
                timestamps.pollFirst();
            }
            return timestamps.size();
        }
    }

    public void reset(IPAddress clientIp) {
        if (clientIp != null) {
            requestTimestamps.remove(clientIp);
        }
    }
}

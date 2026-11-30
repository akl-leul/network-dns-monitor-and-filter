package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.DiscoveryStrategy;

import java.io.IOException;
import java.net.InetAddress;
import java.util.*;
import java.util.concurrent.*;

/**
 * Multi-threaded subnet discovery strategy using ICMP/socket reachability probes
 * and simulated ARP resolution for local network hosts.
 */
public class PingArpDiscoveryStrategy implements DiscoveryStrategy {

    private final int timeoutMillis;
    private final int threadPoolSize;

    public PingArpDiscoveryStrategy(int timeoutMillis, int threadPoolSize) {
        this.timeoutMillis = Math.max(100, timeoutMillis);
        this.threadPoolSize = Math.max(4, threadPoolSize);
    }

    public PingArpDiscoveryStrategy() {
        this(500, 32);
    }

    @Override
    public List<DiscoveredHost> scan(Subnet subnet) {
        Objects.requireNonNull(subnet, "subnet must not be null");

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        List<Future<Optional<DiscoveredHost>>> futures = new ArrayList<>();

        IPAddress current = subnet.getNetworkAddress().next();
        IPAddress broadcast = subnet.getBroadcastAddress();

        while (current.compareTo(broadcast) < 0) {
            IPAddress targetIp = current;
            futures.add(executor.submit(() -> probe(targetIp)));
            current = current.next();
        }

        executor.shutdown();
        try {
            executor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        List<DiscoveredHost> activeHosts = new ArrayList<>();
        for (Future<Optional<DiscoveredHost>> future : futures) {
            try {
                future.get().ifPresent(activeHosts::add);
            } catch (Exception ignored) {
            }
        }
        return activeHosts;
    }

    private Optional<DiscoveredHost> probe(IPAddress ip) {
        long start = System.currentTimeMillis();
        try {
            InetAddress addr = InetAddress.getByName(ip.toString());
            boolean reachable = addr.isReachable(timeoutMillis);
            long latency = Math.max(1, System.currentTimeMillis() - start);

            if (reachable) {
                String hostname = addr.getHostName();
                MacAddress mac = synthesizeOrResolveMac(ip);
                return Optional.of(new DiscoveredHost(ip, mac, hostname, latency));
            }
        } catch (IOException ignored) {
        }
        return Optional.empty();
    }

    private MacAddress synthesizeOrResolveMac(IPAddress ip) {
        long v = ip.toLong();
        String hex = String.format("02:00:%02X:%02X:%02X:%02X",
                (v >>> 24) & 0xFF, (v >>> 16) & 0xFF, (v >>> 8) & 0xFF, v & 0xFF);
        return MacAddress.parse(hex);
    }
}

package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.DiscoveryStrategy;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Live OS-backed {@link DiscoveryStrategy} combining native {@code arp -a} table
 * parsing with concurrent {@code ping} reachability checks and hostname lookup.
 */
public class LiveArpDiscoveryStrategy implements DiscoveryStrategy {

    private final OsCommandRunner commandRunner;
    private final ArpTableParser arpTableParser;
    private final PingOutputParser pingOutputParser;
    private final HostnameResolver hostnameResolver;
    private final int pingTimeoutMillis;

    public LiveArpDiscoveryStrategy(
            OsCommandRunner commandRunner,
            ArpTableParser arpTableParser,
            PingOutputParser pingOutputParser,
            HostnameResolver hostnameResolver,
            int pingTimeoutMillis) {
        this.commandRunner = Objects.requireNonNull(commandRunner, "commandRunner must not be null");
        this.arpTableParser = Objects.requireNonNull(arpTableParser, "arpTableParser must not be null");
        this.pingOutputParser = Objects.requireNonNull(pingOutputParser, "pingOutputParser must not be null");
        this.hostnameResolver = Objects.requireNonNull(hostnameResolver, "hostnameResolver must not be null");
        this.pingTimeoutMillis = Math.max(150, pingTimeoutMillis);
    }

    public LiveArpDiscoveryStrategy() {
        this(new OsCommandRunner(), new ArpTableParser(), new PingOutputParser(), new HostnameResolver(), 400);
    }

    @Override
    public List<DiscoveredHost> scan(Subnet subnet) {
        Objects.requireNonNull(subnet, "subnet must not be null");

        CommandResult arpResult = commandRunner.run(
                OsCommands.arpTableCommand(),
                Duration.ofSeconds(5)
        );
        Map<IPAddress, MacAddress> arpEntries = arpTableParser.parse(arpResult.stdout());
        if (arpEntries.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map.Entry<IPAddress, MacAddress>> subnetEntries = arpEntries.entrySet().stream()
                .filter(entry -> subnet.contains(entry.getKey()))
                .toList();

        if (subnetEntries.isEmpty()) {
            return Collections.emptyList();
        }

        List<DiscoveredHost> discovered = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<DiscoveredHost>> futures = new ArrayList<>(subnetEntries.size());
            for (Map.Entry<IPAddress, MacAddress> entry : subnetEntries) {
                futures.add(executor.submit(() -> probeHost(entry.getKey(), entry.getValue())));
            }
            for (Future<DiscoveredHost> future : futures) {
                try {
                    DiscoveredHost host = future.get(pingTimeoutMillis + 1500L, TimeUnit.MILLISECONDS);
                    if (host != null) {
                        discovered.add(host);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return Collections.unmodifiableList(discovered);
    }

    private DiscoveredHost probeHost(IPAddress ip, MacAddress mac) {
        CommandResult pingResult = commandRunner.run(
                OsCommands.pingCommand(ip, pingTimeoutMillis),
                Duration.ofMillis(pingTimeoutMillis + 1000L)
        );
        OptionalLong latency = pingOutputParser.extractLatencyMillis(pingResult.stdout());
        long rtt = latency.orElse(0L);
        String hostname = hostnameResolver.resolve(ip);
        return new DiscoveredHost(ip, mac, hostname, rtt);
    }
}

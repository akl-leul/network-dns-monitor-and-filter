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
 * Discovers active devices on a subnet using commands provided by the
 * operating system.
 *
 * The strategy first reads the system's ARP table to find IP and MAC address
 * pairs. It then keeps only the entries that belong to the requested subnet
 * and checks each matching address using concurrent ping commands.
 *
 * For each checked device, it also looks up the hostname and records the
 * measured ping latency when available.
 */
public class LiveArpDiscoveryStrategy implements DiscoveryStrategy {

    private final OsCommandRunner commandRunner;
    private final ArpTableParser arpTableParser;
    private final PingOutputParser pingOutputParser;
    private final HostnameResolver hostnameResolver;
    private final int pingTimeoutMillis;

    /**
     * Creates a discovery strategy using the supplied command runner and
     * helper classes.
     *
     * All dependencies are required. The ping timeout is kept at a minimum
     * of 150 milliseconds, even if a smaller value is provided.
     *
     * @param commandRunner runs the operating system commands used for discovery
     * @param arpTableParser extracts IP-to-MAC mappings from ARP command output
     * @param pingOutputParser extracts latency information from ping output
     * @param hostnameResolver looks up hostnames for discovered IP addresses
     * @param pingTimeoutMillis maximum time allowed for an individual ping,
     *                          with a minimum effective value of 150 milliseconds
     * @throws NullPointerException if any of the supplied dependencies is null
     */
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

    /**
     * Creates a discovery strategy with the default command runner,
     * parsers, hostname resolver, and ping timeout.
     *
     * The default ping timeout is 400 milliseconds.
     */
    public LiveArpDiscoveryStrategy() {
        this(new OsCommandRunner(), new ArpTableParser(), new PingOutputParser(), new HostnameResolver(), 400);
    }

    /**
     * Scans the supplied subnet and returns the devices found through the
     * system ARP table and ping checks.
     *
     * The method first runs the ARP table command with a five-second timeout.
     * If no valid ARP entries are found, or none belong to the requested
     * subnet, it returns an empty list. Otherwise, it checks the matching
     * entries concurrently and collects the results.
     *
     * Individual results that are null or whose futures fail or time out
     * are not added to the returned list.
     *
     * @param subnet the subnet to scan
     * @return an unmodifiable list of discovered hosts; an empty list if
     *         no matching ARP entries or successful host results are available
     * @throws NullPointerException if {@code subnet} is null
     */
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

    /**
     * Checks one host by running a ping command and looking up its hostname.
     *
     * The ping command uses the configured timeout, with an additional
     * one-second allowance for the command runner. If latency can be
     * extracted from the command output, that value is included in the
     * discovered host. Otherwise, the recorded round-trip time is zero.
     *
     * @param ip the IP address of the host to check
     * @param mac the MAC address associated with the host in the ARP table
     * @return a discovered host containing its addresses, hostname, and
     *         measured latency when available
     */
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

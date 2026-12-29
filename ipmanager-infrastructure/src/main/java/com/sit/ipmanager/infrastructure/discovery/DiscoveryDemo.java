package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;
import java.util.List;

/**
 * Provides a simple standalone console program for testing live subnet
 * discovery using the ARP and ping discovery strategy.
 *
 * The program scans a subnet and prints the number of discovered hosts,
 * along with each host's IP address, MAC address, and hostname.
 */
public final class DiscoveryDemo {

    /**
     * Private constructor to prevent creating instances of this utility class.
     */
    private DiscoveryDemo() {
    }

    /**
     * Runs the subnet discovery demonstration.
     *
     * Uses the first command-line argument as the subnet's CIDR range.
     * If no argument is provided, it uses {@code 192.168.1.0/24} as the
     * default range. After scanning, it prints the discovered host details
     * to the console.
     *
     * @param args command-line arguments; the first argument can specify
     *             the subnet in CIDR notation
     */
    public static void main(String[] args) {
        Subnet subnet = new Subnet("Local Lab", args.length > 0 ? args[0] : "192.168.1.0/24");
        LiveArpDiscoveryStrategy strategy = new LiveArpDiscoveryStrategy();
        List<DiscoveredHost> hosts = strategy.scan(subnet);
        System.out.println("Discovered " + hosts.size() + " host(s) in " + subnet.getCidr());
        hosts.forEach(h -> System.out.println(" - " + h.ipAddress() + " [" + h.macAddress() + "] " + h.hostname()));
    }
}

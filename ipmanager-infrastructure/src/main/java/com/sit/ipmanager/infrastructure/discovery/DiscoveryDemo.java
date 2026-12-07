package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;
import java.util.List;

/** Standalone console demo for live ARP/ping subnet discovery. */
public final class DiscoveryDemo {

    private DiscoveryDemo() {
    }

    public static void main(String[] args) {
        Subnet subnet = new Subnet("Local Lab", args.length > 0 ? args[0] : "192.168.1.0/24");
        LiveArpDiscoveryStrategy strategy = new LiveArpDiscoveryStrategy();
        List<DiscoveredHost> hosts = strategy.discover(subnet);
        System.out.println("Discovered " + hosts.size() + " host(s) in " + subnet.getCidr());
        hosts.forEach(h -> System.out.println(" - " + h.ipAddress() + " [" + h.macAddress() + "] " + h.hostname()));
    }
}

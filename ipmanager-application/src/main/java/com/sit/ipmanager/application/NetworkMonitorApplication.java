package com.sit.ipmanager.application;

import com.sit.ipmanager.application.detection.DuplicateIpDetector;
import com.sit.ipmanager.application.detection.UnknownDeviceDetector;
import com.sit.ipmanager.application.filtering.FilterDecision;
import com.sit.ipmanager.application.filtering.FilterEngine;
import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.filtering.RuleService;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.pool.IpPoolService;
import com.sit.ipmanager.application.scan.ScanService;
import com.sit.ipmanager.core.model.*;
import com.sit.ipmanager.core.port.DeviceRepository;
import com.sit.ipmanager.infrastructure.discovery.PingArpDiscoveryStrategy;
import com.sit.ipmanager.infrastructure.persistence.InMemoryDeviceRepository;

import java.util.List;

/**
 * Main application bootstrap for the Network IP Monitor and DNS Filtering daemon.
 */
public class NetworkMonitorApplication {

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   NETWORK IP MONITOR & DNS FILTERING DAEMON - INITIALIZING      ");
        System.out.println("==================================================================");

        // 1. Initialize Subnet & IP Pool
        Subnet primarySubnet = new Subnet("Computer Lab Subnet", "192.168.1.0/24");
        IpPoolService poolService = new IpPoolService(primarySubnet);
        System.out.println("[BOOTSTRAP] Subnet configured: " + primarySubnet);
        System.out.println("            Total usable host capacity: " + primarySubnet.getTotalHosts());

        // 2. Initialize Repositories & Inventory Service
        DeviceRepository deviceRepo = new InMemoryDeviceRepository();
        InventoryService inventoryService = new InventoryService(deviceRepo);

        // Pre-register known authorized workstations
        Device adminWorkstation = inventoryService.registerOrUpdate(
                IPAddress.parse("192.168.1.10"), MacAddress.parse("00:1A:2B:3C:4D:5E"), "admin-pc");
        System.out.println("[BOOTSTRAP] Known host registered: " + adminWorkstation.getHostname() +
                " [" + adminWorkstation.getIpAddress() + " / " + adminWorkstation.getMacAddress() + "]");

        // 3. Initialize DNS Filter Engine & Services
        FilterEngine filterEngine = new FilterEngine();
        RuleService ruleService = new RuleService(filterEngine);
        QueryLogService queryLogService = new QueryLogService(5000);

        ruleService.addRule("malware-domain.com", BlockMode.BLOCK, "Known malicious host");
        ruleService.addRule("social-network.com", BlockMode.BLOCK, "Classroom distraction");
        ruleService.addRule("docs.social-network.com", BlockMode.ALLOW, "Educational exception");
        System.out.println("[BOOTSTRAP] DNS Filter active with " + ruleService.getAllRules().size() + " rules.");

        // 4. Initialize Discovery & Scanning Engine with Anomaly Detectors
        PingArpDiscoveryStrategy scannerStrategy = new PingArpDiscoveryStrategy(200, 16);
        ScanService scanService = new ScanService(scannerStrategy);

        DuplicateIpDetector duplicateDetector = new DuplicateIpDetector();
        UnknownDeviceDetector unknownDetector = new UnknownDeviceDetector(List.of(adminWorkstation.getMacAddress()));

        scanService.addListener(host -> System.out.println("[SCAN] Host discovered: " + host.ipAddress() + " (" + host.responseTimeMillis() + "ms)"));
        System.out.println("[BOOTSTRAP] Subnet scan engine & anomaly detectors registered.");

        // 5. Run Live Filter Test
        System.out.println("\n--- Live DNS Query Test ---");
        testQuery(filterEngine, queryLogService, IPAddress.parse("192.168.1.25"), "social-network.com");
        testQuery(filterEngine, queryLogService, IPAddress.parse("192.168.1.25"), "docs.social-network.com");
        testQuery(filterEngine, queryLogService, IPAddress.parse("192.168.1.25"), "wikipedia.org");

        System.out.println("\n[STATUS] Total DNS queries logged: " + queryLogService.getTotalCount() +
                ", Blocked: " + queryLogService.getBlockedCount());
        System.out.println("==================================================================");
        System.out.println("   DAEMON INITIALIZATION COMPLETE - SYSTEM OPERATIONAL            ");
        System.out.println("==================================================================");
    }

    private static void testQuery(FilterEngine engine, QueryLogService logService, IPAddress clientIp, String domain) {
        FilterDecision decision = engine.evaluate(domain);
        DnsQuery query = new DnsQuery(domain, clientIp, java.time.Instant.now(), decision.blocked(), decision.matchedRule());
        logService.log(query);
        System.out.printf("  %-28s -> %s\n", domain, decision.blocked() ? "BLOCKED by " + decision.matchedRule() : "ALLOWED");
    }
}

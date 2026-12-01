package com.sit.ipmanager.application;

import com.sit.ipmanager.application.detection.AvailabilityDetector;
import com.sit.ipmanager.application.detection.DuplicateIpDetector;
import com.sit.ipmanager.application.detection.UnknownDeviceDetector;
import com.sit.ipmanager.application.filtering.BlockResponsePolicy;
import com.sit.ipmanager.application.filtering.DnsAnswer;
import com.sit.ipmanager.application.filtering.FilterDecision;
import com.sit.ipmanager.application.filtering.FilterEngine;
import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.filtering.QueryRecorder;
import com.sit.ipmanager.application.filtering.RuleService;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.monitoring.MonitoringListener;
import com.sit.ipmanager.application.monitoring.MonitoringService;
import com.sit.ipmanager.application.pool.IpPoolService;
import com.sit.ipmanager.application.scan.ScanService;
import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.*;
import com.sit.ipmanager.core.port.DeviceRepository;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.core.report.ReportSection;
import com.sit.ipmanager.infrastructure.discovery.ArpTableParser;
import com.sit.ipmanager.infrastructure.discovery.PingArpDiscoveryStrategy;
import com.sit.ipmanager.infrastructure.discovery.VendorLookup;
import com.sit.ipmanager.infrastructure.dns.ClientRateLimiter;
import com.sit.ipmanager.infrastructure.dns.DnsCache;
import com.sit.ipmanager.infrastructure.persistence.InMemoryDeviceRepository;
import com.sit.ipmanager.infrastructure.report.CsvReport;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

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
        poolService.reserve(IPAddress.parse("192.168.1.1"), "Default Gateway");
        System.out.println("[BOOTSTRAP] Subnet configured: " + primarySubnet);
        System.out.println("            Total usable capacity: " + primarySubnet.getTotalHosts()
                + ", Available after gateway reservation: " + poolService.getAvailableCount());

        // 2. Initialize Repositories, Inventory, ARP Parser & Vendor Lookup
        DeviceRepository deviceRepo = new InMemoryDeviceRepository();
        InventoryService inventoryService = new InventoryService(deviceRepo);
        ArpTableParser arpParser = new ArpTableParser();
        VendorLookup vendorLookup = new VendorLookup();

        Device adminWorkstation = inventoryService.registerOrUpdate(
                IPAddress.parse("192.168.1.10"), MacAddress.parse("00:1A:2B:3C:4D:5E"), "admin-pc");
        System.out.println("[BOOTSTRAP] Known host registered: " + adminWorkstation.getHostname()
                + " [" + adminWorkstation.getIpAddress() + " / " + adminWorkstation.getMacAddress()
                + " | " + vendorLookup.resolveVendor(adminWorkstation.getMacAddress()) + "]");

        // Parse sample ARP snapshot to simulate local LAN neighbor discovery
        String sampleArpSnapshot = """
                192.168.1.10          00-1a-2b-3c-4d-5e     dynamic
                192.168.1.25          08-00-27-aa-bb-cc     dynamic
                192.168.1.255         ff-ff-ff-ff-ff-ff     static
                """;
        Map<IPAddress, MacAddress> parsedArp = arpParser.parse(sampleArpSnapshot);
        parsedArp.forEach((ip, mac) -> inventoryService.registerOrUpdate(ip, mac, "lan-host-" + ip));

        // 3. Initialize Anomaly Detectors & Monitoring Pipeline
        PingArpDiscoveryStrategy scannerStrategy = new PingArpDiscoveryStrategy(150, 16);
        ScanService scanService = new ScanService(scannerStrategy);
        List<com.sit.ipmanager.core.port.Detector> detectors = List.of(
                new DuplicateIpDetector(),
                new UnknownDeviceDetector(List.of(adminWorkstation.getMacAddress())),
                new AvailabilityDetector(Duration.ofMinutes(5))
        );

        MonitoringService monitoringService = new MonitoringService(scanService, inventoryService, detectors);
        monitoringService.addListener(new MonitoringListener() {
            @Override
            public void onAlertsRaised(List<Alert> alerts) {
                alerts.forEach(alert -> System.out.println("[ALERT] " + alert));
            }
        });

        List<Alert> initialAlerts = monitoringService.evaluateDetectors(inventoryService.getDevicesInSubnet(primarySubnet));
        if (!initialAlerts.isEmpty()) {
            initialAlerts.forEach(alert -> System.out.println("[DETECTOR] " + alert));
        }

        // 4. Initialize DNS Filter Engine, Query Recorder, Cache & Rate Limiter
        FilterEngine filterEngine = new FilterEngine();
        RuleService ruleService = new RuleService(filterEngine);
        QueryLogService queryLogService = new QueryLogService(5000);
        QueryRecorder queryRecorder = new QueryRecorder(filterEngine, queryLogService);
        DnsCache dnsCache = new DnsCache(512);
        ClientRateLimiter rateLimiter = new ClientRateLimiter(20, Duration.ofSeconds(10));
        BlockResponsePolicy blockResponse = BlockResponsePolicy.sinkhole(IPAddress.parse("192.168.1.2"));

        ruleService.addRule("malware-domain.com", BlockMode.BLOCK, "Known malicious host");
        ruleService.addRule("social-network.com", BlockMode.BLOCK, "Classroom distraction");
        ruleService.addRule("docs.social-network.com", BlockMode.ALLOW, "Educational exception");
        dnsCache.put("wikipedia.org", List.of(IPAddress.parse("198.35.26.96")), Duration.ofMinutes(5));
        System.out.println("[BOOTSTRAP] DNS Filter active with " + ruleService.getAllRules().size() + " rules.");

        // 5. Run Live Filter, Rate-Limit & Cache Verification
        System.out.println("\n--- Live DNS Query & Cache Test ---");
        IPAddress clientIp = IPAddress.parse("192.168.1.25");
        evaluateDnsRequest(clientIp, "social-network.com", rateLimiter, queryRecorder, dnsCache, blockResponse);
        evaluateDnsRequest(clientIp, "docs.social-network.com", rateLimiter, queryRecorder, dnsCache, blockResponse);
        evaluateDnsRequest(clientIp, "wikipedia.org", rateLimiter, queryRecorder, dnsCache, blockResponse);

        // 6. Generate CSV Audit Report
        CsvReport csvReport = new CsvReport();
        List<List<String>> deviceRows = inventoryService.getDevicesInSubnet(primarySubnet).stream()
                .map(d -> List.of(
                        d.getIpAddress().toString(),
                        d.getMacAddress().toString(),
                        vendorLookup.resolveVendor(d.getMacAddress()),
                        d.getStatus().name()
                ))
                .toList();
        Report report = new Report(
                "Network & DNS Monitor Snapshot",
                Instant.now(),
                List.of(new ReportSection("Tracked Devices", List.of("IP", "MAC", "Vendor", "Status"), deviceRows))
        );
        System.out.println("\n--- CSV Audit Report Preview ---");
        System.out.print(csvReport.render(report));

        System.out.println("\n[STATUS] Tracked devices: " + inventoryService.getTotalDeviceCount()
                + ", DNS queries logged: " + queryLogService.getTotalCount()
                + ", Blocked: " + queryLogService.getBlockedCount()
                + ", Cache hits: " + dnsCache.getHitCount());
        System.out.println("==================================================================");
        System.out.println("   DAEMON INITIALIZATION COMPLETE - SYSTEM OPERATIONAL            ");
        System.out.println("==================================================================");
    }

    private static void evaluateDnsRequest(
            IPAddress clientIp,
            String domain,
            ClientRateLimiter rateLimiter,
            QueryRecorder recorder,
            DnsCache cache,
            BlockResponsePolicy blockResponse) {
        if (!rateLimiter.tryAcquire(clientIp)) {
            System.out.printf("  %-28s -> RATE LIMITED (%s)%n", domain, clientIp);
            return;
        }
        FilterDecision decision = recorder.recordEvaluation(clientIp, domain);
        DnsAnswer answer = blockResponse.answer(decision);
        if (answer.kind() == DnsAnswer.Kind.SINKHOLE) {
            System.out.printf("  %-28s -> BLOCKED by %s [SINKHOLE %s]%n",
                    domain, answer.matchedRule(), answer.address());
            return;
        }
        if (answer.kind() == DnsAnswer.Kind.NXDOMAIN) {
            System.out.printf("  %-28s -> BLOCKED by %s [NXDOMAIN]%n", domain, answer.matchedRule());
            return;
        }
        String cacheStatus = cache.get(domain)
                .map(ips -> "ALLOWED [CACHE HIT: " + ips.get(0) + "]")
                .orElse("ALLOWED [FORWARD UPSTREAM]");
        System.out.printf("  %-28s -> %s%n", domain, cacheStatus);
    }
}

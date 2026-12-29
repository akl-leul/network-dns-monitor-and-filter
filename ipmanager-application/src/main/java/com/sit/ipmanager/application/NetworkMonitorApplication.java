package com.sit.ipmanager.application;

import com.sit.ipmanager.application.cli.CliCommandProcessor;
import com.sit.ipmanager.application.cli.InteractiveCliShell;
import com.sit.ipmanager.application.config.AppConfig;
import com.sit.ipmanager.application.detection.AvailabilityDetector;
import com.sit.ipmanager.application.detection.DuplicateIpDetector;
import com.sit.ipmanager.application.detection.UnknownDeviceDetector;
import com.sit.ipmanager.application.filtering.BlockResponsePolicy;
import com.sit.ipmanager.application.filtering.DeviceGroupService;
import com.sit.ipmanager.application.filtering.DnsAnswer;
import com.sit.ipmanager.application.filtering.FilterDecision;
import com.sit.ipmanager.application.filtering.FilterEngine;
import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.filtering.QueryRecorder;
import com.sit.ipmanager.application.filtering.RuleService;
import com.sit.ipmanager.application.filtering.ScheduleEvaluator;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.monitoring.MonitoringListener;
import com.sit.ipmanager.application.monitoring.MonitoringService;
import com.sit.ipmanager.application.pool.IpPoolService;
import com.sit.ipmanager.application.report.ReportService;
import com.sit.ipmanager.application.scan.ScanService;
import com.sit.ipmanager.application.security.AdminAuthService;
import com.sit.ipmanager.application.security.AuditService;
import com.sit.ipmanager.application.security.PasswordHasher;
import com.sit.ipmanager.application.usage.CategoryClassifier;
import com.sit.ipmanager.application.usage.UsageLogService;
import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.*;
import com.sit.ipmanager.core.port.DeviceRepository;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.infrastructure.discovery.ArpTableParser;
import com.sit.ipmanager.infrastructure.discovery.LiveArpDiscoveryStrategy;
import com.sit.ipmanager.infrastructure.discovery.NetworkInterfaceInspector;
import com.sit.ipmanager.infrastructure.discovery.VendorLookup;
import com.sit.ipmanager.infrastructure.dns.ClientRateLimiter;
import com.sit.ipmanager.infrastructure.dns.DnsCache;
import com.sit.ipmanager.infrastructure.dns.DnsFilterServer;
import com.sit.ipmanager.infrastructure.dns.DnsMessage;
import com.sit.ipmanager.infrastructure.dns.DnsPacketCodec;
import com.sit.ipmanager.infrastructure.dns.DnsQuestion;
import com.sit.ipmanager.infrastructure.dns.PacketCaptureDnsSniffer;
import com.sit.ipmanager.infrastructure.dns.UpstreamResolver;
import com.sit.ipmanager.infrastructure.persistence.DatabaseManager;
import com.sit.ipmanager.infrastructure.persistence.InMemoryDeviceRepository;
import com.sit.ipmanager.infrastructure.report.CsvReport;
import com.sit.ipmanager.infrastructure.web.BlockPageServer;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * This class is the main starting point of the Network IP Monitor and DNS
 * Filtering application. It brings together the different parts of the system
 * and prepares them to work as one application.
 *
 * It handles the initial setup of the network, registers known devices,
 * configures IP address management, and starts the monitoring services
 * responsible for detecting network problems and unusual device activity.
 *
 * It also sets up the DNS filtering system, including filtering rules,
 * query logging, caching, rate limiting, and communication with upstream
 * DNS servers.
 *
 * The application supports two operating modes:
 * <ul>
 *     <li>Interactive mode, where users can manage and monitor the network
 *     through a command-line interface.</li>
 *     <li>Demonstration mode, where the application runs predefined tests
 *     to verify network monitoring, DNS filtering, and reporting features.</li>
 * </ul>
 *
 * After initialization, the application can monitor connected devices,
 * evaluate DNS requests, block unwanted domains, and generate reports
 * containing network activity and DNS usage information.
 *
 * This class mainly coordinates the different services rather than
 * implementing their individual operations.
 */
public class NetworkMonitorApplication {

    /**
     * Starts the application and initializes the services needed for network
     * monitoring and DNS filtering.
     *
     * It reads the application settings, prepares the network configuration,
     * registers devices, and creates the services used for monitoring and
     * filtering. Depending on the selected configuration, it either starts
     * the interactive command-line mode or runs the demonstration checks.
     *
     * @param args command-line arguments used to configure the application
     */
    public static void main(String[] args) {
        AppConfig config = AppConfig.fromArgs(args);
        boolean verbose = !config.interactiveCli();

        if (verbose) {
            System.out.println("==================================================================");
            System.out.println("   NETWORK IP MONITOR & DNS FILTERING DAEMON - INITIALIZING      ");
            System.out.println("==================================================================");
        }
        AuditService auditService = new AuditService();
        NetworkInterfaceInspector interfaceInspector = new NetworkInterfaceInspector();
        Optional<NetworkInterfaceInspector.InterfaceInfo> primaryIf = interfaceInspector.findPrimaryInterface();

        Subnet primarySubnet = config.interactiveCli() && primaryIf.isPresent()
                ? primaryIf.get().subnet()
                : new Subnet("Computer Lab Subnet", "192.168.1.0/24");
        IpPoolService poolService = new IpPoolService(primarySubnet);
        if (!config.interactiveCli()) {
            poolService.reserve(IPAddress.parse("192.168.1.1"), "Default Gateway");
            auditService.record("system", "RESERVE_IP", "192.168.1.1", "Default Gateway");
        }
        if (verbose) {
            System.out.println("[BOOTSTRAP] Subnet configured: " + primarySubnet);
            System.out.println("            Total usable capacity: " + primarySubnet.getTotalHosts()
                    + ", Available: " + poolService.getAvailableCount());
        }
        // 2. Initialize Repositories, Inventory, Device Groups, ARP Parser & Vendor Lookup
        DeviceRepository deviceRepo = new InMemoryDeviceRepository();
        InventoryService inventoryService = new InventoryService(deviceRepo);
        DeviceGroupService groupService = new DeviceGroupService();
        DeviceGroup labGroup = groupService.createGroup("Lab Workstations", "Authorized classroom PCs");
        ArpTableParser arpParser = new ArpTableParser();
        VendorLookup vendorLookup = new VendorLookup();
        Device adminWorkstation = inventoryService.registerOrUpdate(
                IPAddress.parse("192.168.1.10"), MacAddress.parse("00:1A:2B:3C:4D:5E"), "admin-pc");
        groupService.assignDevice(labGroup.getId(), adminWorkstation.getMacAddress());
        if (verbose) {
            System.out.println("[BOOTSTRAP] Known host registered: " + adminWorkstation.getHostname()
                    + " [" + adminWorkstation.getIpAddress() + " / " + adminWorkstation.getMacAddress()
                    + " | " + vendorLookup.resolveVendor(adminWorkstation.getMacAddress()) + "]");
        }
        if (!config.interactiveCli()) {
            String sampleArpSnapshot = """
                    192.168.1.10          00-1a-2b-3c-4d-5e     dynamic
                    192.168.1.25          08-00-27-aa-bb-cc     dynamic
                    192.168.1.255         ff-ff-ff-ff-ff-ff     static
                    """;
            Map<IPAddress, MacAddress> parsedArp = arpParser.parse(sampleArpSnapshot);
            parsedArp.forEach((ip, mac) -> inventoryService.registerOrUpdate(ip, mac, "lan-host-" + ip));
        }
        // 3. Initialize Live OS Discovery, Anomaly Detectors & Monitoring Pipeline
        ScanService scanService = new ScanService(new LiveArpDiscoveryStrategy());
        List<com.sit.ipmanager.core.port.Detector> detectors = List.of(
                new DuplicateIpDetector(),
                new UnknownDeviceDetector(List.of(adminWorkstation.getMacAddress())),
                new AvailabilityDetector(config.offlineThreshold())
        );
        MonitoringService monitoringService = new MonitoringService(scanService, inventoryService, detectors);
        if (verbose) {
            monitoringService.addListener(new MonitoringListener() {
                @Override
                public void onAlertsRaised(List<Alert> alerts) {
                    alerts.forEach(alert -> System.out.println("[ALERT] " + alert));
                }
            });
        }
        List<Alert> initialAlerts = monitoringService.evaluateDetectors(inventoryService.getDevicesInSubnet(primarySubnet));
        if (verbose && !initialAlerts.isEmpty()) {
            initialAlerts.forEach(alert -> System.out.println("[DETECTOR] " + alert));
        }
        // 4. Initialize DNS Filter Engine, Schedule Evaluator, Codec, Cache & Rate Limiter
        FilterEngine filterEngine = new FilterEngine();
        RuleService ruleService = new RuleService(filterEngine);
        QueryLogService queryLogService = new QueryLogService(5000);
        QueryRecorder queryRecorder = new QueryRecorder(filterEngine, queryLogService);
        DnsCache dnsCache = new DnsCache(512);
        DnsPacketCodec packetCodec = new DnsPacketCodec();
        ClientRateLimiter rateLimiter = new ClientRateLimiter(config.rateLimitPerWindow(), config.rateLimitWindow());
        BlockResponsePolicy blockResponse = BlockResponsePolicy.sinkhole(config.sinkholeIp());
        UpstreamResolver upstreamResolver = UpstreamResolver.single(
                config.upstreamHost(), config.upstreamPort(), Duration.ofSeconds(2));
        Schedule classHours = new Schedule(
                "sched-lab-hours",
                "Weekday Lab Hours",
                EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
                LocalTime.of(8, 0),
                LocalTime.of(18, 0),
                true
        );
        ScheduleEvaluator scheduleEvaluator = new ScheduleEvaluator();
        boolean filterActiveNow = scheduleEvaluator.isActive(classHours, LocalDateTime.of(2026, 12, 2, 10, 0));
        ruleService.addRule("malware-domain.com", BlockMode.BLOCK, "Known malicious host");
        ruleService.addRule("social-network.com", BlockMode.BLOCK, "Classroom distraction");
        ruleService.addRule("docs.social-network.com", BlockMode.ALLOW, "Educational exception");
        dnsCache.put("wikipedia.org", List.of(IPAddress.parse("198.35.26.96")), Duration.ofMinutes(5));
        auditService.record("admin", "LOAD_DNS_RULES", "FilterEngine", "Loaded " + ruleService.getAllRules().size() + " rules");
        if (verbose) {
            System.out.println("[BOOTSTRAP] DNS Filter active (" + ruleService.getAllRules().size()
                    + " rules, schedule active=" + filterActiveNow + ").");
        }
        CategoryClassifier classifier = new CategoryClassifier();
        UsageLogService usageLogService = new UsageLogService(queryLogService, classifier);
        ReportService reportService = new ReportService(inventoryService, queryLogService, classifier);
        CsvReport csvReport = new CsvReport();
        if (config.interactiveCli()) {
            IPAddress primaryLocalIp = primaryIf
                    .map(NetworkInterfaceInspector.InterfaceInfo::localIp)
                    .orElse(config.sinkholeIp());
            runInteractiveDaemon(
                    config,
                    primarySubnet,
                    primaryLocalIp,
                    monitoringService,
                    inventoryService,
                    ruleService,
                    queryLogService,
                    usageLogService,
                    dnsCache,
                    packetCodec,
                    queryRecorder,
                    blockResponse,
                    rateLimiter,
                    upstreamResolver,
                    reportService,
                    csvReport,
                    interfaceInspector,
                    auditService
            );
            return;
        }
        // 5. Run Live Filter, Packet Codec, Rate-Limit & Cache Verification
        System.out.println("\n--- Live DNS Query & Codec Test ---");
        IPAddress clientIp = IPAddress.parse("192.168.1.25");
        byte[] rawQueryPacket = packetCodec.encodeQuery(0x1A2B, "social-network.com", DnsQuestion.TYPE_A);
        DnsMessage decodedPacket = packetCodec.decode(rawQueryPacket);
        evaluateDnsRequest(clientIp, decodedPacket.primaryDomain(), rateLimiter, queryRecorder, dnsCache, blockResponse);
        evaluateDnsRequest(clientIp, "docs.social-network.com", rateLimiter, queryRecorder, dnsCache, blockResponse);
        evaluateDnsRequest(clientIp, "wikipedia.org", rateLimiter, queryRecorder, dnsCache, blockResponse);
        // 5b. Live UDP DnsFilterServer Loopback Verification
        DnsFilterServer.QueryEvaluator dnsEvaluator = (srcIp, domain) -> {
            FilterDecision decision = queryRecorder.recordEvaluation(srcIp, domain);
            DnsAnswer answer = blockResponse.answer(decision);
            return switch (answer.kind()) {
                case SINKHOLE -> new DnsFilterServer.DnsDecision.Sinkhole(answer.address());
                case NXDOMAIN -> new DnsFilterServer.DnsDecision.NxDomain();
                case FORWARD -> new DnsFilterServer.DnsDecision.Forward();
            };
        };
        try (DnsFilterServer dnsServer = new DnsFilterServer(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0),
                packetCodec,
                dnsEvaluator,
                rateLimiter,
                upstreamResolver::forward)) {
            dnsServer.start();
            try (DatagramSocket testClient = new DatagramSocket()) {
                testClient.setSoTimeout(2000);
                byte[] wireQuery = packetCodec.encodeQuery(0x4242, "malware-domain.com", DnsQuestion.TYPE_A);
                testClient.send(new DatagramPacket(
                        wireQuery, wireQuery.length, InetAddress.getLoopbackAddress(), dnsServer.getLocalPort()));
                byte[] respBuf = new byte[512];
                DatagramPacket respPacket = new DatagramPacket(respBuf, respBuf.length);
                testClient.receive(respPacket);
                DnsMessage liveResp = packetCodec.decode(
                        java.util.Arrays.copyOf(respPacket.getData(), respPacket.getLength()));
                System.out.printf("  %-28s -> LIVE UDP RESPONSE (txId=0x%04X, isResponse=%s, bytes=%d)%n",
                        liveResp.primaryDomain(), liveResp.transactionId(), liveResp.isResponse(), respPacket.getLength());
            }
        } catch (Exception e) {
            System.out.println("[WARN] Live UDP DNS loopback check skipped: " + e.getMessage());
        }
        // 6. Generate Structured Network & DNS Usage Report via ReportService + CsvReport
        Report report = reportService.buildNetworkAndDnsReport(primarySubnet);
        System.out.println("\n--- CSV Audit Report Preview ---");
        System.out.print(csvReport.render(report));
        System.out.println("\n[STATUS] Tracked devices: " + inventoryService.getTotalDeviceCount()
                + ", DNS queries logged: " + queryLogService.getTotalCount()
                + ", Blocked: " + queryLogService.getBlockedCount()
                + ", Cache hits: " + dnsCache.getHitCount()
                + ", Audit entries: " + auditService.count());
        System.out.println("==================================================================");
        System.out.println("   DAEMON INITIALIZATION COMPLETE - SYSTEM OPERATIONAL            ");
        System.out.println("==================================================================");
        System.out.println("Tip: run with --cli --dns-port=5353 --http-port=8080 for live interactive mode.");
    }

    /**
     * Starts the application in interactive mode and connects the monitoring,
     * DNS filtering, authentication, and command-line services.
     *
     * It starts the DNS filtering server and block page server, loads saved
     * settings and recent DNS queries, and prepares the command-line interface.
     * It also starts background network monitoring and manages packet capture
     * while the interactive session is running.
     *
     * @param config application settings, including server ports and DNS options
     * @param primarySubnet subnet used as the starting network range
     * @param primaryLocalIp local IP address used by the application
     * @param monitoringService service that checks devices and reports network alerts
     * @param inventoryService service that stores and manages known network devices
     * @param ruleService service that manages DNS filtering rules
     * @param queryLogService service that stores DNS query records
     * @param usageLogService service that records DNS usage information
     * @param dnsCache cache that stores previously resolved DNS information
     * @param packetCodec service that encodes and decodes DNS packets
     * @param queryRecorder service that evaluates and records DNS requests
     * @param blockResponse policy that determines the response to blocked DNS requests
     * @param rateLimiter controls how frequently a client can send DNS requests
     * @param upstreamResolver forwards allowed DNS requests to an upstream server
     * @param reportService service that prepares network and DNS reports
     * @param csvReport service that formats reports as CSV text
     * @param interfaceInspector service that checks available network interfaces
     * @param auditService service that records important application activities
     */
    private static void runInteractiveDaemon(
            AppConfig config,
            Subnet primarySubnet,
            IPAddress primaryLocalIp,
            MonitoringService monitoringService,
            InventoryService inventoryService,
            RuleService ruleService,
            QueryLogService queryLogService,
            UsageLogService usageLogService,
            DnsCache dnsCache,
            DnsPacketCodec packetCodec,
            QueryRecorder queryRecorder,
            BlockResponsePolicy blockResponse,
            ClientRateLimiter rateLimiter,
            UpstreamResolver upstreamResolver,
            ReportService reportService,
            CsvReport csvReport,
            NetworkInterfaceInspector interfaceInspector,
            AuditService auditService) {
        final java.util.concurrent.atomic.AtomicReference<IPAddress> activeSinkholeIp =
                new java.util.concurrent.atomic.AtomicReference<>(primaryLocalIp);
        DnsFilterServer.QueryEvaluator dnsEvaluator = (srcIp, domain) -> {
            FilterDecision decision = queryRecorder.recordEvaluation(srcIp, domain);
            if (decision.blocked()) {
                return new DnsFilterServer.DnsDecision.Sinkhole(activeSinkholeIp.get());
            }
            return new DnsFilterServer.DnsDecision.Forward();
        };
        final java.util.concurrent.atomic.AtomicReference<PacketCaptureDnsSniffer> activeSniffer =
                new java.util.concurrent.atomic.AtomicReference<>();
        try (DnsFilterServer dnsServer = new DnsFilterServer(
                new InetSocketAddress(config.dnsPort()),
                packetCodec,
                dnsEvaluator,
                rateLimiter,
                upstreamResolver::forward);
             BlockPageServer blockPageServer = new BlockPageServer(config.httpBlockPort())) {

            try {
                dnsServer.start();
            } catch (Exception ignored) {
            }
            String blockPageStatus;
            try {
                blockPageServer.start();
                blockPageStatus = "BlockPage HTTP:" + blockPageServer.getPort() + " ACTIVE";
            } catch (Exception e) {
                blockPageStatus = "BlockPage HTTP:" + config.httpBlockPort() + " FAILED (" + e.getMessage() + ")";
            }
            CliCommandProcessor cliProcessor = new CliCommandProcessor(
                    primarySubnet,
                    monitoringService,
                    inventoryService,
                    ruleService,
                    queryLogService,
                    usageLogService,
                    dnsCache,
                    reportService,
                    csvReport,
                    interfaceInspector,
                    auditService
            );
            DatabaseManager db = new DatabaseManager(java.nio.file.Path.of("ipmanager.db"));
            db.initialize();
            AdminAuthService authService = new AdminAuthService(db.adminUsers(), new PasswordHasher());
            if (db.adminUsers().findByUsername("admin").isEmpty()) {
                authService.createUser("admin", "admin123".toCharArray(), "ADMIN");
            }
            cliProcessor.setAuthService(authService);
            cliProcessor.setBlockRuleRepository(db.blockRules());
            // Restore persisted rules & recent DNS queries from SQLite
            db.blockRules().findEnabled().forEach(r ->
                    ruleService.addRule(r.getDomainPattern(), r.getMode(), r.getComment()));
            List<DnsQuery> savedQueries = db.dnsQueries().findRecent(500);
            for (int i = savedQueries.size() - 1; i >= 0; i--) {
                queryLogService.log(savedQueries.get(i));
            }
            queryRecorder.addListener((query, decision) -> {
                try {
                    db.dnsQueries().save(query);
                } catch (Exception ignored) {
                }
            });
            java.util.function.Consumer<IPAddress> startSnifferForIp = ip -> {
                PacketCaptureDnsSniffer prev = activeSniffer.getAndSet(null);
                if (prev != null) {
                    prev.close();
                }
                activeSinkholeIp.set(ip);
                PacketCaptureDnsSniffer next = new PacketCaptureDnsSniffer(
                        ip, packetCodec, dnsEvaluator, queryRecorder::recordEvaluation);
                next.start();
                activeSniffer.set(next);
                cliProcessor.setCaptureStatus(next.getStatusMessage());
            };
            startSnifferForIp.accept(primaryLocalIp);
            cliProcessor.setCaptureStatus(cliProcessor.getCaptureStatus() + " | " + blockPageStatus);
            cliProcessor.setOnSubnetSwitch(startSnifferForIp);
            cliProcessor.setOnBlockMessageChange(blockPageServer::setCustomMessage);
            monitoringService.addListener(new MonitoringListener() {
                @Override
                public void onAlertsRaised(List<Alert> alerts) {
                    cliProcessor.recordAlerts(alerts);
                }
            });
            monitoringService.runMonitoringCycle(primarySubnet);
            java.util.concurrent.ScheduledExecutorService bgScanner =
                    java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
                        Thread t = new Thread(r, "ndmf-bg-scanner");
                        t.setDaemon(true);
                        return t;
                    });
            bgScanner.scheduleAtFixedRate(() -> {
                try {
                    monitoringService.runMonitoringCycle(cliProcessor.getActiveSubnet());
                } catch (Exception ignored) {
                }
            }, 15, 15, java.util.concurrent.TimeUnit.SECONDS);
            try {
                new InteractiveCliShell(cliProcessor).runLoop();
            } finally {
                bgScanner.shutdownNow();
                PacketCaptureDnsSniffer s = activeSniffer.getAndSet(null);
                if (s != null) {
                    s.close();
                }
            }
        }
    }

    /**
     * Checks a DNS request and displays the result of the filtering decision.
     *
     * First, it checks whether the client has exceeded the allowed request
     * rate. If the request is allowed to continue, it evaluates the domain
     * against the filtering rules and determines whether to block it or allow
     * it. For allowed requests, it also checks whether the domain is already
     * available in the DNS cache.
     *
     * @param clientIp IP address of the device that sent the DNS request
     * @param domain domain name being requested
     * @param rateLimiter service that limits the number of requests from a client
     * @param recorder service that evaluates and records the DNS request
     * @param cache cache checked for previously stored DNS information
     * @param blockResponse policy that determines how blocked requests are answered
     */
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

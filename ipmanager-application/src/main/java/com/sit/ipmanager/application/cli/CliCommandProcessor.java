package com.sit.ipmanager.application.cli;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.filtering.RuleService;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.monitoring.MonitoringService;
import com.sit.ipmanager.application.report.ReportService;
import com.sit.ipmanager.application.security.AdminAuthService;
import com.sit.ipmanager.application.security.AuditService;
import com.sit.ipmanager.application.usage.AppResolver;
import com.sit.ipmanager.application.usage.IgnoreListService;
import com.sit.ipmanager.application.usage.SiteNameResolver;
import com.sit.ipmanager.application.usage.UsageLogService;
import com.sit.ipmanager.application.usage.UsageSummary;
import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.AppCatalogEntry;
import com.sit.ipmanager.core.model.BlockMode;
import com.sit.ipmanager.core.model.BlockRule;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DnsLogEntry;
import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.QueryDecision;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.LogParser;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.core.util.Validators;
import com.sit.ipmanager.infrastructure.discovery.NetworkInterfaceInspector;
import com.sit.ipmanager.infrastructure.dns.DnsCache;
import com.sit.ipmanager.infrastructure.logparser.CsvLogParser;
import com.sit.ipmanager.infrastructure.logparser.DnsmasqLogParser;
import com.sit.ipmanager.infrastructure.logparser.SquidLogParser;
import com.sit.ipmanager.infrastructure.report.CsvReport;
import com.sit.ipmanager.infrastructure.web.WindowsFirewallBlocker;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Handles commands entered through the application's interactive command-line
 * interface. This class connects the command-line interface to the services
 * responsible for network monitoring, device inventory, DNS filtering, usage
 * tracking, reporting, authentication, and audit records.
 *
 * It reads each command, identifies the requested operation, and calls the
 * appropriate service. Available operations include viewing network devices
 * and alerts, changing the active subnet, scanning the network, managing DNS
 * rules, checking usage information, importing logs, exporting reports, and
 * managing administrator sign-in.
 *
 * The class also keeps track of information needed by the interactive
 * interface, such as the selected device, recent alerts, live-feed filters,
 * and the current capture status. It coordinates these operations but relies
 * on the connected services to perform their individual tasks.
 */
public class CliCommandProcessor {

    private Subnet activeSubnet;
    private final MonitoringService monitoringService;
    private final InventoryService inventoryService;
    private final RuleService ruleService;
    private final QueryLogService queryLogService;
    private final UsageLogService usageLogService;
    private final DnsCache dnsCache;
    private final ReportService reportService;
    private final CsvReport csvReport;
    private final NetworkInterfaceInspector interfaceInspector;
    private final AuditService auditService;
    private final List<Alert> recentAlerts = new ArrayList<>();
    private final AppResolver appResolver = new AppResolver();
    private final SiteNameResolver siteNameResolver = new SiteNameResolver();
    private final IgnoreListService ignoreListService = new IgnoreListService();
    private AdminAuthService authService;
    private String authenticatedUser;
    private Device selectedDevice;
    private String liveFeedFilter = "";
    private int liveFeedOffset = 0;
    private String captureStatus = "Listening on UDP 5300";
    private java.util.function.Consumer<IPAddress> onSubnetSwitch;
    private java.util.function.Consumer<String> onBlockMessageChange;
    private com.sit.ipmanager.core.port.BlockRuleRepository blockRuleRepository;

    /**
     * Sets the repository used to save and remove DNS block rules.
     *
     * @param blockRuleRepository repository used to store block rules
     */
    public void setBlockRuleRepository(com.sit.ipmanager.core.port.BlockRuleRepository blockRuleRepository) {
        this.blockRuleRepository = blockRuleRepository;
    }

    /**
     * Sets the action that should run when the active subnet changes.
     *
     * @param onSubnetSwitch callback that receives the local IP address for the
     *                       selected subnet
     */
    public void setOnSubnetSwitch(java.util.function.Consumer<IPAddress> onSubnetSwitch) {
        this.onSubnetSwitch = onSubnetSwitch;
    }

    /**
     * Sets the action used to update the message shown on the block page.
     *
     * @param onBlockMessageChange callback that receives the new message
     */
    public void setOnBlockMessageChange(java.util.function.Consumer<String> onBlockMessageChange) {
        this.onBlockMessageChange = onBlockMessageChange;
    }

    /**
     * Creates a command processor and connects it to the application services.
     *
     * @param activeSubnet subnet that is initially monitored
     * @param monitoringService service used to scan the network and detect alerts
     * @param inventoryService service used to manage known network devices
     * @param ruleService service used to manage DNS filtering rules
     * @param queryLogService service used to store and retrieve DNS queries
     * @param usageLogService service used to summarize DNS usage
     * @param dnsCache cache containing previously resolved DNS information
     * @param reportService service used to build network and DNS reports
     * @param csvReport service used to format and write CSV reports
     * @param interfaceInspector service used to find available network interfaces
     * @param auditService service used to record important application actions
     */
    public CliCommandProcessor(
            Subnet activeSubnet,
            MonitoringService monitoringService,
            InventoryService inventoryService,
            RuleService ruleService,
            QueryLogService queryLogService,
            UsageLogService usageLogService,
            DnsCache dnsCache,
            ReportService reportService,
            CsvReport csvReport,
            NetworkInterfaceInspector interfaceInspector,
            AuditService auditService) {
        this.activeSubnet = Objects.requireNonNull(activeSubnet, "activeSubnet must not be null");
        this.monitoringService = Objects.requireNonNull(monitoringService, "monitoringService must not be null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
        this.ruleService = Objects.requireNonNull(ruleService, "ruleService must not be null");
        this.queryLogService = Objects.requireNonNull(queryLogService, "queryLogService must not be null");
        this.usageLogService = Objects.requireNonNull(usageLogService, "usageLogService must not be null");
        this.dnsCache = Objects.requireNonNull(dnsCache, "dnsCache must not be null");
        this.reportService = Objects.requireNonNull(reportService, "reportService must not be null");
        this.csvReport = Objects.requireNonNull(csvReport, "csvReport must not be null");
        this.interfaceInspector = Objects.requireNonNull(interfaceInspector, "interfaceInspector must not be null");
        this.auditService = Objects.requireNonNull(auditService, "auditService must not be null");
    }

    /**
     * Connects the administrator authentication service to this processor.
     *
     * @param authService service used to authenticate and create administrator accounts
     */
    public void setAuthService(AdminAuthService authService) {
        this.authService = authService;
    }

    /**
     * Returns the username of the currently signed-in user.
     *
     * @return signed-in username, or {@code null} when no user is signed in
     */
    public String getAuthenticatedUser() {
        return authenticatedUser;
    }

    /**
     * Gets recent DNS queries after applying the current live-feed filter.
     *
     * @param limit maximum number of queries to return
     * @return matching queries from the current live-feed position
     */
    public List<DnsQuery> getLiveQueries(int limit) {
        List<DnsQuery> all = queryLogService.getRecentQueries(500);
        List<DnsQuery> filtered;
        if (liveFeedFilter == null || liveFeedFilter.isBlank()) {
            filtered = all;
        } else {
            String f = liveFeedFilter.toLowerCase();
            filtered = all.stream()
                    .filter(q -> {
                        if ("blocked".equals(f)) return q.isBlocked();
                        if ("allowed".equals(f)) return !q.isBlocked();
                        return q.getDomain().contains(f)
                                || q.getClientIp().toString().contains(f)
                                || resolveAppName(q.getDomain()).toLowerCase().contains(f);
                    })
                    .toList();
        }
        int maxOffset = Math.max(0, filtered.size() - limit);
        if (liveFeedOffset > maxOffset) {
            liveFeedOffset = maxOffset;
        }
        return filtered.stream().skip(liveFeedOffset).limit(limit).toList();
    }

    /**
     * Returns the current position in the live DNS query feed.
     *
     * @return number of entries skipped from the newest query
     */
    public int getLiveFeedOffset() {
        return liveFeedOffset;
    }

    /**
     * Moves the live DNS query feed forward or backward.
     *
     * @param delta amount to change the current feed position by
     * @return message describing the new feed position
     */
    public String scrollLiveFeed(int delta) {
        liveFeedOffset = Math.max(0, liveFeedOffset + delta);
        return liveFeedOffset == 0
                ? "Live feed at top (newest)."
                : "Scrolled live feed to offset " + liveFeedOffset + " ('top' to return).";
    }

    /**
     * Finds a recognizable application or website name for a domain.
     *
     * @param domain domain name to identify
     * @return application name or a display name for the website
     */
    public String resolveAppName(String domain) {
        return appResolver.resolve(domain)
                .map(AppCatalogEntry::appName)
                .orElseGet(() -> siteNameResolver.resolveDisplayName(domain));
    }

    /**
     * Finds the MAC address of a tracked device using its IP address.
     *
     * @param ip IP address to look up
     * @return matching MAC address, or {@code "-"} when no match is found
     */
    public String resolveMacForIp(IPAddress ip) {
        if (ip == null) {
            return "-";
        }
        return inventoryService.getDevicesInSubnet(activeSubnet).stream()
                .filter(d -> d.getIpAddress().equals(ip))
                .map(d -> d.getMacAddress().toString())
                .findFirst()
                .orElse("-");
    }

    /**
     * Finds the hostname of a tracked device using its IP address.
     *
     * @param ip IP address to look up
     * @return device hostname, or {@code "-"} when no matching name is available
     */
    public String resolveDeviceNameForIp(IPAddress ip) {
        if (ip == null) {
            return "-";
        }
        return inventoryService.getDevicesInSubnet(activeSubnet).stream()
                .filter(d -> d.getIpAddress().equals(ip))
                .map(Device::getHostname)
                .filter(h -> h != null && !h.isBlank())
                .findFirst()
                .orElse("-");
    }

    /**
     * Returns the filter currently applied to the live DNS query feed.
     *
     * @return current filter text, or an empty string when no filter is active
     */
    public String getLiveFeedFilter() {
        return liveFeedFilter;
    }

    /**
     * Updates the status message shown for DNS packet capture.
     *
     * @param captureStatus new capture status; blank or {@code null} values are ignored
     */
    public void setCaptureStatus(String captureStatus) {
        if (captureStatus != null && !captureStatus.isBlank()) {
            this.captureStatus = captureStatus;
        }
    }

    /**
     * Returns the latest DNS packet-capture status message.
     *
     * @return current capture status
     */
    public String getCaptureStatus() {
        return captureStatus;
    }

    /**
     * Adds new alerts to the recent-alert list without adding duplicates.
     *
     * The list is kept in newest-first order and limited to the most recent
     * 100 alerts.
     *
     * @param alerts alerts received from the monitoring service
     */
    public synchronized void recordAlerts(List<Alert> alerts) {
        if (alerts == null || alerts.isEmpty()) {
            return;
        }
        for (Alert alert : alerts) {
            boolean alreadyExists = recentAlerts.stream()
                    .anyMatch(a -> a.getType() == alert.getType() && a.getMessage().equals(alert.getMessage()));
            if (!alreadyExists) {
                recentAlerts.add(0, alert);
            }
        }
        while (recentAlerts.size() > 100) {
            recentAlerts.remove(recentAlerts.size() - 1);
        }
    }

    /**
     * Returns the devices currently recorded in the active subnet.
     *
     * @return tracked devices in the active subnet
     */
    public List<Device> getTrackedDevices() {
        return inventoryService.getDevicesInSubnet(activeSubnet);
    }

    /**
     * Returns the device currently selected in the command-line interface.
     *
     * @return selected device, or {@code null} if none is selected
     */
    public Device getSelectedDevice() {
        return selectedDevice;
    }

    /**
     * Returns the subnet currently used by the command processor.
     *
     * @return active subnet
     */
    public Subnet getActiveSubnet() {
        return activeSubnet;
    }

    /**
     * Lists active IPv4 network interfaces available on this computer.
     *
     * @return active non-loopback IPv4 interface information
     */
    public List<NetworkInterfaceInspector.InterfaceInfo> getAvailableInterfaces() {
        return interfaceInspector.listActiveIpv4Interfaces();
    }

    public record CommandOutcome(String output, boolean shouldExit) {}

    /**
     * Reads a command-line entry and runs the matching command.
     *
     * @param rawLine complete command entered by the user
     * @return command output and whether the interactive shell should exit
     */
    public CommandOutcome execute(String rawLine) {
        if (rawLine == null || rawLine.isBlank()) {
            return new CommandOutcome("", false);
        }
        String[] parts = rawLine.trim().split("\\s+", 3);
        String cmd = parts[0].toLowerCase();

        return switch (cmd) {
            case "help", "?" -> new CommandOutcome(helpText(), false);
            case "exit", "quit" -> new CommandOutcome("Shutting down Network & DNS Monitor...", true);
            case "interfaces" -> new CommandOutcome(listInterfaces(), false);
            case "subnet" -> new CommandOutcome(switchSubnet(parts), false);
            case "scan" -> new CommandOutcome(runScan(), false);
            case "devices" -> new CommandOutcome(handleDevicesCommand(parts), false);
            case "device" -> new CommandOutcome(inspectDevice(parts), false);
            case "cutoff" -> new CommandOutcome(cutoffDevice(parts, true), false);
            case "restore" -> new CommandOutcome(cutoffDevice(parts, false), false);
            case "block" -> new CommandOutcome(addRule(parts, BlockMode.BLOCK), false);
            case "allow" -> new CommandOutcome(addRule(parts, BlockMode.ALLOW), false);
            case "unblock" -> new CommandOutcome(removeRuleByDomain(parts), false);
            case "rules" -> new CommandOutcome(listRules(), false);
            case "apps" -> new CommandOutcome(listApps(parts), false);
            case "websites" -> new CommandOutcome(listWebsites(), false);
            case "systems" -> new CommandOutcome(listSystems(), false);
            case "allow-app" -> new CommandOutcome(ruleByApp(parts, BlockMode.ALLOW), false);
            case "block-app" -> new CommandOutcome(ruleByApp(parts, BlockMode.BLOCK), false);
            case "block-msg" -> new CommandOutcome(setBlockMessage(rawLine), false);
            case "ignore" -> new CommandOutcome(addIgnore(parts), false);
            case "unignore" -> new CommandOutcome(removeIgnore(parts), false);
            case "logs" -> new CommandOutcome(handleLogsCommand(parts), false);
            case "up", "prev" -> new CommandOutcome(scrollLiveFeed(-10), false);
            case "down", "next" -> new CommandOutcome(scrollLiveFeed(10), false);
            case "top", "live" -> new CommandOutcome(scrollLiveFeed(-Integer.MAX_VALUE / 2), false);
            case "scroll" -> new CommandOutcome(handleScrollCommand(parts), false);
            case "log-add", "simulate" -> new CommandOutcome(simulateLog(parts), false);
            case "import-logs" -> new CommandOutcome(importLogs(parts), false);
            case "stats" -> new CommandOutcome(usageStats(), false);
            case "alerts" -> new CommandOutcome(listAlerts(), false);
            case "report" -> new CommandOutcome(exportReport(parts), false);
            case "status" -> new CommandOutcome(statusSummary(), false);
            case "login" -> new CommandOutcome(login(parts), false);
            case "logout" -> new CommandOutcome(logout(), false);
            case "whoami" -> new CommandOutcome(whoami(), false);
            case "create-admin" -> new CommandOutcome(createAdmin(parts), false);
            default -> new CommandOutcome("Unknown command: '" + cmd + "'. Type 'help' for commands.", false);
        };
    }

    private String helpText() {
        return """
                Commands (all <= 54 chars):
                  interfaces          | subnet [N] | subnet <cidr>
                  scan                | devices | devices [N]
                  device <ip|N>       | cutoff <N|ip> | restore <N|ip>
                  alerts | status     | block <domain|app>
                  allow <domain>      | unblock <domain> | rules
                  apps | websites     | systems
                  block-app <app>     | allow-app <app>
                  block-msg <text>    | ignore / unignore <d>
                  logs [n|clear|flt]  | up | down | top
                  log-add <ip> <dom>  | import-logs <fmt> <p>
                  stats | report      | login <u> <p> | logout
                  whoami              | create-admin <u> <p>
                  help                | exit | quit""";
    }

    private String login(String[] parts) {
        if (authService == null) {
            return "Auth service is not configured.";
        }
        if (parts.length < 3 || parts[1].isBlank() || parts[2].isBlank()) {
            return "Usage: login <username> <password>";
        }
        String username = parts[1].trim();
        char[] password = parts[2].trim().toCharArray();
        return authService.authenticate(username, password)
                .map(user -> {
                    this.authenticatedUser = user.getUsername();
                    auditService.record(authenticatedUser, "CLI_LOGIN", authenticatedUser, "Admin signed in via CLI");
                    return "Signed in as " + authenticatedUser + " (" + user.getRole() + ").";
                })
                .orElse("Invalid username or password.");
    }

    private String logout() {
        if (authenticatedUser == null) {
            return "Not currently signed in.";
        }
        String prev = authenticatedUser;
        authenticatedUser = null;
        return "Signed out (" + prev + ").";
    }

    private String whoami() {
        return authenticatedUser != null ? "Signed in as: " + authenticatedUser : "Not signed in (guest).";
    }

    private String createAdmin(String[] parts) {
        if (authService == null) {
            return "Auth service is not configured.";
        }
        if (parts.length < 3 || parts[1].isBlank() || parts[2].isBlank()) {
            return "Usage: create-admin <username> <password>";
        }
        try {
            var created = authService.createUser(parts[1].trim(), parts[2].trim().toCharArray(), "ADMIN");
            auditService.record(authenticatedUser != null ? authenticatedUser : "system",
                    "CREATE_ADMIN", created.getUsername(), "Created admin account via CLI");
            return "Created admin account: " + created.getUsername();
        } catch (RuntimeException ex) {
            return "Error: " + ex.getMessage();
        }
    }

    private String listInterfaces() {
        List<NetworkInterfaceInspector.InterfaceInfo> ifs = interfaceInspector.listActiveIpv4Interfaces();
        if (ifs.isEmpty()) {
            return "No active non-loopback IPv4 interfaces found.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ifs.size(); i++) {
            NetworkInterfaceInspector.InterfaceInfo info = ifs.get(i);
            sb.append(String.format("[%d] %-15s subnet=%-18s %s%n",
                    i + 1,
                    info.localIp(),
                    info.subnet().getCidr(),
                    info.displayName()));
        }
        return sb.toString().stripTrailing();
    }

    private String switchSubnet(String[] parts) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return "Active subnet: " + activeSubnet + "\nUsage: subnet <cidr|N> (run 'interfaces' to see N)";
        }
        String target = parts[1].trim();
        if (target.startsWith("[") && target.endsWith("]") && target.length() >= 3) {
            target = target.substring(1, target.length() - 1).trim();
        }
        try {
            IPAddress interfaceIp = null;
            if (target.chars().allMatch(Character::isDigit) && !target.isEmpty()) {
                List<NetworkInterfaceInspector.InterfaceInfo> ifs = interfaceInspector.listActiveIpv4Interfaces();
                int idx = Integer.parseInt(target);
                if (idx < 1 || idx > ifs.size()) {
                    return "Interface [" + idx + "] not found. Run 'interfaces'.";
                }
                NetworkInterfaceInspector.InterfaceInfo chosen = ifs.get(idx - 1);
                this.activeSubnet = chosen.subnet();
                interfaceIp = chosen.localIp();
            } else {
                this.activeSubnet = new Subnet("Custom Subnet", target);
                interfaceIp = interfaceInspector.listActiveIpv4Interfaces().stream()
                        .filter(i -> activeSubnet.contains(i.localIp()))
                        .map(NetworkInterfaceInspector.InterfaceInfo::localIp)
                        .findFirst()
                        .orElse(null);
            }
            if (onSubnetSwitch != null && interfaceIp != null) {
                onSubnetSwitch.accept(interfaceIp);
            }
            runScan();
            return "Switched to " + activeSubnet + " (" + captureStatus + ")";
        } catch (RuntimeException ex) {
            return "Invalid subnet/index: " + ex.getMessage();
        }
    }

    private String runScan() {
        MonitoringService.CycleSummary summary = monitoringService.runMonitoringCycle(activeSubnet);
        recordAlerts(summary.alerts());
        return "Scan complete for " + activeSubnet.getCidr()
                + ": devices=" + summary.devicesInSubnet().size()
                + ", alerts=" + summary.alerts().size();
    }

    private String handleDevicesCommand(String[] parts) {
        if (parts.length >= 2 && !parts[1].isBlank()) {
            return inspectDevice(parts);
        }
        return listDevices();
    }

    private String listDevices() {
        List<Device> devices = inventoryService.getDevicesInSubnet(activeSubnet);
        if (devices.isEmpty()) {
            return "(no tracked devices)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < devices.size(); i++) {
            Device d = devices.get(i);
            String marker = selectedDevice != null && selectedDevice.getMacAddress().equals(d.getMacAddress()) ? "*" : " ";
            sb.append(String.format("%s[%d] %-15s | %-17s | %-20s | %s%n",
                    marker, i + 1, d.getIpAddress(), d.getMacAddress(), d.getHostname(), d.getStatus()));
        }
        return sb.toString().stripTrailing();
    }

    private String inspectDevice(String[] parts) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return "Usage: devices [N] or device <ip> (e.g. devices [1])";
        }
        String target = parts[1].trim();
        if (target.startsWith("[") && target.endsWith("]") && target.length() >= 3) {
            target = target.substring(1, target.length() - 1).trim();
        }
        IPAddress ip;
        List<Device> devices = inventoryService.getDevicesInSubnet(activeSubnet);
        if (target.chars().allMatch(Character::isDigit) && !target.isEmpty()) {
            int idx = Integer.parseInt(target);
            if (idx < 1 || idx > devices.size()) {
                return "Device [" + idx + "] not found. Valid range: 1.." + devices.size();
            }
            Device chosen = devices.get(idx - 1);
            this.selectedDevice = chosen;
            ip = chosen.getIpAddress();
        } else {
            try {
                ip = IPAddress.parse(target);
                this.selectedDevice = devices.stream()
                        .filter(d -> d.getIpAddress().equals(ip))
                        .findFirst()
                        .orElse(null);
            } catch (RuntimeException ex) {
                return "Invalid device index or IP: " + target;
            }
        }
        StringBuilder sb = new StringBuilder();
        devices.stream()
                .filter(d -> d.getIpAddress().equals(ip))
                .findFirst()
                .ifPresentOrElse(
                        d -> sb.append(String.format("Device: %s | MAC=%s | Hostname=%s | Status=%s%n",
                                d.getIpAddress(), d.getMacAddress(), d.getHostname(), d.getStatus())),
                        () -> sb.append("Device: ").append(ip).append(" (not in active subnet inventory)\n"));

        UsageSummary summary = usageLogService.summarizeClient(ip, 10);
        sb.append(String.format("Queries: Total=%d | Allowed=%d | Blocked=%d (%.1f%%)%n",
                summary.totalQueries(), summary.allowedQueries(), summary.blockedQueries(), summary.blockedPercentage()));
        sb.append("Categories: ").append(summary.categoryCounts()).append('\n');
        sb.append("Top Domains: ").append(summary.topDomains()).append('\n');

        List<DnsQuery> recent = queryLogService.findByClientIp(ip);
        int from = Math.max(0, recent.size() - 20);
        sb.append(CliTableFormatter.formatQueries(recent.subList(from, recent.size())).stripTrailing());
        return sb.toString().stripTrailing();
    }

    private String addRule(String[] parts, BlockMode mode) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return "Usage: " + mode.name().toLowerCase() + " <domain|app>";
        }
        String domain = parts[1].trim();
        if (!domain.contains(".")) {
            String appResult = ruleByApp(parts, mode);
            if (!appResult.startsWith("No app matched")) {
                return appResult;
            }
        }
        String comment = parts.length >= 3 ? parts[2].trim() : "Added via CLI";
        try {
            BlockRule rule = ruleService.addRule(domain, mode, comment);
            if (blockRuleRepository != null) {
                blockRuleRepository.save(rule);
            }
            dnsCache.invalidate(domain);
            String fwStatus = mode == BlockMode.BLOCK
                    ? " | " + WindowsFirewallBlocker.blockDomainIps(rule.getDomainPattern())
                    : "";
            if (mode == BlockMode.ALLOW) {
                WindowsFirewallBlocker.unblockDomainIps(rule.getDomainPattern());
            }
            auditService.record("cli-admin", "ADD_" + mode.name() + "_RULE", domain, comment);
            return mode + " rule added: " + rule.getDomainPattern() + fwStatus;
        } catch (IllegalArgumentException e) {
            return "Invalid domain: " + e.getMessage();
        }
    }

    private String cutoffDevice(String[] parts, boolean block) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return "Usage: " + (block ? "cutoff" : "restore") + " <N|ip> (e.g. cutoff [1])";
        }
        String target = parts[1].trim();
        if (target.startsWith("[") && target.endsWith("]") && target.length() >= 3) {
            target = target.substring(1, target.length() - 1).trim();
        }
        List<Device> devices = inventoryService.getDevicesInSubnet(activeSubnet);
        String ipStr;
        if (target.chars().allMatch(Character::isDigit) && !target.isEmpty()) {
            int idx = Integer.parseInt(target);
            if (idx < 1 || idx > devices.size()) {
                return "Device [" + idx + "] not found. Valid range: 1.." + devices.size();
            }
            ipStr = devices.get(idx - 1).getIpAddress().toString();
        } else {
            try {
                ipStr = IPAddress.parse(target).toString();
            } catch (RuntimeException ex) {
                return "Invalid device index or IP: " + target;
            }
        }
        String res = block ? WindowsFirewallBlocker.blockClientIp(ipStr)
                : WindowsFirewallBlocker.unblockClientIp(ipStr);
        auditService.record(authenticatedUser != null ? authenticatedUser : "cli-admin",
                block ? "CUTOFF_DEVICE" : "RESTORE_DEVICE", ipStr, res);
        return res;
    }

    private String setBlockMessage(String rawLine) {
        String msg = rawLine.trim().replaceFirst("(?i)^block-msg\\s*", "").trim();
        if (msg.isEmpty()) {
            return "Usage: block-msg <custom message shown on blocked page>";
        }
        if (onBlockMessageChange != null) {
            onBlockMessageChange.accept(msg);
        }
        auditService.record(authenticatedUser != null ? authenticatedUser : "cli-admin",
                "SET_BLOCK_MESSAGE", "BlockPageServer", msg);
        return "Block page message updated: \"" + msg + "\"";
    }

    private String removeRuleByDomain(String[] parts) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return "Usage: unblock <domain>";
        }
        String normalized = Validators.normalizeDomain(parts[1]);
        List<String> matchingIds = ruleService.getAllRules().stream()
                .filter(r -> r.getDomainPattern().equals(normalized))
                .map(BlockRule::getId)
                .toList();
        if (matchingIds.isEmpty()) {
            return "No rule found for domain: " + normalized;
        }
        int removedCount = 0;
        for (String id : matchingIds) {
            if (ruleService.removeRule(id)) {
                removedCount++;
            }
        }
        dnsCache.invalidate(normalized);
        WindowsFirewallBlocker.unblockDomainIps(normalized);
        if (blockRuleRepository != null) {
            blockRuleRepository.deleteByDomain(normalized);
        }
        auditService.record("cli-admin", "REMOVE_RULE", normalized, "Removed " + removedCount + " rule(s)");
        return "Removed " + removedCount + " rule(s) for " + normalized;
    }

    private String listRules() {
        return CliTableFormatter.formatRules(ruleService.getAllRules()).stripTrailing();
    }

    private String listApps(String[] parts) {
        List<AppCatalogEntry> all = appResolver.listAll();
        if (parts.length < 2 || parts[1].isBlank()) {
            long distinctApps = appResolver.countDistinctApps();
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("App Catalog: %d distinct apps across %d domains%n", distinctApps, all.size()));
            sb.append("Categories:\n");
            all.stream()
                    .collect(java.util.stream.Collectors.groupingBy(
                            AppCatalogEntry::category,
                            java.util.stream.Collectors.mapping(AppCatalogEntry::appName, java.util.stream.Collectors.toSet())))
                    .entrySet().stream()
                    .sorted(java.util.Map.Entry.comparingByKey())
                    .forEach(e -> sb.append(String.format("  %-14s : %d apps%n", e.getKey(), e.getValue().size())));
            sb.append("Use 'apps <name|category>' (e.g. 'apps ai', 'apps chatgpt') or 'apps all'.");
            return sb.toString();
        }
        String query = java.util.Arrays.stream(parts, 1, parts.length)
                .collect(java.util.stream.Collectors.joining(" "))
                .trim().toLowerCase();
        boolean showAll = "all".equals(query);
        List<AppCatalogEntry> filtered = all.stream()
                .filter(e -> showAll
                        || e.appName().toLowerCase().contains(query)
                        || e.category().name().toLowerCase().contains(query)
                        || e.domainPattern().toLowerCase().contains(query))
                .sorted(java.util.Comparator.comparing(AppCatalogEntry::appName))
                .toList();
        if (filtered.isEmpty()) {
            return "No apps matched '" + query + "'.";
        }
        StringBuilder sb = new StringBuilder();
        int limit = showAll ? filtered.size() : Math.min(filtered.size(), 80);
        for (int i = 0; i < limit; i++) {
            AppCatalogEntry e = filtered.get(i);
            sb.append(String.format("%-22s | %-13s | %s%n",
                    e.appName(), e.category(), e.domainPattern()));
        }
        if (filtered.size() > limit) {
            sb.append(String.format("... showing %d of %d matches. Narrow your query or use 'apps all'.",
                    limit, filtered.size()));
        }
        return sb.toString().stripTrailing();
    }

    private String listWebsites() {
        StringBuilder sb = new StringBuilder();
        siteNameResolver.listAll().entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByValue())
                .forEach(e -> sb.append(String.format("%-18s -> %s%n", e.getValue(), e.getKey())));
        return sb.toString().stripTrailing();
    }

    private String listSystems() {
        StringBuilder sb = new StringBuilder("System / Ignored Domains:\n");
        ignoreListService.listIgnored().stream().sorted()
                .forEach(d -> sb.append("  - ").append(d).append('\n'));
        return sb.toString().stripTrailing();
    }

    private String ruleByApp(String[] parts, BlockMode mode) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return "Usage: " + mode.name().toLowerCase() + "-app <appName>";
        }
        String rawQuery = java.util.Arrays.stream(parts, 1, parts.length)
                .collect(java.util.stream.Collectors.joining(" "))
                .trim();
        String app = rawQuery.toLowerCase();
        List<AppCatalogEntry> matches = appResolver.listAll().stream()
                .filter(e -> e.appName().toLowerCase().contains(app))
                .toList();
        if (matches.isEmpty()) {
            return "No app matched '" + rawQuery + "'. Run 'apps <query>' to search catalog.";
        }
        matches.forEach(e -> {
            BlockRule rule = ruleService.addRule(e.domainPattern(), mode, "App policy: " + e.appName());
            if (blockRuleRepository != null) {
                blockRuleRepository.save(rule);
            }
            dnsCache.invalidate(e.domainPattern());
            if (mode == BlockMode.BLOCK) {
                WindowsFirewallBlocker.blockDomainIps(e.domainPattern());
            } else {
                WindowsFirewallBlocker.unblockDomainIps(e.domainPattern());
            }
        });
        return mode + " rules applied for " + matches.size() + " domain(s) matching '" + rawQuery + "'.";
    }

    private String addIgnore(String[] parts) {
        if (parts.length < 2 || parts[1].isBlank()) return "Usage: ignore <domain>";
        ignoreListService.add(parts[1].trim());
        return "Added to system ignore list: " + parts[1].trim();
    }

    private String removeIgnore(String[] parts) {
        if (parts.length < 2 || parts[1].isBlank()) return "Usage: unignore <domain>";
        return ignoreListService.remove(parts[1].trim())
                ? "Removed from system ignore list: " + parts[1].trim()
                : "Not in ignore list: " + parts[1].trim();
    }

    private String handleScrollCommand(String[] parts) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return "Usage: up | down | top | scroll <up|down|top|N>";
        }
        String arg = parts[1].trim().toLowerCase();
        return switch (arg) {
            case "up" -> scrollLiveFeed(-10);
            case "down" -> scrollLiveFeed(10);
            case "top" -> scrollLiveFeed(-Integer.MAX_VALUE / 2);
            default -> {
                try {
                    int pos = Math.max(0, Integer.parseInt(arg));
                    liveFeedOffset = pos;
                    yield "Scrolled live feed to offset " + liveFeedOffset + ".";
                } catch (NumberFormatException ex) {
                    yield "Usage: up | down | top | scroll <up|down|top|N>";
                }
            }
        };
    }

    private String handleLogsCommand(String[] parts) {
        if (parts.length >= 2) {
            String sub = parts[1].trim().toLowerCase();
            if ("clear".equals(sub)) {
                queryLogService.clear();
                liveFeedFilter = "";
                return "Live DNS log feed cleared.";
            }
            if ("filter".equals(sub)) {
                String filterVal = parts.length >= 3 ? parts[2].trim() : "";
                liveFeedFilter = "all".equalsIgnoreCase(filterVal) ? "" : filterVal;
                return liveFeedFilter.isEmpty()
                        ? "Live feed filter cleared (showing all)."
                        : "Live feed filtered by: " + liveFeedFilter;
            }
        }
        return listLogs(parts);
    }

    private String simulateLog(String[] parts) {
        if (parts.length < 3 || parts[1].isBlank() || parts[2].isBlank()) {
            return "Usage: log-add <clientIp> <domain>";
        }
        try {
            IPAddress ip = IPAddress.parse(parts[1].trim());
            String domain = Validators.normalizeDomain(parts[2].trim());
            boolean blocked = ruleService.getAllRules().stream()
                    .anyMatch(r -> r.isEnabled() && r.getMode() == BlockMode.BLOCK
                            && (domain.equals(r.getDomainPattern()) || domain.endsWith("." + r.getDomainPattern())));
            queryLogService.log(new DnsQuery(domain, ip, java.time.Instant.now(), blocked, blocked ? "CLI-RULE" : null));
            return "Logged: " + ip + " -> " + domain + " (" + (blocked ? "BLOCKED" : "ALLOWED") + ")";
        } catch (RuntimeException ex) {
            return "Error: " + ex.getMessage();
        }
    }

    private String importLogs(String[] parts) {
        if (parts.length < 3 || parts[1].isBlank() || parts[2].isBlank()) {
            return "Usage: import-logs <csv|dnsmasq|squid> <filePath>";
        }
        String fmt = parts[1].trim().toLowerCase();
        LogParser parser = switch (fmt) {
            case "csv" -> new CsvLogParser();
            case "dnsmasq" -> new DnsmasqLogParser();
            case "squid" -> new SquidLogParser();
            default -> null;
        };
        if (parser == null) return "Unsupported format: " + fmt + " (use csv, dnsmasq, or squid)";
        try {
            List<DnsLogEntry> entries = parser.parse(Path.of(parts[2].trim()));
            for (DnsLogEntry e : entries) {
                queryLogService.log(new DnsQuery(e.domain(), e.clientIp(), e.timestamp(),
                        e.decision() == QueryDecision.BLOCKED, "IMPORT-" + parser.formatName()));
            }
            return "Imported " + entries.size() + " log entries from " + parts[2].trim();
        } catch (Exception ex) {
            return "Import failed: " + ex.getMessage();
        }
    }

    private String listLogs(String[] parts) {
        int limit = 15;
        if (parts.length >= 2) {
            try {
                limit = Math.max(1, Integer.parseInt(parts[1]));
            } catch (NumberFormatException ignored) {
            }
        }
        List<DnsQuery> queries = queryLogService.getRecentQueries(limit);
        return CliTableFormatter.formatQueries(queries).stripTrailing();
    }

    private String usageStats() {
        UsageSummary summary = usageLogService.summarizeRecent(1000, 5);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Total=%d | Allowed=%d | Blocked=%d (%.1f%%)%n",
                summary.totalQueries(), summary.allowedQueries(), summary.blockedQueries(), summary.blockedPercentage()));
        sb.append("Categories: ").append(summary.categoryCounts()).append('\n');
        sb.append("Top Domains: ").append(summary.topDomains());
        return sb.toString();
    }

    private String listAlerts() {
        return CliTableFormatter.formatAlerts(recentAlerts).stripTrailing();
    }

    private String exportReport(String[] parts) {
        String target = parts.length >= 2 && !parts[1].isBlank() ? parts[1].trim() : "build/network-dns-report.csv";
        try {
            Report report = reportService.buildNetworkAndDnsReport(activeSubnet);
            Path written = csvReport.writeToFile(report, Path.of(target));
            auditService.record("cli-admin", "EXPORT_CSV_REPORT", written.toString(), "CLI export");
            return "Report written to: " + written.toAbsolutePath();
        } catch (Exception e) {
            return "Failed to write report: " + e.getMessage();
        }
    }

    private String statusSummary() {
        return String.format(
                "Subnet=%s | Devices=%d | Rules=%d | Queries=%d (Blocked=%d) | CacheHits=%d | AuditEntries=%d",
                activeSubnet.getCidr(),
                inventoryService.getTotalDeviceCount(),
                ruleService.getAllRules().size(),
                queryLogService.getTotalCount(),
                queryLogService.getBlockedCount(),
                dnsCache.getHitCount(),
                auditService.count()
        );
    }
}

package com.sit.ipmanager.application.report;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.usage.CategoryClassifier;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.model.UsageCategory;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.core.report.ReportSection;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Creates structured network and DNS usage reports using information collected
 * by the application.
 *
 * <p>This service combines device inventory data with recent DNS query records
 * to provide an overview of the devices being monitored and how DNS queries
 * are distributed across different usage categories.
 *
 * <p>The generated report contains separate sections for tracked devices
 * and DNS usage statistics. It can then be used by other parts of the
 * application for reporting or exporting purposes.
 */
public class ReportService {

    private final InventoryService inventoryService;
    private final QueryLogService queryLogService;
    private final CategoryClassifier categoryClassifier;

    /**
     * Creates a report service with the components required to collect and
     * organize network information.
     *
     * <p>The inventory service provides device information, the query log
     * service supplies recent DNS queries, and the category classifier
     * determines the usage category of each queried domain.
     *
     * @param inventoryService service used to retrieve registered devices
     * @param queryLogService service used to retrieve recorded DNS queries
     * @param categoryClassifier service used to classify queried domains
     * @throws NullPointerException if any of the supplied services is null
     */
    public ReportService(
            InventoryService inventoryService,
            QueryLogService queryLogService,
            CategoryClassifier categoryClassifier) {
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
        this.queryLogService = Objects.requireNonNull(queryLogService, "queryLogService must not be null");
        this.categoryClassifier = Objects.requireNonNull(categoryClassifier, "categoryClassifier must not be null");
    }

    /**
     * Builds a report containing device inventory information and DNS usage
     * statistics for the specified subnet.
     *
     * <p>The report is created in two main sections:
     *
     * <ol>
     *   <li><b>Tracked Devices:</b> Lists the IP address, MAC address,
     *       hostname, and current status of each device found in the subnet.</li>
     *   <li><b>DNS Usage By Category:</b> Examines up to the 1,000 most recent
     *       DNS queries, classifies each queried domain, and counts how many
     *       queries belong to each usage category.</li>
     * </ol>
     *
     * <p>The report also includes its title and the time it was generated.
     *
     * @param subnet the subnet whose device information should be included
     * @return a report containing the device inventory and DNS usage sections
     * @throws NullPointerException if the subnet is null
     */
    public Report buildNetworkAndDnsReport(Subnet subnet) {
        Objects.requireNonNull(subnet, "subnet must not be null");

        List<Device> devices = inventoryService.getDevicesInSubnet(subnet);
        List<List<String>> deviceRows = devices.stream()
                .map(d -> List.of(
                        d.getIpAddress().toString(),
                        d.getMacAddress().toString(),
                        d.getHostname(),
                        d.getStatus().name()
                ))
                .toList();

        ReportSection deviceSection = new ReportSection(
                "Tracked Devices (" + subnet.getCidr() + ")",
                List.of("IP", "MAC", "Hostname", "Status"),
                deviceRows
        );

        List<DnsQuery> recentQueries = queryLogService.getRecentQueries(1000);
        Map<UsageCategory, Long> categoryCounts = new EnumMap<>(UsageCategory.class);
        for (DnsQuery q : recentQueries) {
            UsageCategory cat = categoryClassifier.classify(q.getDomain());
            categoryCounts.merge(cat, 1L, Long::sum);
        }

        List<List<String>> categoryRows = categoryCounts.entrySet().stream()
                .map(e -> List.of(e.getKey().name(), Long.toString(e.getValue())))
                .toList();

        ReportSection dnsSection = new ReportSection(
                "DNS Usage By Category",
                List.of("Category", "QueryCount"),
                categoryRows
        );

        return new Report("Network & DNS Audit Report", Instant.now(), List.of(deviceSection, dnsSection));
    }
}

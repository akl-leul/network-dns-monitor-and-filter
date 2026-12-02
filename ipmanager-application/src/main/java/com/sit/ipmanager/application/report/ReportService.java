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
 * Aggregates subnet device inventory and DNS query telemetry into structured
 * {@link Report} documents for export.
 */
public class ReportService {

    private final InventoryService inventoryService;
    private final QueryLogService queryLogService;
    private final CategoryClassifier categoryClassifier;

    public ReportService(
            InventoryService inventoryService,
            QueryLogService queryLogService,
            CategoryClassifier categoryClassifier) {
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
        this.queryLogService = Objects.requireNonNull(queryLogService, "queryLogService must not be null");
        this.categoryClassifier = Objects.requireNonNull(categoryClassifier, "categoryClassifier must not be null");
    }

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

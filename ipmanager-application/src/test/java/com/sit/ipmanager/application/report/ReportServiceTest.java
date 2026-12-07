package com.sit.ipmanager.application.report;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.usage.CategoryClassifier;
import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.infrastructure.persistence.InMemoryDeviceRepository;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {

    @Test
    void buildsStructuredNetworkAndDnsReport() {
        InventoryService inventory = new InventoryService(new InMemoryDeviceRepository());
        inventory.registerOrUpdate(IPAddress.parse("192.168.1.10"), MacAddress.parse("00:1A:2B:3C:4D:5E"), "admin-pc");

        QueryLogService queryLog = new QueryLogService(100);
        queryLog.log(new DnsQuery("youtube.com", IPAddress.parse("192.168.1.10"), Instant.now(), true, "rule-1"));

        ReportService service = new ReportService(inventory, queryLog, new CategoryClassifier());
        Report report = service.buildNetworkAndDnsReport(new Subnet("Lab", "192.168.1.0/24"));

        assertNotNull(report);
        assertFalse(report.sections().isEmpty());
    }
}

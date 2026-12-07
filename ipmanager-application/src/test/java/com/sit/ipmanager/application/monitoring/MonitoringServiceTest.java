package com.sit.ipmanager.application.monitoring;

import com.sit.ipmanager.application.detection.UnknownDeviceDetector;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.scan.FakeDiscoveryStrategy;
import com.sit.ipmanager.application.scan.ScanService;
import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.infrastructure.persistence.InMemoryDeviceRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MonitoringServiceTest {

    @Test
    void runsMonitoringCycleAndEmitsUnknownDeviceAlert() {
        DiscoveredHost rogue = new DiscoveredHost(
                IPAddress.parse("192.168.1.77"),
                MacAddress.parse("AA:BB:CC:11:22:33"),
                "rogue-pc",
                1L);
        ScanService scanService = new ScanService(new FakeDiscoveryStrategy(List.of(rogue)));
        InventoryService inventory = new InventoryService(new InMemoryDeviceRepository());
        MonitoringService monitoring = new MonitoringService(
                scanService, inventory, List.of(new UnknownDeviceDetector(List.of())));

        MonitoringService.CycleSummary summary = monitoring.runMonitoringCycle(new Subnet("Lab", "192.168.1.0/24"));
        assertEquals(1, summary.devicesInSubnet().size());
        assertEquals(1, summary.alerts().size());
    }
}

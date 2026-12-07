package com.sit.ipmanager.application.scan;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ScanServiceTest {

    @Test
    void executesScanUsingConfiguredDiscoveryStrategy() {
        DiscoveredHost host = new DiscoveredHost(
                IPAddress.parse("192.168.1.20"),
                MacAddress.parse("00:11:22:33:44:55"),
                "lab-20",
                1L);
        ScanService scanService = new ScanService(new FakeDiscoveryStrategy(List.of(host)));
        List<DiscoveredHost> results = scanService.executeScan(new Subnet("Lab", "192.168.1.0/24"));

        assertEquals(1, results.size());
        assertEquals("lab-20", results.get(0).hostname());
    }
}

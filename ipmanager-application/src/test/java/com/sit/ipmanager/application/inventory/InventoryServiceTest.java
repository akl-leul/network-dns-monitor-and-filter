package com.sit.ipmanager.application.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DeviceStatus;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.infrastructure.persistence.InMemoryDeviceRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryServiceTest {

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(new InMemoryDeviceRepository());
    }

    @Test
    void registerOrUpdateTracksNewAndExistingDevicesByMac() {
        MacAddress mac = MacAddress.parse("00:1A:2B:3C:4D:5E");
        Device created = inventoryService.registerOrUpdate(
                IPAddress.parse("192.168.1.10"), mac, "lab-pc-01");

        assertEquals(DeviceStatus.ONLINE, created.getStatus());
        assertEquals("lab-pc-01", created.getHostname());
        assertEquals(1, inventoryService.getTotalDeviceCount());

        inventoryService.markOffline(mac);
        assertTrue(inventoryService.getActiveDevices().isEmpty());

        Device updated = inventoryService.registerOrUpdate(
                IPAddress.parse("192.168.1.10"), mac, "lab-pc-01");
        assertEquals(DeviceStatus.ONLINE, updated.getStatus());
        assertEquals(1, inventoryService.getTotalDeviceCount());
        assertEquals(1, inventoryService.getActiveDevices().size());
    }

    @Test
    void getDevicesInSubnetFiltersBySubnetMembership() {
        Subnet labSubnet = new Subnet("Lab", "192.168.1.0/24");
        inventoryService.registerOrUpdate(
                IPAddress.parse("192.168.1.20"), MacAddress.parse("AA:BB:CC:DD:EE:01"), "lab-1");
        inventoryService.registerOrUpdate(
                IPAddress.parse("10.0.0.5"), MacAddress.parse("AA:BB:CC:DD:EE:02"), "office-1");

        List<Device> inLab = inventoryService.getDevicesInSubnet(labSubnet);
        assertEquals(1, inLab.size());
        assertEquals("lab-1", inLab.get(0).getHostname());
        assertTrue(inventoryService.getDevicesInSubnet(null).isEmpty());
    }
}

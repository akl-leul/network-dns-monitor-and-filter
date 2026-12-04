package com.sit.ipmanager.application.pool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sit.ipmanager.core.model.AllocationState;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.IpAllocation;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IpPoolServiceTest {

    @Test
    void allocateIsIdempotentForSameMacAndRespectsExhaustion() {
        IpPoolService pool = new IpPoolService(new Subnet("Tiny", "192.168.10.0/30"));
        assertEquals(2, pool.getAvailableCount());

        MacAddress mac1 = MacAddress.parse("AA:BB:CC:DD:EE:01");
        MacAddress mac2 = MacAddress.parse("AA:BB:CC:DD:EE:02");
        MacAddress mac3 = MacAddress.parse("AA:BB:CC:DD:EE:03");

        IpAllocation first = pool.allocate(mac1, "host-1").orElseThrow();
        IpAllocation same = pool.allocate(mac1, "host-1").orElseThrow();
        assertEquals(first.getIpAddress(), same.getIpAddress());

        Optional<IpAllocation> second = pool.allocate(mac2, "host-2");
        assertTrue(second.isPresent());
        assertEquals(0, pool.getAvailableCount());

        assertTrue(pool.allocate(mac3, "host-3").isEmpty());

        assertTrue(pool.release(first.getIpAddress()));
        assertFalse(pool.release(first.getIpAddress()));
        assertEquals(1, pool.getAvailableCount());
    }

    @Test
    void reserveMarksAddressReservedAndRejectsOutOfSubnetIp() {
        IpPoolService pool = new IpPoolService(new Subnet("Lab", "192.168.1.0/24"));
        IPAddress gateway = IPAddress.parse("192.168.1.1");

        pool.reserve(gateway, "Gateway");

        assertEquals(1, pool.getAllocations().size());
        assertEquals(AllocationState.RESERVED, pool.getAllocations().get(0).getState());

        assertThrows(IllegalArgumentException.class,
                () -> pool.reserve(IPAddress.parse("10.0.0.1"), "Wrong subnet"));
    }
}

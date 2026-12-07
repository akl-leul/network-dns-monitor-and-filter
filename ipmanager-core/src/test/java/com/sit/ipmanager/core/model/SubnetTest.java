package com.sit.ipmanager.core.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SubnetTest {

    @Test
    void computesUsableHostsAndContainment() {
        Subnet subnet = new Subnet("Lab", "192.168.1.0/24");
        assertEquals(254, subnet.getTotalHosts());
        assertTrue(subnet.contains(IPAddress.parse("192.168.1.42")));
        assertFalse(subnet.contains(IPAddress.parse("10.0.0.1")));
    }
}

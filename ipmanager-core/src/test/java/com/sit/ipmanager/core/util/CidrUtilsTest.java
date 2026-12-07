package com.sit.ipmanager.core.util;

import com.sit.ipmanager.core.model.IPAddress;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CidrUtilsTest {

    @Test
    void computesNetworkAndBroadcastAddresses() {
        IPAddress net = CidrUtils.networkAddress("192.168.1.0/24");
        IPAddress bcast = CidrUtils.broadcastAddress("192.168.1.0/24");
        assertEquals(IPAddress.parse("192.168.1.0"), net);
        assertEquals(IPAddress.parse("192.168.1.255"), bcast);
    }
}

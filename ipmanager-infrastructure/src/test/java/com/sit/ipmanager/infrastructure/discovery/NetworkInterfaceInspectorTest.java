package com.sit.ipmanager.infrastructure.discovery;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class NetworkInterfaceInspectorTest {

    @Test
    void listsActiveIpv4InterfacesWithoutThrowing() {
        NetworkInterfaceInspector inspector = new NetworkInterfaceInspector();
        List<NetworkInterfaceInspector.InterfaceInfo> interfaces = inspector.listActiveIpv4Interfaces();
        assertNotNull(interfaces);
    }
}

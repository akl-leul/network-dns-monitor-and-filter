package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IPAddressTest {

    @Test
    void parsesAndFormatsIPv4() {
        IPAddress ip = IPAddress.parse("192.168.1.25");
        assertEquals("192.168.1.25", ip.toString());
        assertEquals(IPAddress.parse("192.168.1.25"), ip);
    }

    @Test
    void rejectsInvalidIPv4() {
        assertThrows(InvalidAddressException.class, () -> IPAddress.parse("999.168.1.1"));
        assertThrows(InvalidAddressException.class, () -> IPAddress.parse("not-an-ip"));
    }
}

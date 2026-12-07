package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MacAddressTest {

    @Test
    void normalizesDashAndLowercaseFormats() {
        MacAddress m1 = MacAddress.parse("00-1a-2b-3c-4d-5e");
        MacAddress m2 = MacAddress.parse("00:1A:2B:3C:4D:5E");
        assertEquals("00:1A:2B:3C:4D:5E", m1.toString());
        assertEquals(m2, m1);
    }

    @Test
    void rejectsMalformedMac() {
        assertThrows(InvalidAddressException.class, () -> MacAddress.parse("00:1A:2B"));
    }
}

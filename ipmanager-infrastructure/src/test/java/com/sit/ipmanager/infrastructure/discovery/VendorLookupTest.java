package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.MacAddress;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VendorLookupTest {

    @Test
    void resolvesRegisteredAndUnknownVendors() {
        VendorLookup lookup = new VendorLookup();
        lookup.register("00:1A:2B", "Cisco Systems");
        assertEquals("Cisco Systems", lookup.resolveVendor(MacAddress.parse("00:1A:2B:3C:4D:5E")));
        assertEquals(VendorLookup.UNKNOWN_VENDOR, lookup.resolveVendor(MacAddress.parse("12:34:56:78:9A:BC")));
    }
}

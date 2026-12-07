package com.sit.ipmanager.core.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    @Test
    void normalizesDomainAndValidatesIpv4() {
        assertEquals("youtube.com", Validators.normalizeDomain("  YouTube.COM. "));
        assertTrue(Validators.isValidIpv4("10.0.0.1"));
        assertFalse(Validators.isValidIpv4("256.0.0.1"));
    }
}

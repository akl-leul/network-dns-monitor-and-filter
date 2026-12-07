package com.sit.ipmanager.application.usage;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SiteNameResolverTest {

    @Test
    void resolvesKnownSitesAndFallsBackToNormalizedDomain() {
        SiteNameResolver resolver = new SiteNameResolver();
        assertEquals("GitHub", resolver.resolveDisplayName("gist.github.com"));
        assertEquals("example.org", resolver.resolveDisplayName("EXAMPLE.ORG."));
    }
}

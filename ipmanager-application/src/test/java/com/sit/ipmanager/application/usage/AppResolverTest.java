package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.AppCatalogEntry;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class AppResolverTest {

    @Test
    void resolvesSubdomainsToKnownApps() {
        AppResolver resolver = new AppResolver();
        Optional<AppCatalogEntry> entry = resolver.resolve("m.youtube.com");
        assertTrue(entry.isPresent());
        assertEquals("YouTube", entry.get().appName());
    }
}

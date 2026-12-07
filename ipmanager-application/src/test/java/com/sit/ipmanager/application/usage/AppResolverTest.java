package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.AppCatalogEntry;
import com.sit.ipmanager.core.model.UsageCategory;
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

    @Test
    void loadsOverOneThousandDistinctAppsIncludingAiAndSocialMedia() {
        AppResolver resolver = new AppResolver();
        assertTrue(resolver.countDistinctApps() >= 1000,
                "Expected at least 1000 distinct apps, got " + resolver.countDistinctApps());

        Optional<AppCatalogEntry> chatgpt = resolver.resolve("api.chatgpt.com");
        assertTrue(chatgpt.isPresent());
        assertEquals("ChatGPT", chatgpt.get().appName());
        assertEquals(UsageCategory.AI, chatgpt.get().category());

        Optional<AppCatalogEntry> claude = resolver.resolve("claude.ai");
        assertTrue(claude.isPresent());
        assertEquals("Claude", claude.get().appName());
        assertEquals(UsageCategory.AI, claude.get().category());

        Optional<AppCatalogEntry> tiktok = resolver.resolve("v16.tiktokcdn.com");
        assertTrue(tiktok.isPresent());
        assertEquals("TikTok", tiktok.get().appName());
        assertEquals(UsageCategory.SOCIAL_MEDIA, tiktok.get().category());
    }
}

package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.AppCatalogEntry;
import com.sit.ipmanager.core.model.UsageCategory;
import com.sit.ipmanager.core.util.Validators;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Resolves domain names to known application names using suffix matching. */
public class AppResolver {

    private final Map<String, AppCatalogEntry> catalog = new ConcurrentHashMap<>();

    public AppResolver() {
        loadDefaults();
    }

    public AppResolver(List<AppCatalogEntry> entries) {
        if (entries != null) {
            entries.forEach(this::register);
        }
    }

    private void loadDefaults() {
        try (InputStream in = AppResolver.class.getResourceAsStream("/data/app_catalog.csv")) {
            if (in != null) {
                loadFromCsv(in);
                if (!catalog.isEmpty()) {
                    return;
                }
            }
        } catch (IOException ignored) {
            // Fall back to minimal built-in defaults below
        }
        register(new AppCatalogEntry("youtube.com", "YouTube", UsageCategory.STREAMING));
        register(new AppCatalogEntry("googlevideo.com", "YouTube", UsageCategory.STREAMING));
        register(new AppCatalogEntry("netflix.com", "Netflix", UsageCategory.STREAMING));
        register(new AppCatalogEntry("github.com", "GitHub", UsageCategory.PRODUCTIVITY));
        register(new AppCatalogEntry("stackoverflow.com", "Stack Overflow", UsageCategory.PRODUCTIVITY));
        register(new AppCatalogEntry("wikipedia.org", "Wikipedia", UsageCategory.EDUCATION));
        register(new AppCatalogEntry("facebook.com", "Facebook", UsageCategory.SOCIAL_MEDIA));
        register(new AppCatalogEntry("instagram.com", "Instagram", UsageCategory.SOCIAL_MEDIA));
        register(new AppCatalogEntry("cdninstagram.com", "Instagram", UsageCategory.SOCIAL_MEDIA));
        register(new AppCatalogEntry("ig.me", "Instagram", UsageCategory.SOCIAL_MEDIA));
        register(new AppCatalogEntry("fbcdn.net", "Instagram/Facebook", UsageCategory.SOCIAL_MEDIA));
        register(new AppCatalogEntry("whatsapp.net", "WhatsApp", UsageCategory.COMMUNICATION));
        register(new AppCatalogEntry("whatsapp.com", "WhatsApp", UsageCategory.COMMUNICATION));
        register(new AppCatalogEntry("chatgpt.com", "ChatGPT", UsageCategory.AI));
        register(new AppCatalogEntry("openai.com", "ChatGPT", UsageCategory.AI));
        register(new AppCatalogEntry("claude.ai", "Claude", UsageCategory.AI));
        register(new AppCatalogEntry("gemini.google.com", "Google Gemini", UsageCategory.AI));
        register(new AppCatalogEntry("steampowered.com", "Steam", UsageCategory.GAMING));
    }

    private void loadFromCsv(InputStream in) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("domain_pattern,")) {
                    continue;
                }
                String[] cols = trimmed.split(",", 3);
                if (cols.length < 3) {
                    continue;
                }
                String domain = cols[0].trim();
                String appName = cols[1].trim();
                UsageCategory category = parseCategory(cols[2].trim());
                if (!domain.isEmpty() && !appName.isEmpty()) {
                    register(new AppCatalogEntry(domain, appName, category));
                }
            }
        }
    }

    private static UsageCategory parseCategory(String raw) {
        try {
            return UsageCategory.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return UsageCategory.OTHER;
        }
    }

    public long countDistinctApps() {
        return catalog.values().stream()
                .map(AppCatalogEntry::appName)
                .distinct()
                .count();
    }

    public void register(AppCatalogEntry entry) {
        if (entry != null) {
            catalog.put(entry.domainPattern(), entry);
        }
    }

    public Optional<AppCatalogEntry> resolve(String domain) {
        if (domain == null || domain.isBlank()) {
            return Optional.empty();
        }
        String candidate = Validators.normalizeDomain(domain);
        while (!candidate.isEmpty()) {
            AppCatalogEntry found = catalog.get(candidate);
            if (found != null) {
                return Optional.of(found);
            }
            int dot = candidate.indexOf('.');
            if (dot < 0) {
                break;
            }
            candidate = candidate.substring(dot + 1);
        }
        return Optional.empty();
    }

    public List<AppCatalogEntry> listAll() {
        return List.copyOf(catalog.values());
    }
}

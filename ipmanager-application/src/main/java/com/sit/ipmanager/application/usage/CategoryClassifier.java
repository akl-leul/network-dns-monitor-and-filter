package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.UsageCategory;
import com.sit.ipmanager.core.util.Validators;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Classifies DNS domain names into {@link UsageCategory} buckets using exact
 * and parent-domain suffix matching.
 */
public class CategoryClassifier {

    private final Map<String, UsageCategory> domainCategories = new ConcurrentHashMap<>();

    public CategoryClassifier() {
        loadDefaults();
    }

    private void loadDefaults() {
        try (InputStream in = CategoryClassifier.class.getResourceAsStream("/data/app_catalog.csv")) {
            if (in != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String trimmed = line.trim();
                        if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("domain_pattern,")) {
                            continue;
                        }
                        String[] cols = trimmed.split(",", 3);
                        if (cols.length >= 3) {
                            try {
                                register(cols[0].trim(), UsageCategory.valueOf(cols[2].trim().toUpperCase()));
                            } catch (IllegalArgumentException ignored) {
                                // Skip unknown categories
                            }
                        }
                    }
                }
            }
        } catch (IOException ignored) {
            // Fall back to explicit defaults below
        }
        register("wikipedia.org", UsageCategory.EDUCATION);
        register("edu", UsageCategory.EDUCATION);
        register("github.com", UsageCategory.PRODUCTIVITY);
        register("api.github.com", UsageCategory.PRODUCTIVITY);
        register("stackoverflow.com", UsageCategory.PRODUCTIVITY);
        register("social-network.com", UsageCategory.SOCIAL_MEDIA);
        register("facebook.com", UsageCategory.SOCIAL_MEDIA);
        register("instagram.com", UsageCategory.SOCIAL_MEDIA);
        register("youtube.com", UsageCategory.STREAMING);
        register("netflix.com", UsageCategory.STREAMING);
        register("steampowered.com", UsageCategory.GAMING);
        register("malware-domain.com", UsageCategory.MALWARE);
    }

    public void register(String domainOrSuffix, UsageCategory category) {
        Objects.requireNonNull(category, "category must not be null");
        String normalized = Validators.normalizeDomain(domainOrSuffix);
        if (!normalized.isBlank()) {
            domainCategories.put(normalized, category);
        }
    }

    public UsageCategory classify(String domain) {
        if (domain == null || domain.isBlank()) {
            return UsageCategory.OTHER;
        }
        String candidate = Validators.normalizeDomain(domain);
        while (!candidate.isEmpty()) {
            UsageCategory found = domainCategories.get(candidate);
            if (found != null) {
                return found;
            }
            int dot = candidate.indexOf('.');
            if (dot < 0) {
                break;
            }
            candidate = candidate.substring(dot + 1);
        }
        return UsageCategory.OTHER;
    }
}

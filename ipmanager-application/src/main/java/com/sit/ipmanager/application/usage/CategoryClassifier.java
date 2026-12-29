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
 * Identifies the type of usage associated with a DNS domain name.
 *
 * The classifier maintains a collection of domain names and their assigned
 * usage categories, such as education, productivity, streaming, or social
 * media. When checking a domain, it looks for an exact match first and then
 * checks its parent domains until a matching category is found.
 *
 * The initial categories are loaded from the application catalog CSV file,
 * with additional built-in entries registered as defaults.
 */
public class CategoryClassifier {

    private final Map<String, UsageCategory> domainCategories = new ConcurrentHashMap<>();

    /**
     * Creates a category classifier and loads its initial domain categories.
     *
     * The constructor loads available entries from the application catalog
     * and then registers the built-in default categories.
     */
    public CategoryClassifier() {
        loadDefaults();
    }

    /**
     * Loads domain categories from the application catalog and registers
     * additional built-in defaults.
     *
     * The method reads the domain pattern and category columns from
     * /data/app_catalog.csv. Empty lines, comments, the CSV header, and
     * entries with unknown categories are skipped. If the file cannot be
     * read, the built-in defaults are still registered.
     */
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

    /**
     * Adds or updates the category assigned to a domain or domain suffix.
     *
     * The domain is normalized before it is stored. If the normalized value
     * is not blank, it is added to the category map. Registering a domain
     * that already exists replaces its previous category.
     *
     * @param domainOrSuffix the domain name or suffix to associate with a category
     * @param category the usage category to assign; must not be null
     * @throws NullPointerException if the category is null
     */
    public void register(String domainOrSuffix, UsageCategory category) {
        Objects.requireNonNull(category, "category must not be null");
        String normalized = Validators.normalizeDomain(domainOrSuffix);
        if (!normalized.isBlank()) {
            domainCategories.put(normalized, category);
        }
    }

    /**
     * Determines the usage category associated with a domain name.
     *
     * The domain is normalized first. The classifier checks for an exact
     * match and then progressively removes the leftmost part of the domain
     * to check its parent domains. This allows a registered parent domain
     * to provide a category for its subdomains as well.
     *
     * If the domain is null, blank, or has no matching entry, the method
     * returns {@link UsageCategory#OTHER}.
     *
     * @param domain the DNS domain name to classify
     * @return the matching usage category, or OTHER if no category is found
     */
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

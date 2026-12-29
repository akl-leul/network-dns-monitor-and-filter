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

/**
 * Identifies applications based on the domain names they use.
 *
 * The resolver keeps a catalog of known domain patterns and their
 * corresponding application names and usage categories. When a domain is
 * provided, it checks the domain and its parent domains until it finds a
 * matching catalog entry.
 *
 * The catalog can be loaded from a CSV resource or populated with built-in
 * entries. Additional entries can also be registered while the application
 * is running.
 */
public class AppResolver {

    private final Map<String, AppCatalogEntry> catalog = new ConcurrentHashMap<>();

    /**
     * Creates an application resolver and loads its default catalog.
     *
     * The resolver first attempts to read the application catalog from the
     * bundled CSV resource. If the resource is unavailable, cannot be read,
     * or does not provide any entries, the built-in default entries are used.
     */
    public AppResolver() {
        loadDefaults();
    }

    /**
     * Creates an application resolver using the supplied catalog entries.
     *
     * Each non-null entry is registered in the catalog. If the provided list
     * is null, the resolver starts with an empty catalog instead of loading
     * the default entries.
     *
     * @param entries the application catalog entries to register; may be null
     */
    public AppResolver(List<AppCatalogEntry> entries) {
        if (entries != null) {
            entries.forEach(this::register);
        }
    }

    /**
     * Loads the default application catalog.
     *
     * The method first looks for the app_catalog.csv resource under the
     * /data directory. If the file cannot be loaded or contains no valid
     * registered entries, a smaller built-in catalog is added instead.
     */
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

    /**
     * Reads application catalog entries from a CSV input stream.
     *
     * Each valid line is expected to contain a domain pattern, an application
     * name, and a usage category, separated by commas. Empty lines, comments,
     * the CSV header, and lines with fewer than three columns are skipped.
     * Entries with an empty domain or application name are also ignored.
     *
     * @param in the input stream containing the CSV catalog
     * @throws IOException if an error occurs while reading the input stream
     */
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

    /**
     * Converts a category name from the CSV file into a usage category.
     *
     * The supplied value is converted to uppercase before matching it against
     * the available {@link UsageCategory} values. If the value does not match
     * a known category, {@link UsageCategory#OTHER} is returned.
     *
     * @param raw the category name read from the CSV file
     * @return the matching usage category, or OTHER if no match is found
     */
    private static UsageCategory parseCategory(String raw) {
        try {
            return UsageCategory.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return UsageCategory.OTHER;
        }
    }

    /**
     * Counts how many different application names are currently in the catalog.
     *
     * Multiple domain patterns may belong to the same application, so each
     * application name is counted only once.
     *
     * @return the number of distinct application names in the catalog
     */
    public long countDistinctApps() {
        return catalog.values().stream()
                .map(AppCatalogEntry::appName)
                .distinct()
                .count();
    }

    /**
     * Adds an application entry to the catalog.
     *
     * If an entry with the same domain pattern already exists, it is replaced
     * by the new entry. Null entries are ignored.
     *
     * @param entry the application catalog entry to register
     */
    public void register(AppCatalogEntry entry) {
        if (entry != null) {
            catalog.put(entry.domainPattern(), entry);
        }
    }

    /**
     * Looks up the application associated with a domain name.
     *
     * The supplied domain is first normalized using
     * {@link Validators#normalizeDomain(String)}. The resolver then checks
     * the complete domain and progressively removes the leftmost part until
     * it finds a matching catalog entry or runs out of domain parts.
     *
     * For example, a lookup for a subdomain may still match an entry
     * registered for its parent domain.
     *
     * @param domain the domain name to look up
     * @return an Optional containing the matching catalog entry, or an empty
     *         Optional if the domain is null, blank, or has no matching entry
     */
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

    /**
     * Returns a snapshot of all application entries currently in the catalog.
     *
     * The returned list cannot be modified, and changes made to the catalog
     * after this method is called will not change the returned list.
     *
     * @return an unmodifiable list containing the current catalog entries
     */
    public List<AppCatalogEntry> listAll() {
        return List.copyOf(catalog.values());
    }
}

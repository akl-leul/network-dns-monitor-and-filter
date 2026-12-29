package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.SiteName;
import com.sit.ipmanager.core.util.Validators;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Converts raw domain names into more readable website display names.
 *
 * The resolver maintains a collection of known domain patterns and their
 * corresponding display names. When a domain is provided, it checks for an
 * exact match first and then checks its parent domains. If no matching name
 * is found, the normalized domain itself is returned.
 */
public class SiteNameResolver {

    private final Map<String, String> siteNames = new ConcurrentHashMap<>();

    /**
     * Creates a site name resolver and loads its built-in website names.
     *
     * The default entries provide readable names for commonly visited
     * websites such as YouTube, GitHub, Wikipedia, and Netflix.
     */
    public SiteNameResolver() {
        loadDefaults();
    }

    /**
     * Creates a site name resolver using the supplied entries.
     *
     * Each non-null entry is registered in the resolver. If the list is null,
     * the resolver starts with an empty collection instead of loading the
     * built-in defaults.
     *
     * @param entries the website names and domain patterns to register; may be null
     */
    public SiteNameResolver(List<SiteName> entries) {
        if (entries != null) {
            entries.forEach(this::register);
        }
    }

    /**
     * Registers the built-in website display names.
     *
     * Each entry connects a known domain pattern with the name that should
     * be shown in usage reports or other parts of the application.
     */
    private void loadDefaults() {
        register(new SiteName("youtube.com", "YouTube"));
        register(new SiteName("github.com", "GitHub"));
        register(new SiteName("wikipedia.org", "Wikipedia"));
        register(new SiteName("stackoverflow.com", "Stack Overflow"));
        register(new SiteName("facebook.com", "Facebook"));
        register(new SiteName("instagram.com", "Instagram"));
        register(new SiteName("netflix.com", "Netflix"));
        register(new SiteName("google.com", "Google Search"));
    }

    /**
     * Adds a website name to the resolver.
     *
     * The domain pattern is used as the lookup key, and the display name is
     * stored as its corresponding value. If an entry with the same domain
     * pattern already exists, its previous display name is replaced.
     * Null entries are ignored.
     *
     * @param siteName the website entry containing the domain pattern and
     *                 display name
     */
    public void register(SiteName siteName) {
        if (siteName != null) {
            siteNames.put(siteName.domainPattern(), siteName.displayName());
        }
    }

    /**
     * Finds a readable display name for the supplied domain.
     *
     * The domain is normalized before lookup. The resolver first checks the
     * complete domain and then checks its parent domains by removing the
     * leftmost section one at a time. This allows a registered website name
     * to also be used for its subdomains.
     *
     * If no matching entry is found, the normalized domain is returned.
     * Null or blank input is returned as "Unknown".
     *
     * @param domain the raw domain name to resolve
     * @return the matching website display name, the normalized domain if no
     *         match exists, or "Unknown" for null or blank input
     */
    public String resolveDisplayName(String domain) {
        if (domain == null || domain.isBlank()) {
            return "Unknown";
        }
        String normalized = Validators.normalizeDomain(domain);
        String candidate = normalized;
        while (!candidate.isEmpty()) {
            String found = siteNames.get(candidate);
            if (found != null) {
                return found;
            }
            int dot = candidate.indexOf('.');
            if (dot < 0) {
                break;
            }
            candidate = candidate.substring(dot + 1);
        }
        return normalized;
    }

    /**
     * Returns a snapshot of all registered domain patterns and display names.
     *
     * The returned map is unmodifiable and will not change if new entries
     * are registered or existing entries are updated afterward.
     *
     * @return an unmodifiable map of domain patterns and their display names
     */
    public Map<String, String> listAll() {
        return Map.copyOf(siteNames);
    }
}

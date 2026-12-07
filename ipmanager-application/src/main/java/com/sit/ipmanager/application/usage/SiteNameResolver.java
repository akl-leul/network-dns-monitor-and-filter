package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.SiteName;
import com.sit.ipmanager.core.util.Validators;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Resolves raw domain names to human-friendly website display names. */
public class SiteNameResolver {

    private final Map<String, String> siteNames = new ConcurrentHashMap<>();

    public SiteNameResolver() {
        loadDefaults();
    }

    public SiteNameResolver(List<SiteName> entries) {
        if (entries != null) {
            entries.forEach(this::register);
        }
    }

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

    public void register(SiteName siteName) {
        if (siteName != null) {
            siteNames.put(siteName.domainPattern(), siteName.displayName());
        }
    }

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

    public Map<String, String> listAll() {
        return Map.copyOf(siteNames);
    }
}

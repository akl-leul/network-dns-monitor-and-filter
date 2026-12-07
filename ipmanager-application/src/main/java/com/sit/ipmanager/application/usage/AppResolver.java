package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.AppCatalogEntry;
import com.sit.ipmanager.core.model.UsageCategory;
import com.sit.ipmanager.core.util.Validators;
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
        register(new AppCatalogEntry("whatsapp.net", "WhatsApp", UsageCategory.SOCIAL_MEDIA));
        register(new AppCatalogEntry("whatsapp.com", "WhatsApp", UsageCategory.SOCIAL_MEDIA));
        register(new AppCatalogEntry("dns.google", "Google DNS", UsageCategory.OTHER));
        register(new AppCatalogEntry("googleapis.com", "Google", UsageCategory.PRODUCTIVITY));
        register(new AppCatalogEntry("gstatic.com", "Google", UsageCategory.OTHER));
        register(new AppCatalogEntry("in-addr.arpa", "System/PTR", UsageCategory.OTHER));
        register(new AppCatalogEntry("mshome.net", "Local/mDNS", UsageCategory.OTHER));
        register(new AppCatalogEntry("steampowered.com", "Steam", UsageCategory.GAMING));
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

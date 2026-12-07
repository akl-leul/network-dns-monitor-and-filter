package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/** Maps a domain suffix to a named application and usage category. */
public record AppCatalogEntry(
        String domainPattern,
        String appName,
        UsageCategory category
) {
    public AppCatalogEntry {
        domainPattern = Validators.normalizeDomain(domainPattern);
        appName = Objects.requireNonNull(appName, "appName must not be null").trim();
        if (appName.isEmpty()) {
            throw new IllegalArgumentException("appName must not be blank");
        }
        category = category != null ? category : UsageCategory.OTHER;
    }
}

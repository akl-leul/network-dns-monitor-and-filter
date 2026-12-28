package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Immutable record that maps a normalized domain suffix to a named application
 * and usage category.
 *
 * <p>Used by DNS monitoring and filtering rules to identify which service or
 * traffic bucket a domain belongs to.
 *
 * @param domainPattern domain suffix or pattern; normalized via {@link Validators#normalizeDomain(String)}
 * @param appName human-readable application name; trimmed and must not be {@code null} or blank
 * @param category traffic classification; defaults to {@link UsageCategory#OTHER} if {@code null}
 */
public record AppCatalogEntry(
        String domainPattern,
        String appName,
        UsageCategory category
) {
    /**
     * Validates and normalizes record components upon construction.
     *
     * @throws NullPointerException if {@code appName} is {@code null} or normalization rejects {@code domainPattern}
     * @throws IllegalArgumentException if {@code appName} is blank after trimming or {@code domainPattern} is invalid
     */
    public AppCatalogEntry {
        domainPattern = Validators.normalizeDomain(domainPattern);
        appName = Objects.requireNonNull(appName, "appName must not be null").trim();
        if (appName.isEmpty()) {
            throw new IllegalArgumentException("appName must not be blank");
        }
        category = category != null ? category : UsageCategory.OTHER;
    }
}

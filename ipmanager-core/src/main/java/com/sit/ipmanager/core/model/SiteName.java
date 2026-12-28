package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Immutable record that maps a normalized domain suffix to a human-friendly
 * website display name.
 *
 * <p>Used by DNS monitoring logs, reports, and UI views to present readable
 * site labels alongside raw domain patterns.
 *
 * @param domainPattern domain suffix or pattern; normalized via {@link Validators#normalizeDomain(String)}
 * @param displayName friendly label for the site; trimmed and must not be {@code null} or blank
 */
public record SiteName(
        String domainPattern,
        String displayName
) {
    /**
     * Validates and normalizes the record components upon construction.
     *
     * @throws NullPointerException if {@code displayName} is {@code null} or domain normalization rejects {@code domainPattern}
     * @throws IllegalArgumentException if {@code displayName} is blank after trimming or {@code domainPattern} is invalid
     */
    public SiteName {
        domainPattern = Validators.normalizeDomain(domainPattern);
        displayName = Objects.requireNonNull(displayName, "displayName must not be null").trim();
        if (displayName.isEmpty()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
    }
}

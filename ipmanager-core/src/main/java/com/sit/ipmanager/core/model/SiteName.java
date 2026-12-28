package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Pairs a normalized domain pattern with a friendly, human-readable name for a
 * website.
 *
 * <p>This record lets the application show clear website names in DNS
 * monitoring logs, reports, and user interface views instead of displaying only
 * raw domain names or patterns.
 *
 * <p>When a {@code SiteName} is created, the domain pattern is cleaned up using
 * {@link Validators#normalizeDomain(String)}, and any extra spaces at the start
 * or end of the display name are trimmed off. The display name cannot be empty
 * or blank.
 *
 * @param domainPattern the domain suffix or pattern that identifies the
 *                      website; normalized automatically when created
 * @param displayName   the friendly name shown for the website; cannot be
 *                      {@code null} or blank after trimming
 */
public record SiteName(
        String domainPattern,
        String displayName
) {
    /**
     * Checks and cleans up both the domain pattern and the display name when a
     * new {@code SiteName} record is created.
     *
     * <p>The domain pattern is validated and normalized via
     * {@link Validators#normalizeDomain(String)}. The display name must not be
     * {@code null}; leading and trailing spaces are trimmed off before checking
     * that something remains.
     *
     * @throws NullPointerException     if {@code displayName} is {@code null},
     *                                  or if domain normalization rejects a
     *                                  {@code null} {@code domainPattern}
     * @throws IllegalArgumentException if {@code displayName} is blank after
     *                                  trimming, or if {@code domainPattern} is
     *                                  not a valid domain pattern
     */
    public SiteName {
        domainPattern = Validators.normalizeDomain(domainPattern);
        displayName = Objects.requireNonNull(displayName, "displayName must not be null").trim();
        if (displayName.isEmpty()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
    }
}

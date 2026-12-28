
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Stores a normalized domain pattern together with a human-readable name
 * used to identify the website.
 *
 * <p>This record allows the application to display friendly website names
 * instead of showing only raw domain names or patterns. It can be used in
 * DNS monitoring logs, reports, and user interface views.
 *
 * <p>The domain pattern is normalized using
 * {@link Validators#normalizeDomain(String)}. The display name is trimmed
 * to remove leading and trailing whitespace and must not be empty.
 *
 * @param domainPattern domain suffix or pattern used to identify the website; normalized during construction
 * @param displayName readable name used to represent the website; must not be {@code null} or blank after trimming
 */
public record SiteName(
        String domainPattern,
        String displayName
) {
    /**
     * Validates and prepares the domain pattern and display name when a
     * {@code SiteName} record is created.
     *
     * <p>The domain pattern is passed to
     * {@link Validators#normalizeDomain(String)} to validate and normalize
     * it. The display name must not be {@code null}; leading and trailing
     * whitespace is removed before checking that the name is not blank.
     *
     * @throws NullPointerException if {@code displayName} is {@code null},
     *                              or if domain normalization rejects
     *                              {@code domainPattern} with a null-related error
     * @throws IllegalArgumentException if {@code displayName} is blank after
     *                                  trimming or if {@code domainPattern}
     *                                  is invalid
     */
    public SiteName {
        domainPattern = Validators.normalizeDomain(domainPattern);
        displayName = Objects.requireNonNull(displayName, "displayName must not be null").trim();
        if (displayName.isEmpty()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
    }
}

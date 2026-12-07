package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/** Maps a domain suffix to a human-friendly website display name. */
public record SiteName(
        String domainPattern,
        String displayName
) {
    public SiteName {
        domainPattern = Validators.normalizeDomain(domainPattern);
        displayName = Objects.requireNonNull(displayName, "displayName must not be null").trim();
        if (displayName.isEmpty()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
    }
}

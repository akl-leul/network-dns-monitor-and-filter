package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Holds details linking a domain pattern to the name of an application and its
 * traffic category.
 *
 * <p>The application catalog uses these entries to match raw domain names to
 * friendly, recognizable service names. For instance, a domain suffix can be
 * mapped to a service name so the system can clearly show which application is
 * responsible for a piece of network traffic.
 *
 * <p>Features like DNS monitoring and traffic filtering rely on this record to
 * identify domains and group network activity into meaningful usage categories.
 *
 * <p>Because this is a record, its values cannot be changed once created.
 * During creation, the domain pattern is normalized into a standard format,
 * extra spaces are trimmed from the application name, and a default category is
 * used if none is provided.
 *
 * @param domainPattern the domain suffix or pattern used to match related
 *                      domains; automatically normalized via
 *                      {@link Validators#normalizeDomain(String)}
 * @param appName       the user-friendly name of the application tied to this
 *                      domain; cannot be {@code null} or blank after trimming
 * @param category      the usage category for this application; defaults to
 *                      {@link UsageCategory#OTHER} if {@code null} is passed
 */
public record AppCatalogEntry(
        String domainPattern,
        String appName,
        UsageCategory category
) {
    /**
     * Checks and cleans up the values provided when creating a new application
     * catalog entry.
     *
     * <p>The domain pattern is passed through
     * {@link Validators#normalizeDomain(String)} before being saved so that all
     * domain patterns follow a consistent format.
     *

```java
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Stores information about an application associated with a particular
 * domain pattern and traffic category.
 *
 * <p>This record is used by the application catalog to connect domain names
 * with recognizable application names. For example, a domain suffix can be
 * associated with the name of a service so that the application can identify
 * which service generated network traffic.
 *
 * <p>DNS monitoring and traffic filtering features can use these entries
 * to recognize domains and organize network activity into different
 * application or usage categories.
 *
 * <p>This is an immutable record, meaning its component values cannot be
 * changed after the record has been created. The domain pattern is
 * normalized before it is stored, the application name is trimmed, and
 * a default category is assigned when no category is provided.
 *
 * @param domainPattern the domain suffix or pattern used to recognize
 *                      related domains; it is normalized using
 *                      {@link Validators#normalizeDomain(String)}
 * @param appName       the readable name of the application associated
 *                      with the domain; must not be {@code null} or blank
 *                      after trimming
 * @param category      the usage category assigned to the application;
 *                      defaults to {@link UsageCategory#OTHER} if
 *                      {@code null}
 */
public record AppCatalogEntry(
        String domainPattern,
        String appName,
        UsageCategory category
) {
    /**
     * Validates and prepares the values supplied when creating a new
     * application catalog entry.
     *
     * <p>The domain pattern is normalized using
     * {@link Validators#normalizeDomain(String)} before it is stored.
     * This helps keep domain patterns in a consistent format.
     *
     * <

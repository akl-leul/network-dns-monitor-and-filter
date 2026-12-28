```java
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a DNS filtering rule that determines whether requests for
 * a particular domain or domain pattern should be allowed or blocked.
 *
 * <p>The rule contains a unique ID, a domain pattern to match, an action
 * to perform when a matching DNS request is found, an optional comment,
 * a creation timestamp, and an enabled state.
 *
 * <p>The domain pattern is normalized when the rule is created so that
 * it is stored in a consistent format. The filtering mode determines
 * whether matching DNS requests are allowed to resolve or prevented
 * from resolving normally.
 *
 * <p>A rule can be enabled or disabled without deleting it. Only enabled
 * rules are intended to be active during filtering. This allows
 * administrators to temporarily pause a rule and activate it again later.
 *
 * <p>The {@code equals()} and {@code hashCode()} methods use only the
 * unique rule ID. This means two rules with the same ID are considered
 * equal even if other values, such as their enabled states, are different.
 * This also allows rules to be stored and managed reliably in collections
 * such as sets and maps.
 */
public class BlockRule {

    private final String id;
    private final String domainPattern;
    private final BlockMode mode;
    private final String comment;
    private final Instant createdAt;
    private boolean enabled;

    /**
     * Creates a new DNS filtering rule using the supplied information.
     *
     * <p>The rule ID and filtering mode are required and must not be
     * {@code null}. The supplied domain pattern is normalized using
     * {@link Validators#normalizeDomain(String)} before it is stored.
     * If the domain pattern is invalid, the normalization method throws
     * an exception.
     *
     * <p>The comment is optional. If it is {@code null}, an empty string
     * is stored. Otherwise, unnecessary spaces at the beginning and end
    

package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a DNS filtering rule that decides whether requests for a specific
 * domain or domain pattern should be allowed through or blocked.
 *
 * <p>Each rule keeps track of its unique ID, the domain pattern to match, the
 * action to take when a request matches, an optional note or comment, when the
 * rule was created, and whether it is currently turned on.
 *
 * <p>When a rule is created, its domain pattern is automatically normalized so
 * that all stored patterns follow one consistent format. The filtering mode
 * controls whether matching DNS requests resolve normally or get blocked.
 *
 * <p>You can turn a rule on or off at any time without deleting it. Only
 * enabled rules take part in active filtering, making it easy for
 * administrators to pause a rule temporarily and turn it back on later.
 *
 * <p>The {@code equals()} and {@code hashCode()} methods rely solely on the
 * rule's unique ID. That means two rules sharing the same ID are treated as
 * equal even if other details—like whether they are enabled—differ, which lets
 * collections such as sets and maps store and look up rules reliably.
 */
public class BlockRule {

    private final String id;
    private final String domainPattern;
    private final BlockMode mode;
    private final String comment;
    private final Instant createdAt;
    private boolean enabled;

    /**
     * Creates a new DNS filtering rule using the details provided.
     *
     * <p>The rule ID and filtering mode are required and cannot be
     * {@code null}. Before the domain pattern is saved, it is normalized using
     * {@link Validators#normalizeDomain(String)}; if the pattern is invalid,
     * that method throws an exception.
     *
     * <p>The comment is optional. Passing {@code null} stores an empty string;
     * otherwise, any extra spaces at the start or end are trimmed off.

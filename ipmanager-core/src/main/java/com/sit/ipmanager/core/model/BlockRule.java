package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Domain filtering rule specifying whether DNS queries matching a domain pattern
 * are allowed or blocked.
 *
 * <p>Equality and hashing are based solely on the rule's unique {@code id}, so
 * rules can be tracked in sets or maps even if their enabled state changes.
 */
public class BlockRule {

    private final String id;
    private final String domainPattern;
    private final BlockMode mode;
    private final String comment;
    private final Instant createdAt;
    private boolean enabled;

    /**
     * Creates a block rule with explicit metadata and initial enabled state.
     *
     * @param id unique identifier for this rule; must not be {@code null}
     * @param domainPattern domain or suffix to match; normalized via {@link Validators#normalizeDomain(String)}
     * @param mode action to apply when matched ({@link BlockMode#ALLOW} or {@link BlockMode#BLOCK}); must not be {@code null}
     * @param comment optional note explaining the rule; defaults to an empty string if {@code null}
     * @param createdAt creation timestamp; defaults to {@link Instant#now()} if {@code null}
     * @param enabled {@code true} if the rule is active initially, {@code false} if disabled
     * @throws NullPointerException if {@code id} or {@code mode} is {@code null}, or if domain normalization rejects {@code domainPattern}
     * @throws IllegalArgumentException if {@code domainPattern} is invalid
     */
    public BlockRule(String id, String domainPattern, BlockMode mode, String comment, Instant createdAt, boolean enabled) {
        this.id = Objects.requireNonNull(id, "Rule ID must not be null");
        this.domainPattern = Validators.normalizeDomain(domainPattern);
        this.mode = Objects.requireNonNull(mode, "BlockMode must not be null");
        this.comment = comment != null ? comment.trim() : "";
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.enabled = enabled;
    }

    /**
     * Creates an enabled block rule with an empty comment and the current timestamp.
     *
     * @param id unique identifier for this rule; must not be {@code null}
     * @param domainPattern domain or suffix to match; normalized via {@link Validators#normalizeDomain(String)}
     * @param mode action to apply when matched; must not be {@code null}
     */
    public BlockRule(String id, String domainPattern, BlockMode mode) {
        this(id, domainPattern, mode, "", Instant.now(), true);
    }

    /**
     * Returns the unique identifier for this rule.
     *
     * @return the rule ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the normalized domain pattern matched by this rule.
     *
     * @return the normalized domain pattern
     */
    public String getDomainPattern() {
        return domainPattern;
    }

    /**
     * Returns the filtering action configured for this rule.
     *
     * @return the rule's {@link BlockMode}
     */
    public BlockMode getMode() {
        return mode;
    }

    /**
     * Returns the trimmed comment attached to this rule.
     *
     * @return the rule comment, or an empty string if none was provided
     */
    public String getComment() {
        return comment;
    }

    /**
     * Returns the timestamp when this rule was created.
     *
     * @return the creation time
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Indicates whether this rule is currently active.
     *
     * @return {@code true} if enabled, {@code false} if disabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Enables or disables this rule.
     *
     * @param enabled {@code true} to activate the rule, {@code false} to pause it
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Compares this rule to another object by rule {@code id}.
     *
     * @param o the object to compare against
     * @return {@code true} if {@code o} is a {@code BlockRule} with the same {@code id}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlockRule other)) return false;
        return id.equals(other.id);
    }

    /**
     * Returns a hash code derived from this rule's {@code id}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a compact summary of the rule, including its disabled state if inactive.
     *
     * @return formatted rule string
     */
    @Override
    public String toString() {
        return mode + " " + domainPattern + (enabled ? "" : " (disabled)");
    }
}

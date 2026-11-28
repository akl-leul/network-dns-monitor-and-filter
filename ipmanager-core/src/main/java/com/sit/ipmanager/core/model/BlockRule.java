package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/** Domain filtering rule specifying whether queries to a domain pattern are blocked or allowed. */
public class BlockRule {

    private final String id;
    private final String domainPattern;
    private final BlockMode mode;
    private final String comment;
    private final Instant createdAt;
    private boolean enabled;

    public BlockRule(String id, String domainPattern, BlockMode mode, String comment, Instant createdAt, boolean enabled) {
        this.id = Objects.requireNonNull(id, "Rule ID must not be null");
        this.domainPattern = Validators.normalizeDomain(domainPattern);
        this.mode = Objects.requireNonNull(mode, "BlockMode must not be null");
        this.comment = comment != null ? comment.trim() : "";
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.enabled = enabled;
    }

    public BlockRule(String id, String domainPattern, BlockMode mode) {
        this(id, domainPattern, mode, "", Instant.now(), true);
    }

    public String getId() {
        return id;
    }

    public String getDomainPattern() {
        return domainPattern;
    }

    public BlockMode getMode() {
        return mode;
    }

    public String getComment() {
        return comment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlockRule other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return mode + " " + domainPattern + (enabled ? "" : " (disabled)");
    }
}

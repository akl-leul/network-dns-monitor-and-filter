package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Scoped policy associating a target domain, category, or app with an enforcement action. */
public class DomainPolicy implements NetworkEntity {

    private final String id;
    private final RuleScopeType scopeType;
    private final String scopeValue;
    private final RuleTargetType targetType;
    private final String targetValue;
    private final PolicyAction action;
    private final String scheduleId;
    private boolean enabled;
    private final Instant createdAt;

    public DomainPolicy(
            String id,
            RuleScopeType scopeType,
            String scopeValue,
            RuleTargetType targetType,
            String targetValue,
            PolicyAction action,
            String scheduleId,
            boolean enabled,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.scopeType = Objects.requireNonNull(scopeType, "scopeType must not be null");
        this.scopeValue = scopeValue != null ? scopeValue.trim() : "";
        this.targetType = Objects.requireNonNull(targetType, "targetType must not be null");
        this.targetValue = Objects.requireNonNull(targetValue, "targetValue must not be null").trim();
        this.action = Objects.requireNonNull(action, "action must not be null");
        this.scheduleId = scheduleId;
        this.enabled = enabled;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    @Override
    public String getId() {
        return id;
    }

    public RuleScopeType getScopeType() {
        return scopeType;
    }

    public String getScopeValue() {
        return scopeValue;
    }

    public RuleTargetType getTargetType() {
        return targetType;
    }

    public String getTargetValue() {
        return targetValue;
    }

    public PolicyAction getAction() {
        return action;
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

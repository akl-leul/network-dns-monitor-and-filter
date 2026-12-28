package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Scoped policy associating a target domain, usage category, or application with
 * an enforcement action.
 *
 * <p>Implements {@link NetworkEntity} and supports optional time-window scoping
 * via {@code scheduleId} as well as toggling active state at runtime.
 */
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

    /**
     * Creates a scoped domain policy after validating required fields and
     * normalizing optional metadata.
     *
     * @param id unique identifier for this policy; must not be {@code null}
     * @param scopeType scope level at which the policy applies; must not be {@code null}
     * @param scopeValue identifier or selector for the scope (such as a group or device ID); defaults to an empty string if {@code null}
     * @param targetType classification of what the policy matches (domain, category, or app); must not be {@code null}
     * @param targetValue trimmed pattern, category, or application name to match; must not be {@code null}
     * @param action enforcement decision when matched; must not be {@code null}
     * @param scheduleId optional schedule ID limiting when the policy is active, or {@code null} for always-on
     * @param enabled {@code true} if the policy starts active, {@code false} if disabled
     * @param createdAt creation timestamp; defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if {@code id}, {@code scopeType}, {@code targetType}, {@code targetValue}, or {@code action} is {@code null}
     */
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

    /**
     * Returns the unique identifier for this policy.
     *
     * @return the entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the scope level where this policy is evaluated.
     *
     * @return the {@link RuleScopeType}
     */
    public RuleScopeType getScopeType() {
        return scopeType;
    }

    /**
     * Returns the trimmed value identifying the policy scope.
     *
     * @return the scope value, or an empty string if none applies
     */
    public String getScopeValue() {
        return scopeValue;
    }

    /**
     * Returns the type of target matched by this policy.
     *
     * @return the {@link RuleTargetType}
     */
    public RuleTargetType getTargetType() {
        return targetType;
    }

    /**
     * Returns the trimmed target identifier, pattern, or category matched by this policy.
     *
     * @return the target value
     */
    public String getTargetValue() {
        return targetValue;
    }

    /**
     * Returns the enforcement action applied when a query matches this policy.
     *
     * @return the {@link PolicyAction}
     */
    public PolicyAction getAction() {
        return action;
    }

    /**
     * Returns the schedule identifier constraining when this policy is active.
     *
     * @return the schedule ID, or {@code null} if unrestricted by schedule
     */
    public String getScheduleId() {
        return scheduleId;
    }

    /**
     * Indicates whether this policy is currently enabled.
     *
     * @return {@code true} if active, {@code false} if disabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Enables or disables this policy.
     *
     * @param enabled {@code true} to activate the policy, {@code false} to disable it
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Returns the timestamp when this policy was created.
     *
     * @return the creation time
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}

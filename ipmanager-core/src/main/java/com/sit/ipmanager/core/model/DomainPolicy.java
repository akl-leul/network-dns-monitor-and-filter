package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a DNS filtering policy that tells the application what action
 * to take when a network request matches certain conditions.
 *
 * <p>A policy can apply to a specific domain, website category, or
 * application. It defines what should happen when a matching request is
 * detected, such as allowing or blocking access.
 *
 * <p>This class implements {@link NetworkEntity}, so every policy has
 * a unique ID that can be used to identify and manage it within the
 * application.
 *
 * <p>A policy can also be connected to a schedule to control when it
 * should be active. It can be enabled or disabled at any time without
 * having to remove it from the system.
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
     * Creates a new DNS filtering policy using the provided information.
     *
     * <p>The policy ID, scope type, target type, target value, and action
     * are required and cannot be {@code null}. These values define where
     * the policy applies, what it checks, and what action should be taken
     * when a request matches it.
     *
     * <p>Extra spaces at the beginning and end of the scope value and
     * target value are removed before they are stored. If the scope value
     * is {@code null}, an empty string is used instead.
     *
     * <p>If no creation timestamp is provided, the current date and time
     * are used automatically. The schedule ID is optional and can be
     * {@code null} when the policy does not need a specific schedule.
     *
     * @param id          the unique identifier used to identify this policy;
     *                    cannot be {@code null}
     * @param scopeType   defines where the policy applies, such as across
     *                    the entire network, to a device group, or to a
     *                    specific device; cannot be {@code null}
     * @param scopeValue  the ID or value used to identify the selected scope,
     *                    such as a group ID or device ID; trimmed before
     *                    saving and defaults to an empty string if
     *                    {@code null}
     * @param targetType  defines what the policy checks, such as a domain
     *                    pattern, website category, or application;
     *                    cannot be {@code null}
     * @param targetValue the actual domain pattern, category name, or
     *                    application name that the policy should match;
     *                    trimmed before saving and cannot be {@code null}
     * @param action      the action the application should take when a
     *                    request matches this policy, such as allowing
     *                    or blocking it; cannot be {@code null}
     * @param scheduleId  the optional ID of a schedule that controls when
     *                    this policy is active, or {@code null} if no
     *                    schedule is used
     * @param enabled     {@code true} if the policy should be active when
     *                    created, or {@code false} if it should start
     *                    disabled
     * @param createdAt   the date and time when the policy was created;
     *                    defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if {@code id}, {@code scopeType},
     *                              {@code targetType}, {@code targetValue},
     *                              or {@code action} is {@code null}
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
     * Returns the unique ID assigned to this policy.
     *
     * <p>This ID allows the application to identify and manage this policy
     * separately from other policies.
     *
     * @return the unique identifier of the policy
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the scope that defines where this policy applies.
     *
     * <p>The scope determines whether the policy affects the entire
     * network, a particular device group, or an individual device.
     *
     * @return the {@link RuleScopeType} that defines the policy's scope
     */
    public RuleScopeType getScopeType() {
        return scopeType;
    }

    /**
     * Returns the specific value used to identify where this policy
     * should apply.
     *
     * <p>For example, this value may contain a device group ID or a
     * device ID. If no specific scope value was provided, an empty
     * string is returned.
     *
     * @return the scope value without leading or trailing spaces, or
     *         an empty string if no value was provided
     */
    public String getScopeValue() {
        return scopeValue;
    }

    /**
     * Returns the type of item that this policy checks when evaluating
     * a network request.
     *
     * <p>The target type indicates whether the policy matches a domain,
     * a website category, or an application.
     *
     * @return the {@link RuleTargetType} used by this policy
     */
    public RuleTargetType getTargetType() {
        return targetType;
    }

    /**
     * Returns the actual value that the policy uses to identify a
     * matching request.
     *
     * <p>Depending on the target type, this may be a domain pattern,
     * category name, or application name. Leading and trailing spaces
     * are removed when the policy is created.
     *
     * @return the target value used for matching requests
     */
    public String getTargetValue() {
        return targetValue;
    }

    /**
     * Returns the action that the application should take when a
     * request matches this policy.
     *
     * <p>For example, the action may allow the request or block access
     * to the requested resource.
     *
     * @return the {@link PolicyAction} defined by this policy
     */
    public PolicyAction getAction() {
        return action;
    }

    /**
     * Returns the ID of the schedule connected to this policy.
     *
     * <p>The schedule can be used to control the times when the policy
     * should be active. If no schedule was assigned, this method
     * returns {@code null}.
     *
     * @return the schedule ID, or {@code null} if no schedule is assigned
     */
    public String getScheduleId() {
        return scheduleId;
    }

    /**
     * Checks whether this policy is currently enabled.
     *
     * <p>An enabled policy is available for use by the filtering system,
     * while a disabled policy is turned off without being removed
     * from the application.
     *
     * @return {@code true} if the policy is enabled, or {@code false}
     *         if it is disabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Changes whether this policy is enabled or disabled.
     *
     * <p>This allows the application to turn a policy on or off whenever
     * needed without deleting it. The policy's other information remains
     * unchanged.
     *
     * @param enabled {@code true} to enable the policy, or {@code false}
     *                to disable it
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Returns the date and time when this policy was first created.
     *
     * <p>This timestamp can be used to track when the policy was added
     * to the application.
     *
     * @return the creation date and time
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}

 * Defines a DNS filtering policy that pairs a specific domain, usage category,
 * or application with the action the system should take when traffic matches.
 *
 * <p>Because this class implements {@link NetworkEntity}, every policy has a
 * unique ID that lets the system track and manage it like any other network
 * entity. A policy can also be limited to a specific time window using a
 * {@code scheduleId}, and it can be turned on or off while the application is
 * running without deleting it.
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
     * Creates a new domain policy after making sure all required details are
     * present and cleaning up any optional text fields.
     *
     * <p>The policy ID, scope type, target type, target value, and action are
     * required and cannot be {@code null}. Extra spaces at the start or end of
     * {@code scopeValue} and {@code targetValue} are removed automatically. If
     * no scope value is provided ({@code null}), an empty string is stored
     * instead. If no creation timestamp is given, the current date and time are
     * recorded automatically.
     *
     * @param id          the unique identifier for this policy; cannot be
     *                    {@code null}
     * @param scopeType   the level where this policy applies (for example,
     *                    globally, to a device group, or to a single device);
     *                    cannot be {@code null}
     * @param scopeValue  the specific ID or selector matching the scope (such
     *                    as a group ID or device ID); trimmed before saving and
     *                    defaults to an empty string if {@code null}
     * @param targetType  the kind of item this policy matches (such as a domain
     *                    pattern, usage category, or application); cannot be
     *                    {@code null}
     * @param targetValue the actual domain pattern, category name, or
     *                    application name to match against; trimmed before
     *                    saving and cannot be {@code null}
     * @param action      the action to enforce when a query matches this policy
     *                    (such as allowing or blocking); cannot be {@code null}
     * @param scheduleId  an optional ID of a schedule that limits when this
     *                    policy is active, or {@code null} if it should always
     *                    be in effect
     * @param enabled     {@code true} if the policy should start turned on, or
     *                    {@code false} if it should start turned off
     * @param createdAt   the date and time when this policy was created;
     *                    defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if {@code id}, {@code scopeType},
     *                              {@code targetType}, {@code targetValue}, or
     *                              {@code action} is {@code null}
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
     * Gets the unique identifier assigned to this policy.
     *
     * @return the policy's unique entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Gets the scope level at which this policy applies.
     *
     * @return the {@link RuleScopeType} for this policy
     */
    public RuleScopeType getScopeType() {
        return scopeType;
    }

    /**
     * Gets the selector or ID that narrows down where this policy applies, with
     * any leading or trailing spaces already removed.
     *
     * @return the scope value, or an empty string if no specific value is used
     */
    public String getScopeValue() {
        return scopeValue;
    }

    /**
     * Gets the kind of target that this policy checks against (such as a
     * domain, category, or application).
     *
     * @return the {@link RuleTargetType} for this policy
     */
    public RuleTargetType getTargetType() {
        return targetType;
    }

    /**
     * Gets the actual domain pattern, category, or application name that this
     * policy matches, with leading and trailing spaces already removed.
     *
     * @return the target value to match
     */
    public String getTargetValue() {
        return targetValue;
    }

    /**
     * Gets the enforcement action that the system takes when a query matches
     * this policy.
     *
     * @return the {@link PolicyAction} to apply
     */
    public PolicyAction getAction() {
        return action;
    }

    /**
     * Gets the ID of the schedule that limits when this policy is active, if
     * one is attached.
     *
     * @return the schedule ID, or {@code null} if this policy is not restricted
     *         by a schedule
     */
    public String getScheduleId() {
        return scheduleId;
    }

    /**
     * Checks whether this policy is currently turned on.
     *
     * @return {@code true} if the policy is active, or {@code false} if it is
     *         disabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Turns this policy on or off without removing it from the system.
     *
     * @param enabled {@code true} to activate the policy, or {@code false} to
     *                disable it
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Gets the date and time when this policy was originally created.
     *
     * @return the creation timestamp
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}

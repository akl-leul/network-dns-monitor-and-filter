package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.BlockMode;
import com.sit.ipmanager.core.model.BlockRule;
import com.sit.ipmanager.core.util.Validators;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the creation, storage, and removal of domain filtering rules.
 *
 * <p>The service allows the application to create rules that either block
 * or allow specific domains. It also supports removing rules, enabling or
 * disabling them, and retrieving stored rules.</p>
 *
 * <p>Whenever a rule is added, removed, or its enabled status changes,
 * the service updates the {@link FilterEngine} so that the engine uses
 * the current rule configuration when evaluating DNS queries.</p>
 *
 * <p>Each rule is stored using a unique ID, making it possible to manage
 * individual rules even when they have the same domain pattern.</p>
 */
public class RuleService {

    /**
     * Filter engine that applies the domain rules managed by this service.
     */
    private final FilterEngine filterEngine;

    /**
     * Stores all registered block and allow rules using their unique IDs.
     */
    private final Map<String, BlockRule> rules = new ConcurrentHashMap<>();

    /**
     * Creates a rule service connected to the specified filter engine.
     *
     * <p>The filter engine is required because the service synchronizes
     * rule changes with it.</p>
     *
     * @param filterEngine engine that applies the filtering rules
     * @throws NullPointerException if the filter engine is null
     */
    public RuleService(FilterEngine filterEngine) {
        this.filterEngine = Objects.requireNonNull(filterEngine, "filterEngine must not be null");
    }

    /**
     * Creates and registers a new domain filtering rule.
     *
     * <p>The domain is normalized and validated before the rule is created.
     * A unique ID and the current creation time are assigned automatically.
     * The new rule is initially enabled, stored in the service, and applied
     * to the filter engine.</p>
     *
     * @param domain domain name or pattern that the rule applies to
     * @param mode determines whether the domain should be blocked or allowed
     * @param comment optional description explaining the purpose of the rule
     * @return the newly created and registered block rule
     * @throws IllegalArgumentException if the supplied domain is invalid
     */
    public BlockRule addRule(String domain, BlockMode mode, String comment) {
        String normalized = Validators.normalizeDomain(domain);
        if (!Validators.isValidDomain(normalized)) {
            throw new IllegalArgumentException("Invalid domain: " + domain);
        }

        String id = UUID.randomUUID().toString();
        BlockRule rule = new BlockRule(id, normalized, mode, comment, java.time.Instant.now(), true);
        rules.put(id, rule);

        applyToEngine(rule);
        return rule;
    }

    /**
     * Removes a rule using its unique ID.
     *
     * <p>If the rule exists, it is removed from the service and its domain
     * pattern is also removed from the filter engine. If no rule with the
     * supplied ID exists, the method returns false.</p>
     *
     * @param ruleId unique ID of the rule to remove
     * @return true if the rule was found and removed; false otherwise
     */
    public boolean removeRule(String ruleId) {
        BlockRule rule = rules.remove(ruleId);
        if (rule != null) {
            filterEngine.removeRule(rule.getDomainPattern());
            return true;
        }
        return false;
    }

    /**
     * Removes all stored rules that match the specified domain.
     *
     * <p>The supplied domain is normalized before matching. Every rule
     * with an equal domain pattern is removed using its unique ID.
     * If the domain is null, blank, or no matching rules exist, the
     * method returns false.</p>
     *
     * @param domain domain pattern used to find the rules to remove
     * @return true if at least one matching rule was removed;
     *         false if the input is blank or no matching rules were found
     */
    public boolean removeByDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            return false;
        }
        String normalized = Validators.normalizeDomain(domain);
        List<String> matchingIds = rules.values().stream()
                .filter(r -> r.getDomainPattern().equals(normalized))
                .map(BlockRule::getId)
                .toList();
        boolean removed = false;
        for (String id : matchingIds) {
            removed |= removeRule(id);
        }
        return removed;
    }

    /**
     * Changes whether an existing filtering rule is enabled.
     *
     * <p>When the rule is found, its enabled status is updated and the
     * change is applied to the filter engine. Disabling a rule removes
     * its domain pattern from the engine, while enabling it applies
     * the rule according to its configured mode.</p>
     *
     * @param ruleId unique ID of the rule to update
     * @param enabled true to enable the rule; false to disable it
     * @return true if the rule was found and updated; false if no rule
     *         with the supplied ID exists
     */
    public boolean setEnabled(String ruleId, boolean enabled) {
        BlockRule rule = rules.get(ruleId);
        if (rule == null) {
            return false;
        }
        rule.setEnabled(enabled);
        applyToEngine(rule);
        return true;
    }

    /**
     * Retrieves all rules currently stored in the service.
     *
     * <p>A new list is returned containing the stored rule objects.
     * Changes to the returned list do not directly change the service's
     * internal map.</p>
     *
     * @return list of all registered filtering rules
     */
    public List<BlockRule> getAllRules() {
        return new ArrayList<>(rules.values());
    }

    /**
     * Searches for a filtering rule using its unique ID.
     *
     * @param ruleId unique ID of the rule to find
     * @return an Optional containing the matching rule, or an empty
     *         Optional if no rule with that ID exists
     */
    public Optional<BlockRule> findById(String ruleId) {
        return Optional.ofNullable(rules.get(ruleId));
    }

    /**
     * Synchronizes a rule's current configuration with the filter engine.
     *
     * <p>If the rule is disabled, its domain pattern is removed from the
     * engine. If it is enabled, the rule is added as either a blocked
     * or allowed domain depending on its configured mode.</p>
     *
     * @param rule rule whose settings should be applied to the filter engine
     */
    private void applyToEngine(BlockRule rule) {
        if (!rule.isEnabled()) {
            filterEngine.removeRule(rule.getDomainPattern());
            return;
        }
        if (rule.getMode() == BlockMode.BLOCK) {
            filterEngine.block(rule.getDomainPattern());
        } else {
            filterEngine.allow(rule.getDomainPattern());
        }
    }
}

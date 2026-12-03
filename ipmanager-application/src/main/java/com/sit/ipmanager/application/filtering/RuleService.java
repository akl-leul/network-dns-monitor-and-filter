package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.BlockMode;
import com.sit.ipmanager.core.model.BlockRule;
import com.sit.ipmanager.core.util.Validators;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages configuration and lifecycle of domain block and allow rules,
 * synchronizing state with the underlying FilterEngine.
 */
public class RuleService {

    private final FilterEngine filterEngine;
    private final Map<String, BlockRule> rules = new ConcurrentHashMap<>();

    public RuleService(FilterEngine filterEngine) {
        this.filterEngine = Objects.requireNonNull(filterEngine, "filterEngine must not be null");
    }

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

    public boolean removeRule(String ruleId) {
        BlockRule rule = rules.remove(ruleId);
        if (rule != null) {
            filterEngine.removeRule(rule.getDomainPattern());
            return true;
        }
        return false;
    }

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

    public boolean setEnabled(String ruleId, boolean enabled) {
        BlockRule rule = rules.get(ruleId);
        if (rule == null) {
            return false;
        }
        rule.setEnabled(enabled);
        applyToEngine(rule);
        return true;
    }

    public List<BlockRule> getAllRules() {
        return new ArrayList<>(rules.values());
    }

    public Optional<BlockRule> findById(String ruleId) {
        return Optional.ofNullable(rules.get(ruleId));
    }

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

package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.model.BlockRule;

/** Table row viewmodel for {@link BlockRule} entries. */
public record RuleRow(String id, String domainPattern, String mode, String comment, boolean enabled) {
    public static RuleRow from(BlockRule rule) {
        return new RuleRow(
                rule.getId(),
                rule.getDomainPattern(),
                rule.getMode().name(),
                rule.getComment(),
                rule.isEnabled());
    }
}

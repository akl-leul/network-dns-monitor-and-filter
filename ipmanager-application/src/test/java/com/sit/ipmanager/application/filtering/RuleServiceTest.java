package com.sit.ipmanager.application.filtering;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sit.ipmanager.core.model.BlockMode;
import com.sit.ipmanager.core.model.BlockRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RuleServiceTest {

    private FilterEngine filterEngine;
    private RuleService ruleService;

    @BeforeEach
    void setUp() {
        filterEngine = new FilterEngine();
        ruleService = new RuleService(filterEngine);
    }

    @Test
    void addRuleNormalizesDomainAndUpdatesFilterEngine() {
        BlockRule rule = ruleService.addRule("Ads.Example.COM", BlockMode.BLOCK, "Block ads");

        assertEquals("ads.example.com", rule.getDomainPattern());
        assertEquals(BlockMode.BLOCK, rule.getMode());
        assertTrue(rule.isEnabled());
        assertTrue(filterEngine.evaluate("tracker.ads.example.com").isBlocked());
        assertEquals(1, ruleService.getAllRules().size());
        assertTrue(ruleService.findById(rule.getId()).isPresent());
    }

    @Test
    void removeRuleAndRemoveByDomainClearFilterEngine() {
        BlockRule first = ruleService.addRule("social.example.com", BlockMode.BLOCK, "Social");
        ruleService.addRule("video.example.com", BlockMode.BLOCK, "Video");

        assertTrue(ruleService.removeRule(first.getId()));
        assertFalse(ruleService.removeRule(first.getId()));
        assertFalse(filterEngine.evaluate("social.example.com").isBlocked());

        assertTrue(ruleService.removeByDomain("VIDEO.EXAMPLE.COM"));
        assertFalse(ruleService.removeByDomain("unknown.example.com"));
        assertFalse(ruleService.removeByDomain("   "));
        assertFalse(filterEngine.evaluate("video.example.com").isBlocked());
        assertTrue(ruleService.getAllRules().isEmpty());
    }

    @Test
    void setEnabledTogglesRuleInFilterEngine() {
        BlockRule rule = ruleService.addRule("gaming.example.com", BlockMode.BLOCK, "No gaming");
        assertTrue(filterEngine.evaluate("gaming.example.com").isBlocked());

        assertTrue(ruleService.setEnabled(rule.getId(), false));
        assertFalse(rule.isEnabled());
        assertFalse(filterEngine.evaluate("gaming.example.com").isBlocked());

        assertTrue(ruleService.setEnabled(rule.getId(), true));
        assertTrue(rule.isEnabled());
        assertTrue(filterEngine.evaluate("gaming.example.com").isBlocked());

        assertFalse(ruleService.setEnabled("non-existent-id", true));
    }

    @Test
    void invalidDomainIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ruleService.addRule("invalid domain!", BlockMode.BLOCK, "bad"));
    }
}

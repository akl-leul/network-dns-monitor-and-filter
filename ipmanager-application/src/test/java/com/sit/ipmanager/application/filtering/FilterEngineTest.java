package com.sit.ipmanager.application.filtering;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FilterEngineTest {

    private FilterEngine engine;

    @BeforeEach
    void setUp() {
        engine = new FilterEngine();
    }

    @Test
    void unmatchedDomainReturnsNoMatch() {
        FilterDecision decision = engine.evaluate("docs.example.com");

        assertFalse(decision.isBlocked());
        assertEquals(FilterDecision.Outcome.NO_MATCH, decision.outcome());
        assertEquals("docs.example.com", decision.domain());
        assertNull(decision.matchedRule());
    }

    @Test
    void blockRuleMatchesExactAndSubdomainsCaseInsensitively() {
        engine.block("Example.COM");

        FilterDecision root = engine.evaluate("example.com");
        FilterDecision sub = engine.evaluate("ADS.Tracking.Example.Com");

        assertTrue(root.isBlocked());
        assertEquals("example.com", root.matchedRule());
        assertTrue(sub.isBlocked());
        assertEquals("example.com", sub.matchedRule());
    }

    @Test
    void moreSpecificAllowRuleOverridesParentBlockRule() {
        engine.block("example.com");
        engine.allow("docs.example.com");

        FilterDecision allowed = engine.evaluate("api.docs.example.com");
        FilterDecision blocked = engine.evaluate("ads.example.com");

        assertFalse(allowed.isBlocked());
        assertEquals(FilterDecision.Outcome.ALLOWED, allowed.outcome());
        assertEquals("docs.example.com", allowed.matchedRule());

        assertTrue(blocked.isBlocked());
        assertEquals("example.com", blocked.matchedRule());
    }

    @Test
    void allowRuleWinsOnEqualSpecificityTie() {
        engine.block("example.com");
        engine.allow("example.com");

        FilterDecision decision = engine.evaluate("sub.example.com");

        assertFalse(decision.isBlocked());
        assertEquals(FilterDecision.Outcome.ALLOWED, decision.outcome());
        assertEquals("example.com", decision.matchedRule());
    }

    @Test
    void removeRuleClearsBothBlockAndAllowEntries() {
        engine.block("ads.example.com");
        engine.removeRule("ADS.EXAMPLE.COM");

        FilterDecision decision = engine.evaluate("ads.example.com");
        assertEquals(FilterDecision.Outcome.NO_MATCH, decision.outcome());
    }

    @Test
    void invalidDomainIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> engine.block("not a valid domain!"));
        assertThrows(IllegalArgumentException.class, () -> engine.allow(""));
    }
}

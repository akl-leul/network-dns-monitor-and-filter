package com.sit.ipmanager.application.filtering;

/**
 * The result of checking one DNS query against the filter rules.
 *
 * @param domain      the normalized domain that was checked
 * @param blocked     true when the query should be answered with the block page
 * @param matchedRule the rule that decided the outcome, or null when no rule matched
 */
public record FilterDecision(String domain, boolean blocked, String matchedRule) {

    public static FilterDecision allow(String domain, String matchedRule) {
        return new FilterDecision(domain, false, matchedRule);
    }

    public static FilterDecision block(String domain, String matchedRule) {
        return new FilterDecision(domain, true, matchedRule);
    }

    public static FilterDecision noMatch(String domain) {
        return new FilterDecision(domain, false, null);
    }
}

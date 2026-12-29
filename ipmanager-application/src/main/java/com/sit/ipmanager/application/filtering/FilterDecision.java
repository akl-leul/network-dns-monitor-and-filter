package com.sit.ipmanager.application.filtering;

/**
 * Represents the result of checking a DNS query against the application's
 * filtering rules.
 *
 * <p>The record stores the domain that was checked, whether the query
 * should be blocked, and the rule responsible for the decision when
 * a rule matched.</p>
 *
 * <p>A query can be allowed, blocked, or have no matching rule. The
 * static methods in this record provide a simple way to create each
 * type of filtering result.</p>
 *
 * @param domain normalized domain name that was checked
 * @param blocked true if the DNS query should be blocked; false if it
 *                should be allowed
 * @param matchedRule name or identifier of the rule that determined
 *                    the result, or null when no rule matched
 */
public record FilterDecision(String domain, boolean blocked, String matchedRule) {

    /**
     * Creates a filtering decision that allows the DNS query.
     *
     * <p>The blocked value is set to false, meaning the query is not
     * rejected by the filtering system. The matched rule is retained
     * to indicate which rule produced the decision, if applicable.</p>
     *
     * @param domain normalized domain name that was checked
     * @param matchedRule rule associated with the decision, or null
     *                    if no rule was responsible
     * @return a filtering decision that allows the query
     */
    public static FilterDecision allow(String domain, String matchedRule) {
        return new FilterDecision(domain, false, matchedRule);
    }

    /**
     * Creates a filtering decision that blocks the DNS query.
     *
     * <p>The blocked value is set to true, indicating that the query
     * should not be allowed through the normal DNS forwarding process.
     * The matched rule identifies the rule responsible for blocking it.</p>
     *
     * @param domain normalized domain name that was checked
     * @param matchedRule rule responsible for blocking the query
     * @return a filtering decision that blocks the query
     */
    public static FilterDecision block(String domain, String matchedRule) {
        return new FilterDecision(domain, true, matchedRule);
    }

    /**
     * Creates a filtering decision for a domain that did not match
     * any filtering rule.
     *
     * <p>The query is allowed because no rule was found to block it.
     * The matched rule is therefore set to null.</p>
     *
     * @param domain normalized domain name that was checked
     * @return a filtering decision indicating that no rule matched
     *         and the query is allowed
     */
    public static FilterDecision noMatch(String domain) {
        return new FilterDecision(domain, false, null);
    }
}

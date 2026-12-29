package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.util.Validators;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles DNS filtering by checking queried domain names against the
 * application's blocked and allowed domain rules.
 *
 * <p>The engine maintains two separate collections: one for domains that
 * should be blocked and another for domains that should be allowed.
 * Rules also apply to subdomains. For example, a rule for
 * {@code example.com} also applies to {@code ads.example.com}.</p>
 *
 * <p>When a domain matches both an allowed rule and a blocked rule,
 * the more specific rule takes priority. If both matching rules have
 * the same level of specificity, the allow rule takes priority.</p>
 *
 * <p>The rule collections use concurrent sets, allowing them to be
 * accessed and updated safely by multiple threads.</p>
 */
public class FilterEngine {

    /**
     * Stores normalized domain names that should be blocked.
     */
    private final Set<String> blocked = ConcurrentHashMap.newKeySet();

    /**
     * Stores normalized domain names that should be allowed.
     */
    private final Set<String> allowed = ConcurrentHashMap.newKeySet();

    /**
     * Adds a domain to the blocked rules.
     *
     * <p>The domain is validated and normalized before being stored.
     * The rule also applies to any subdomains of the given domain.</p>
     *
     * @param domain domain name to block
     * @throws IllegalArgumentException if the domain is invalid
     */
    public void block(String domain) {
        blocked.add(checked(domain));
    }

    /**
     * Adds a domain to the allowed rules.
     *
     * <p>The domain is validated and normalized before being stored.
     * The rule also applies to any subdomains of the given domain.</p>
     *
     * @param domain domain name to allow
     * @throws IllegalArgumentException if the domain is invalid
     */
    public void allow(String domain) {
        allowed.add(checked(domain));
    }

    /**
     * Removes a domain from both the blocked and allowed rule collections.
     *
     * <p>The supplied domain is normalized before removal. If the domain
     * does not exist in either collection, no changes are made.</p>
     *
     * @param domain domain name whose filtering rules should be removed
     */
    public void removeRule(String domain) {
        String d = Validators.normalizeDomain(domain);
        blocked.remove(d);
        allowed.remove(d);
    }

    /**
     * Checks a queried domain against all available filtering rules
     * and determines whether the query should be allowed or blocked.
     *
     * <p>The queried domain is normalized first. The engine then searches
     * both rule collections for matching entries, including rules that
     * apply to parent domains.</p>
     *
     * <p>If neither collection contains a matching rule, a no-match
     * decision is returned. If only one type of rule matches, that
     * rule determines the result. When both types match, the longer,
     * more specific domain rule takes priority. If both matches have
     * equal length, the allow rule takes priority.</p>
     *
     * @param queriedDomain domain name requested by the DNS query
     * @return filtering decision indicating whether the query is allowed,
     *         blocked, or has no matching rule
     */
    public FilterDecision evaluate(String queriedDomain) {
        String domain = Validators.normalizeDomain(queriedDomain);
        String allowMatch = mostSpecificMatch(domain, allowed);
        String blockMatch = mostSpecificMatch(domain, blocked);

        if (blockMatch == null && allowMatch == null) {
            return FilterDecision.noMatch(domain);
        }
        if (blockMatch == null || (allowMatch != null && allowMatch.length() >= blockMatch.length())) {
            return FilterDecision.allow(domain, allowMatch);
        }
        return FilterDecision.block(domain, blockMatch);
    }

    /**
     * Searches for the most specific rule that matches a domain.
     *
     * <p>The search begins with the complete domain name. If no rule
     * matches, the method removes the leftmost label and checks the
     * remaining domain. This continues until a matching rule is found
     * or there are no more labels to check.</p>
     *
     * <p>For example, when checking {@code ads.example.com}, the method
     * checks {@code ads.example.com}, then {@code example.com}, and
     * finally {@code com}. The first matching rule is returned.</p>
     *
     * @param domain normalized domain name being checked
     * @param rules collection of domain rules to search through
     * @return the most specific matching rule, or null if no rule matches
     */
    private static String mostSpecificMatch(String domain, Set<String> rules) {
        String candidate = domain;
        while (!candidate.isEmpty()) {
            if (rules.contains(candidate)) {
                return candidate;
            }
            int dot = candidate.indexOf('.');
            candidate = dot < 0 ? "" : candidate.substring(dot + 1);
        }
        return null;
    }

    /**
     * Validates a domain name and converts it into its normalized form.
     *
     * <p>This method is used before adding a domain to either filtering
     * collection. Invalid domain names are rejected instead of being
     * stored as rules.</p>
     *
     * @param domain domain name to validate and normalize
     * @return normalized domain name
     * @throws IllegalArgumentException if the domain is not valid
     */
    private static String checked(String domain) {
        if (!Validators.isValidDomain(domain)) {
            throw new IllegalArgumentException("Invalid domain: '" + domain + "'");
        }
        return Validators.normalizeDomain(domain);
    }
}

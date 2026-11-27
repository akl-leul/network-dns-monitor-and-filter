package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.util.Validators;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Decides whether a DNS query is blocked.
 *
 * <p>A rule for {@code example.com} also matches every subdomain such as
 * {@code ads.example.com}. When both lists match, the more specific rule wins,
 * and on a tie the allow rule wins.
 */
public class FilterEngine {

    private final Set<String> blocked = ConcurrentHashMap.newKeySet();
    private final Set<String> allowed = ConcurrentHashMap.newKeySet();

    public void block(String domain) {
        blocked.add(checked(domain));
    }

    public void allow(String domain) {
        allowed.add(checked(domain));
    }

    public void removeRule(String domain) {
        String d = Validators.normalizeDomain(domain);
        blocked.remove(d);
        allowed.remove(d);
    }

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

    /** Walks from the full name up to the top-level label, returning the first rule found. */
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

    private static String checked(String domain) {
        if (!Validators.isValidDomain(domain)) {
            throw new IllegalArgumentException("Invalid domain: '" + domain + "'");
        }
        return Validators.normalizeDomain(domain);
    }
}

package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.util.Validators;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Filters out noisy background/infrastructure domains from usage analytics. */
public class IgnoreListService {

    private final Set<String> ignoredDomains = ConcurrentHashMap.newKeySet();

    public IgnoreListService() {
        ignoredDomains.add("localhost");
        ignoredDomains.add("local");
        ignoredDomains.add("arpa");
        ignoredDomains.add("in-addr.arpa");
        ignoredDomains.add("ip6.arpa");
        ignoredDomains.add("connectivitycheck.gstatic.com");
        ignoredDomains.add("detectportal.firefox.com");
        ignoredDomains.add("msftconnecttest.com");
    }

    public IgnoreListService(Collection<String> domains) {
        if (domains != null) {
            domains.forEach(this::add);
        }
    }

    public void add(String domainOrSuffix) {
        if (domainOrSuffix != null && !domainOrSuffix.isBlank()) {
            ignoredDomains.add(Validators.normalizeDomain(domainOrSuffix));
        }
    }

    public boolean remove(String domainOrSuffix) {
        if (domainOrSuffix == null || domainOrSuffix.isBlank()) {
            return false;
        }
        return ignoredDomains.remove(Validators.normalizeDomain(domainOrSuffix));
    }

    public boolean isIgnored(String domain) {
        if (domain == null || domain.isBlank()) {
            return true;
        }
        String candidate = Validators.normalizeDomain(domain);
        while (!candidate.isEmpty()) {
            if (ignoredDomains.contains(candidate)) {
                return true;
            }
            int dot = candidate.indexOf('.');
            if (dot < 0) {
                break;
            }
            candidate = candidate.substring(dot + 1);
        }
        return false;
    }

    public Set<String> listIgnored() {
        return Set.copyOf(ignoredDomains);
    }
}

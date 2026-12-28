package com.sit.ipmanager.core.model;

/**
 * Target entity type matched by a filtering rule or {@link DomainPolicy}.
 *
 * <p>Indicates whether a rule evaluates raw domain patterns, high-level
 * {@link UsageCategory} buckets, or mapped application names.
 */
public enum RuleTargetType {

    /** Matches a specific domain name, subdomain, or suffix pattern. */
    DOMAIN,

    /** Matches a traffic classification category (for example, social, streaming, or ads). */
    CATEGORY,

    /** Matches a named application derived from {@link AppCatalogEntry} mappings. */
    APP
}

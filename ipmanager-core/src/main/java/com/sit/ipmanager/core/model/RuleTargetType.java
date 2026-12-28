package com.sit.ipmanager.core.model;

/**
 * Defines what kind of target a filtering rule or {@link DomainPolicy} checks
 * when deciding whether a DNS query or network traffic matches the rule.
 *
 * <p>Depending on the value chosen, a rule can match an exact domain name or
 * pattern, a broader traffic category, or a specific application. This lets
 * the filtering system apply rules at the level of detail that fits each
 * policy best.
 */
public enum RuleTargetType {

    /**
     * Matches DNS queries or network traffic against a domain name or domain
     * pattern.
     *
     * <p>Depending on how the filtering system performs matching, this can
     * cover a single domain, its subdomains, or a shared domain suffix.
     */
    DOMAIN,

    /**
     * Matches traffic based on the usage category assigned to it.
     *
     * <p>Categories group related kinds of network activity—such as social
     * media, video streaming, or advertisements—so one rule can cover many
     * related services at once instead of listing individual domains.
     */
    CATEGORY,

    /**
     * Matches traffic based on the name of a recognized application.
     *
     * <p>Application names are linked to domains using mappings from
     * {@link AppCatalogEntry}, allowing rules to target whole applications
     * rather than individual domain names.
     */
    APP
}

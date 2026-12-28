
package com.sit.ipmanager.core.model;

/**
 * Defines the type of target that a filtering rule or {@link DomainPolicy}
 * checks when deciding whether network traffic or a DNS query matches a rule.
 *
 * <p>A rule can target a specific domain, a broader traffic category, or
 * a named application. This allows the filtering system to apply policies
 * at different levels depending on the type of information being evaluated.
 */
public enum RuleTargetType {

    /**
     * Matches traffic or DNS queries based on a domain name or domain pattern.
     *
     * <p>A rule can target a specific domain, its subdomains, or a domain
     * suffix, depending on the matching logic used by the filtering system.
     */
    DOMAIN,

    /**
     * Matches traffic based on its assigned usage category.
     *
     * <p>Categories represent broader types of network activity, such as
     * social media, video streaming, or advertisements. This allows a rule
     * to target a group of related services instead of one specific domain.
     */
    CATEGORY,

    /**
     * Matches traffic based on the name of an application.
     *
     * <p>Application names are identified using mappings provided by
     * {@link AppCatalogEntry}. This allows filtering rules to target
     * recognized applications rather than individual domain names.
     */
    APP
}

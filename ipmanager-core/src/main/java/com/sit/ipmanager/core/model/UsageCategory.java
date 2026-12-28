package com.sit.ipmanager.core.model;

/**
 * High-level traffic categories assigned to queried domains for usage reporting,
 * catalog classification, and policy targeting.
 *
 * <p>Covers both legitimate activity buckets (such as education, cloud, and
 * developer tools) and security-related buckets like {@link #MALWARE}.
 */
public enum UsageCategory {

    /** Artificial intelligence platforms, assistants, and model APIs. */
    AI,

    /** Academic resources, courses, reference portals, and learning platforms. */
    EDUCATION,

    /** Office suites, note-taking, calendars, and workplace collaboration tools. */
    PRODUCTIVITY,

    /** Source control, registries, documentation, APIs, and build infrastructure. */
    DEVELOPER,

    /** Hosting, object storage, serverless, and infrastructure-as-a-service endpoints. */
    CLOUD,

    /** Messaging, email, voice/video calls, and chat services. */
    COMMUNICATION,

    /** Social networks, feeds, and community platforms. */
    SOCIAL_MEDIA,

    /** Video, audio, and live-broadcast media services. */
    STREAMING,

    /** Online games, launchers, matchmaking, and gaming stores. */
    GAMING,

    /** Journalism, publications, and current-events outlets. */
    NEWS,

    /** E-commerce storefronts, marketplaces, and retail sites. */
    SHOPPING,

    /** Banking, payments, brokerages, and financial services. */
    FINANCE,

    /** Airlines, transit, lodging, maps, and trip-booking services. */
    TRAVEL,

    /** Medical information, telehealth, wellness, and pharmacy portals. */
    HEALTH,

    /** Antivirus updates, identity providers, certificate checks, and security tooling. */
    SECURITY,

    /** System updaters, time sync, telemetry helpers, and general network utilities. */
    UTILITIES,

    /** Known malicious, phishing, command-and-control, or exploit domains. */
    MALWARE,

    /** Domains that do not fit or have not yet been mapped to a more specific category. */
    OTHER
}

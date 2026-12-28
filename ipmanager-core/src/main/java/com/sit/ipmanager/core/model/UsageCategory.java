package com.sit.ipmanager.core.model;

/**
 * Lists the main categories used to group domains and organize network traffic
 * information.
 *
 * <p>These categories help the application label visited websites and services
 * for usage reports, domain catalog organization, and filtering policy rules.
 * They cover everyday activities like education, communication, cloud services,
 * and entertainment, as well as security concerns such as {@link #MALWARE}.
 *
 * <p>Use {@link #OTHER} for domains that do not fit any specific category yet
 * or have not been classified.
 */
public enum UsageCategory {

    /**
     * Websites and services built around artificial intelligence, such as AI
     * assistants, platforms, and machine learning model APIs.
     */
    AI,

    /**
     * Educational websites and services, including academic resources, online
     * courses, reference materials, and learning platforms.
     */
    EDUCATION,

    /**
     * Tools that help organize work and get things done, such as office apps,
     * note-taking tools, calendars, and team collaboration platforms.
     */
    PRODUCTIVITY,

    /**
     * Services used for software development, including source code hosting,
     * package registries, technical documentation, APIs, and build tools.
     */
    DEVELOPER,

    /**
     * Cloud computing services, including hosting platforms, object storage,
     * serverless services, and internet-based infrastructure.
     */
    CLOUD,

    /**
     * Communication services, including messaging apps, email, voice calls,
     * video calls, and online chat platforms.
     */
    COMMUNICATION,

    /**
     * Social networking sites and community platforms where people share
     * content, interact, and follow updates or discussions.
     */
    SOCIAL_MEDIA,

    /**
     * Services that stream video, music, audio, or live broadcasts over the
     * internet.
     */
    STREAMING,

    /**
     * Online gaming services, including games, game launchers, matchmaking
     * systems, and digital game stores.
     */
    GAMING,

    /**
     * Websites that publish news, journalism, articles, and updates on current
     * events.
     */
    NEWS,

    /**
     * Online shopping websites, including retail stores, e-commerce platforms,
     * and digital marketplaces.
     */
    SHOPPING,

    /**
     * Financial services and platforms, including online banking, payments,
     * investment brokers, and other money-related tools.
     */
    FINANCE,

    /**
     * Travel and transportation services, including airlines, public transit,
     * accommodations, maps, and trip-booking platforms.
     */
    TRAVEL,

    /**
     * Healthcare and personal wellness websites and services, including medical
     * information, telehealth, wellness resources, and online pharmacies.
     */
    HEALTH,

    /**
     * Services that support online security, including antivirus updates,
     * identity providers, certificate checks, and security tools.
     */
    SECURITY,

    /**
     * General network and system utilities, including software updates, time
     * synchronization, telemetry support, and related network tools.
     */
    UTILITIES,

    /**
     * Domains flagged as malicious or linked to harmful activity, such as
     * malware distribution, phishing, command-and-control servers, or exploits.
     */
    MALWARE,

    /**
     * Catch-all category for domains that do not match any defined category or
     * have not yet been assigned a more specific one.
     */
    OTHER
}

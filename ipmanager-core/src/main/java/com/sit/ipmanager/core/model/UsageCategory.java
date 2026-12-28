
package com.sit.ipmanager.core.model;

/**
 * Defines the main categories used to classify domains and organize network
 * traffic information.
 *
 * <p>These categories help the application group visited websites and
 * services for usage reports, domain catalog organization, and filtering
 * policy rules. They cover common activities such as education, communication,
 * cloud services, and entertainment, as well as security-related categories
 * such as {@link #MALWARE}.
 *
 * <p>{@link #OTHER} is available for domains that do not fit into a specific
 * category or have not yet been assigned a more suitable classification.
 */
public enum UsageCategory {

    /**
     * Websites and services related to artificial intelligence, including
     * AI assistants, platforms, and machine learning model APIs.
     */
    AI,

    /**
     * Educational websites and services, including academic resources,
     * online courses, reference materials, and learning platforms.
     */
    EDUCATION,

    /**
     * Tools used to organize work and improve productivity, such as office
     * applications, note-taking tools, calendars, and collaboration platforms.
     */
    PRODUCTIVITY,

    /**
     * Services used in software development, including source code hosting,
     * package registries, technical documentation, APIs, and build tools.
     */
    DEVELOPER,

    /**
     * Cloud computing services, including hosting platforms, object storage,
     * serverless services, and infrastructure provided over the internet.
     */
    CLOUD,

    /**
     * Services used for communication, including messaging applications,
     * email, voice calls, video calls, and online chat platforms.
     */
    COMMUNICATION,

    /**
     * Social networking websites and community platforms where users share
     * content, interact with others, and follow updates or discussions.
     */
    SOCIAL_MEDIA,

    /**
     * Services that provide video, music, audio, and live-broadcast content
     * over the internet.
     */
    STREAMING,

    /**
     * Online gaming services, including games, game launchers, matchmaking
     * systems, and digital game stores.
     */
    GAMING,

    /**
     * Websites that provide news, journalism, publications, and information
     * about current events.
     */
    NEWS,

    /**
     * Websites used for online shopping, including retail stores,
     * e-commerce platforms, and online marketplaces.
     */
    SHOPPING,

    /**
     * Financial services and platforms, including banking, online payments,
     * investment brokers, and other financial activities.
     */
    FINANCE,

    /**
     * Services related to travel and transportation, including airlines,
     * public transit, accommodation, maps, and trip-booking platforms.
     */
    TRAVEL,

    /**
     * Websites and services related to healthcare and personal well-being,
     * including medical information, telehealth, wellness resources,
     * and online pharmacy services.
     */
    HEALTH,

    /**
     * Services that support online security, including antivirus updates,
     * identity providers, certificate checks, and security tools.
     */
    SECURITY,

    /**
     * General network and system services, including software updates,
     * time synchronization, telemetry support, and other network utilities.
     */
    UTILITIES,

    /**
     * Domains identified as malicious or associated with harmful online
     * activity, such as malware distribution, phishing, command-and-control
     * communication, or exploit-related activity.
     */
    MALWARE,

    /**
     * A general category for domains that do not match any of the defined
     * categories or have not yet been assigned a more specific category.
     */
    OTHER
}

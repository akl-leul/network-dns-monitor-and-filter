package com.sit.ipmanager.core.model;

/**
 * Lists the operating system platforms that the application can recognize when
 * discovering and monitoring devices on the network.
 *
 * <p>Knowing a device's platform lets the application pick the right commands,
 * output parsers, and diagnostic steps for that operating system.
 *
 * <p>If a device's operating system cannot be determined or does not match any
 * of the supported options, use {@link #UNKNOWN}.
 */
public enum Platform {

    /**
     * Marks a device or environment running Microsoft Windows.
     *
     * <p>Use this value when the application needs to run Windows-specific
     * commands or diagnostic steps.
     */
    WINDOWS,

    /**
     * Marks a device or environment running a Linux-based operating system.
     *
     * <p>Use this value when the application needs to run Linux-specific
     * commands or diagnostic steps.
     */
    LINUX,

    /**
     * Marks a device or environment running Apple's macOS operating system.
     *
     * <p>Use this value when the application needs to run macOS-specific
     * commands or diagnostic steps.
     */
    MACOS,

    /**
     * Marks a device whose operating system could not be identified or does not
     * fit any of the other values in this enum.
     *
     * <p>Use this value as a fallback when an operating system is unrecognized
     * or not directly supported here.
     */
    UNKNOWN
}

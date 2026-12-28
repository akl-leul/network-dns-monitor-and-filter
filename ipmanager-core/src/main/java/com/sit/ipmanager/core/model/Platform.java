
package com.sit.ipmanager.core.model;

/**
 * Defines the operating system platforms that the application can identify
 * when discovering and monitoring network devices.
 *
 * <p>The platform information helps the application determine which
 * operating system a detected device is running. It can also be used to
 * select suitable commands, output parsers, and diagnostic procedures for
 * different operating systems.
 *
 * <p>If the operating system cannot be identified or does not match one of
 * the explicitly supported platforms, {@link #UNKNOWN} can be used.
 */
public enum Platform {

    /**
     * Represents a device or runtime environment running Microsoft Windows.
     *
     * <p>This value can be used when selecting Windows-specific commands
     * and diagnostic procedures.
     */
    WINDOWS,

    /**
     * Represents a device or runtime environment running a Linux-based
     * operating system.
     *
     * <p>This value can be used when selecting Linux-specific commands
     * and diagnostic procedures.
     */
    LINUX,

    /**
     * Represents a device or runtime environment running Apple's macOS
     * operating system.
     *
     * <p>This value can be used when selecting macOS-specific commands
     * and diagnostic procedures.
     */
    MACOS,

    /**
     * Represents a device whose operating system is unknown or cannot be
     * classified as one of the available platform values.
     *
     * <p>This value is also suitable when the detected operating system
     * is not explicitly represented by this enum.
     */
    UNKNOWN
}

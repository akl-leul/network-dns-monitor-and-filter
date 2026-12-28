package com.sit.ipmanager.core.model;

/**
 * Operating system platforms supported for host discovery, probing, and runtime
 * execution.
 *
 * <p>Used to classify detected endpoints and choose platform-specific commands,
 * parsers, or diagnostics when available.
 */
public enum Platform {

    /** Microsoft Windows host or runtime environment. */
    WINDOWS,

    /** Linux-based host or runtime environment. */
    LINUX,

    /** Apple macOS host or runtime environment. */
    MACOS,

    /** Operating system could not be determined or is not explicitly listed. */
    UNKNOWN
}

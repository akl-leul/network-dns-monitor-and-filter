```java
package com.sit.ipmanager.core.model;

/**
 * Defines the severity levels used to describe how serious an alert is
 * during network monitoring.
 *
 * <p>Each severity level indicates how urgently an alert should be handled.
 * The levels are arranged from the lowest severity to the highest severity:
 * {@code INFO}, {@code WARNING}, and {@code CRITICAL}.
 *
 * <p>These levels help the application and its users understand which
 * network events need attention. They can also be used to filter alerts,
 * sort them by importance, or decide which alerts should be handled first.
 */
public enum AlertSeverity {

    /**
     * Represents an informational alert that reports an event or condition
     * without indicating an immediate problem.
     *
     * <p>No immediate action is required, but the information may still be
     * useful for monitoring the network and keeping track of system activity.
     */
    INFO,

    /**
     * Represents a possible problem or unusual network condition that
     * should be checked.
     *
     * <p>The situation may not require immediate intervention, but it should
     * be reviewed to determine whether further action is necessary.
     */
    WARNING,

    /**
     * Represents a serious network problem that requires urgent attention.
     *
     * <p>This level is used for conditions that may significantly affect
     * network operation or device availability. The problem should be
     * investigated and addressed as soon as possible.
     */
    CRITICAL
}
```

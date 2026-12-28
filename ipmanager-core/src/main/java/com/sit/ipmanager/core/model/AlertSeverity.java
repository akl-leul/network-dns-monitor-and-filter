package com.sit.ipmanager.core.model;

/**
 * Defines how serious a network monitoring alert is, helping users and the
 * application understand how urgently an event needs attention.
 *
 * <p>The levels are listed from least urgent to most urgent: {@code INFO},
 * {@code WARNING}, and {@code CRITICAL}.
 *
 * <p>You can use these levels to filter alerts, sort them by priority, and
 * decide which network issues should be handled first.
 */
public enum AlertSeverity {

    /**
     * Marks a routine informational alert about a network event or status
     * change that does not signal an immediate problem.
     *
     * <p>No urgent action is needed, though keeping track of these alerts is
     * useful for monitoring overall network activity and system history.
     */
    INFO,

    /**
     * Marks a potential problem or unusual condition on the network that
     * deserves a closer look.
     *
     * <p>It may not need immediate fixing right away, but someone should review
     * it to decide whether action is needed before it turns into a bigger
     * issue.
     */
    WARNING,

    /**
     * Marks a serious network problem that needs urgent attention.
     *
     * <p>Use this level for issues that can heavily impact network performance
     * or take devices offline. It should be investigated and resolved as
     * quickly as possible.
     */
    CRITICAL
}

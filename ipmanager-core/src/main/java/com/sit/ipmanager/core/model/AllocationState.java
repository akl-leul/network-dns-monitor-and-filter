package com.sit.ipmanager.core.model;

/**
 * Represents the lifecycle state of an IP address inside a managed address pool.
 *
 * <p>Helps the IP manager track whether an address is free to assign, currently
 * in use, held for a specific host, or permanently pinned.
 */
public enum AllocationState {

    /** Unassigned and eligible for dynamic allocation. */
    AVAILABLE,

    /** Currently leased or assigned to an active client or device. */
    ALLOCATED,

    /** Held back for a planned or specific assignment without being actively bound yet. */
    RESERVED,

    /** Permanently configured on a host outside dynamic lease rotation. */
    STATIC
}

package com.sit.ipmanager.core.model;

/**
 * Lists the possible states of an IP address within a managed IP address pool.
 *
 * <p>The IP manager relies on these states to track how every address is being
 * used and whether it is safe to hand out to a device. An address can be free
 * for assignment, currently assigned to a device, set aside for a specific
 * future use, or permanently configured as a static address.
 *
 * <p>Tracking these states helps keep IP assignments accurate and stops the
 * system from accidentally assigning an address that is already in use or
 * reserved for something else.
 */
public enum AllocationState {

    /**
     * Marks an IP address as free and not currently assigned to any device.
     *
     * <p>The IP manager can pick this address whenever a device requests a new
     * address through dynamic allocation from the pool.
     */
    AVAILABLE,

    /**
     * Marks an IP address as currently assigned to a device or client and in
     * active use.
     *
     * <p>While this state is active, the address must not be given to any
     * other device to avoid conflicts.
     */
    ALLOCATED,

    /**
     * Marks an IP address as set aside for a specific device or planned future
     * assignment, even though it is not actively in use yet.
     *
     * <p>Keeping the address reserved prevents normal dynamic allocation from
     * handing it out to another device before it is needed.
     */
    RESERVED,

    /**
     * Marks an IP address as manually configured on a device and meant to stay
     * tied to that device long-term.
     *
     * <p>Unlike dynamically assigned addresses, static addresses are not
     * handed out or renewed through the normal lease process.
     */
    STATIC
}

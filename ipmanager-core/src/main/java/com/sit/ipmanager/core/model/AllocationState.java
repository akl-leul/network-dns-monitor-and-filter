```java
package com.sit.ipmanager.core.model;

/**
 * Defines the different states that an IP address can have inside a
 * managed IP address pool.
 *
 * <p>The IP manager uses these states to keep track of how each address
 * is being used and whether it can be assigned to a device. An address
 * may be available for assignment, already assigned to a device, reserved
 * for a particular purpose, or configured as a permanent static address.
 *
 * <p>These states help the application manage IP addresses correctly and
 * prevent addresses that are already assigned or reserved from being
 * given to another device unintentionally.
 */
public enum AllocationState {

    /**
     * Indicates that the IP address is not currently assigned to any device
     * and is available for dynamic allocation.
     *
     * <p>The IP manager can select this address when a device needs an IP
     * address from the managed pool.
     */
    AVAILABLE,

    /**
     * Indicates that the IP address has already been assigned to a device
     * or client and is currently in use.
     *
     * <p>The address should not be assigned to another device while the
     * existing allocation is active.
     */
    ALLOCATED,

    /**
     * Indicates that the IP address has been set aside for a particular
     * device or future assignment but is not currently assigned for active use.
     *
     * <p>Keeping an address reserved prevents the normal dynamic allocation
     * process from assigning it to another device before its intended use.
     */
    RESERVED,

    /**
     * Indicates that the IP address has been manually configured on a
     * device and is intended to remain assigned to that device.
     *
     * <p>Unlike dynamically allocated addresses, a static address is not
     * managed through the normal process of assigning and renewing dynamic
     * leases.
     */
    STATIC
}
```

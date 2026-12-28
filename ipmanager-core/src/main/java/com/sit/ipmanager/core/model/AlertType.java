```java
package com.sit.ipmanager.core.model;

/**
 * Defines the different types of network events that can cause the
 * application to generate monitoring alerts.
 *
 * <p>Each alert type represents a particular network condition or problem,
 * such as duplicate IP addresses, devices going offline, unknown devices
 * joining the network, or violations of security policies.
 *
 * <p>These types help the application organize alerts into meaningful
 * categories. They can be used by alert classes, filtering rules, and
 * reporting features to identify, group, and manage related network events
 * consistently.
 */
public enum AlertType {

    /**
     * Represents a situation where two or more devices appear to use the
     * same IP address at the same time.
     *
     * <p>This can cause communication problems because the network may not
     * be able to identify the correct device associated with that address.
     */
    DUPLICATE_IP,

    /**
     * Represents a situation where a device being monitored stops
     * responding within the expected monitoring period.
     *
     * <p>This may indicate that the device has been disconnected, turned off,
     * lost its network connection, or become unavailable for another reason.
     */
    DEVICE_OFFLINE,

    /**
     * Represents a situation where a device with an unknown or unregistered
     * MAC address or IP address is detected on the network.
     *
     * <p>This alert helps administrators identify devices that are not
     * recognized by the application's existing device records and determine
     * whether they should be allowed on the network.
     */
    UNKNOWN_DEVICE,

    /**
     * Represents a situation where network traffic or device behavior
     * violates a security rule or access policy configured in the
     * application.
     *
     * <p>This alert helps administrators identify activities that do not
     * follow the network's security requirements and investigate whether
     * further action is needed.
     */
    POLICY_VIOLATION
}
```

```java
package com.sit.ipmanager.core.model;

/**
 * Defines how the application should handle DNS queries that match a
 * particular DNS filtering rule.
 *
 * <p>When the DNS filtering system checks a domain name, the block mode
 * determines whether the matching request should be allowed to continue
 * or prevented from resolving normally.
 *
 * <p>This enum is used by policy evaluation and DNS filtering components
 * to decide what action should be taken when monitored DNS traffic matches
 * a configured rule.
 */
public enum BlockMode {

    /**
     * Allows matching DNS queries to continue and resolve normally.
     *
     * <p>When this mode is used, the DNS filtering system does not block
     * the matching domain request.
     */
    ALLOW,

    /**
     * Prevents matching DNS queries from resolving normally.
     *
     * <p>When this mode is used, the DNS filtering system rejects the
     * matching request or redirects it to a sinkhole instead of allowing
     * the requested domain to resolve normally.
     */
    BLOCK
}
```

package com.sit.ipmanager.core.model;

/**
 * Common contract for domain entities identified by a non-null string ID.
 *
 * <p>Implemented by core model types (such as accounts, policies, pools, and
 * consent records) so repositories and services can look them up uniformly.
 */
public interface NetworkEntity {

    /**
     * Returns the unique identifier for this entity.
     *
     * @return the entity ID
     */
    String getId();
}

package com.sit.ipmanager.core.model;

/**
 * Provides a shared contract for network-related objects that each have a
 * unique string ID.
 *
 * <p>Any class that implements this interface must supply a method returning
 * its ID. That lets repositories and services treat different kinds of network
 * objects—such as accounts, policies, IP pools, and consent records—in a
 * consistent way when looking them up, storing them, or managing them.
 *
 * <p>Each implementing class is responsible for making sure the ID it returns
 * is never {@code null}.
 */
public interface NetworkEntity {

    /**
     * Gets the unique string identifier belonging to this network entity.
     *
     * <p>Repositories and services rely on this ID to tell one entity apart
     * from another when searching, tracking, or updating records.
     *
     * @return the unique, non-null string identifier for this entity
     */
    String getId();
}

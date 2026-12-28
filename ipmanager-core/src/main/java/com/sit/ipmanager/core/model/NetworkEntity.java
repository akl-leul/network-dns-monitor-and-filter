
package com.sit.ipmanager.core.model;

/**
 * Defines a common interface for network-related objects that have a unique
 * string identifier.
 *
 * <p>Classes that implement this interface must provide a method to return
 * their ID. This allows different types of network objects, such as accounts,
 * policies, IP pools, and consent records, to be identified and handled
 * consistently by repositories and services.
 *
 * <p>Each implementing class is responsible for providing a non-null ID.
 */
public interface NetworkEntity {

    /**
     * Returns the unique identifier of this network entity.
     *
     * <p>The ID is used to distinguish this entity from other entities and
     * can be used by repositories or services when searching for or managing it.
     *
     * @return the unique string identifier of this entity
     */
    String getId();
}

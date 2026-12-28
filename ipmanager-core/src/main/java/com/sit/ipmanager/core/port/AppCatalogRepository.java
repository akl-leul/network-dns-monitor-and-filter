
package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.AppCatalogEntry;
import java.util.List;
import java.util.Optional;

/**
 * Defines the operations for storing and retrieving application catalog
 * entries that associate applications with their related domains.
 *
 * <p>This repository provides methods to save multiple catalog entries,
 * look up an entry using its domain, and retrieve all stored entries.
 */
public interface AppCatalogRepository {

    /**
     * Saves multiple application catalog entries.
     *
     * @param entries the list of catalog entries to save
     */
    void saveAll(List<AppCatalogEntry> entries);

    /**
     * Finds an application catalog entry associated with the given domain.
     *
     * @param domain the domain to search for
     * @return an {@link Optional} containing the matching entry if one is
     *         found, or an empty {@link Optional} if no matching entry exists
     */
    Optional<AppCatalogEntry> findByDomain(String domain);

    /**
     * Retrieves all application catalog entries stored in the repository.
     *
     * @return a list containing all stored entries, or an empty list if
     *         no entries are available
     */
    List<AppCatalogEntry> findAll();
}

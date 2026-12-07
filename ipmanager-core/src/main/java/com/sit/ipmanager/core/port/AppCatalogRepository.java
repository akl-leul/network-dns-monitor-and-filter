package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.AppCatalogEntry;
import java.util.List;
import java.util.Optional;

/** Port for storing and querying application-to-domain catalog mappings. */
public interface AppCatalogRepository {
    void saveAll(List<AppCatalogEntry> entries);
    Optional<AppCatalogEntry> findByDomain(String domain);
    List<AppCatalogEntry> findAll();
}

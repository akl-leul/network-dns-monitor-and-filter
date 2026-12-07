package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.SiteName;
import java.util.List;
import java.util.Optional;

/** Port for storing and querying human-friendly {@link SiteName} mappings. */
public interface SiteNameRepository {
    void saveAll(List<SiteName> entries);
    Optional<SiteName> findByDomain(String domain);
    List<SiteName> findAll();
}

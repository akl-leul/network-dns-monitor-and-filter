package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.Scan;
import java.util.List;

/** Port for persisting and querying {@link Scan} execution history. */
public interface ScanRepository extends Repository<Scan, String> {
    List<Scan> findRecent(int limit);
}

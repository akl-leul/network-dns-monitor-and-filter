package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.ScanResult;
import java.util.List;

/** Port for persisting and querying {@link ScanResult} host observations. */
public interface ScanResultRepository {
    void saveAll(List<ScanResult> results);
    List<ScanResult> findByScanId(String scanId);
}

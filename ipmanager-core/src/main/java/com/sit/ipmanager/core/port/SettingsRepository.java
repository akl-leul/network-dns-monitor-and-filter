package com.sit.ipmanager.core.port;

import java.util.Map;
import java.util.Optional;

/** Port for persisting key-value application settings. */
public interface SettingsRepository {
    void set(String key, String value);
    Optional<String> get(String key);
    Map<String, String> findAll();
    boolean delete(String key);
}

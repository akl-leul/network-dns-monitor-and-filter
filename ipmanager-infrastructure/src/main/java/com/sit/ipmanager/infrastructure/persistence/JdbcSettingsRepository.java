package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.port.SettingsRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** SQLite-backed implementation of {@link SettingsRepository}. */
public class JdbcSettingsRepository implements SettingsRepository {

    private final JdbcSupport jdbc;

    public JdbcSettingsRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void set(String key, String value) {
        if (key == null || key.isBlank()) return;
        jdbc.executeUpdate("""
                INSERT INTO settings (setting_key, setting_value)
                VALUES (?, ?)
                ON CONFLICT(setting_key) DO UPDATE SET setting_value = excluded.setting_value
                """, ps -> {
            ps.setString(1, key.trim());
            ps.setString(2, value != null ? value : "");
        });
    }

    @Override
    public Optional<String> get(String key) {
        if (key == null || key.isBlank()) return Optional.empty();
        return jdbc.queryList("SELECT setting_value FROM settings WHERE setting_key = ?",
                ps -> ps.setString(1, key.trim()),
                rs -> rs.getString("setting_value")).stream().findFirst();
    }

    @Override
    public Map<String, String> findAll() {
        Map<String, String> map = new LinkedHashMap<>();
        jdbc.queryList("SELECT setting_key, setting_value FROM settings ORDER BY setting_key",
                null,
                rs -> map.put(rs.getString("setting_key"), rs.getString("setting_value")));
        return map;
    }

    @Override
    public boolean delete(String key) {
        if (key == null || key.isBlank()) return false;
        return jdbc.executeUpdate("DELETE FROM settings WHERE setting_key = ?",
                ps -> ps.setString(1, key.trim())) > 0;
    }
}

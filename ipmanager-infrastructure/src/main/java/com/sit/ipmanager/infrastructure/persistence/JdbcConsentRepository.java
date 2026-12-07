package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.DeviceConsent;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.ConsentRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link ConsentRepository}. */
public class JdbcConsentRepository implements ConsentRepository {

    private final JdbcSupport jdbc;

    public JdbcConsentRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(DeviceConsent consent) {
        if (consent == null) return;
        jdbc.executeUpdate("""
                INSERT INTO device_consents (id, mac_address, consented, recorded_at, recorded_by, notes)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    consented = excluded.consented,
                    recorded_at = excluded.recorded_at,
                    recorded_by = excluded.recorded_by,
                    notes = excluded.notes
                """, ps -> {
            ps.setString(1, consent.getId());
            ps.setString(2, consent.getMacAddress().toString());
            ps.setInt(3, consent.isConsented() ? 1 : 0);
            ps.setString(4, consent.getRecordedAt().toString());
            ps.setString(5, consent.getRecordedBy());
            ps.setString(6, consent.getNotes());
        });
    }

    @Override
    public Optional<DeviceConsent> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM device_consents WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public Optional<DeviceConsent> findByMac(MacAddress macAddress) {
        if (macAddress == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM device_consents WHERE mac_address = ?",
                ps -> ps.setString(1, macAddress.toString()), this::mapRow).stream().findFirst();
    }

    @Override
    public List<DeviceConsent> findAll() {
        return jdbc.queryList("SELECT * FROM device_consents ORDER BY recorded_at DESC", null, this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM device_consents WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private DeviceConsent mapRow(ResultSet rs) throws SQLException {
        return new DeviceConsent(
                rs.getString("id"),
                MacAddress.parse(rs.getString("mac_address")),
                rs.getInt("consented") != 0,
                Instant.parse(rs.getString("recorded_at")),
                rs.getString("recorded_by"),
                rs.getString("notes"));
    }
}

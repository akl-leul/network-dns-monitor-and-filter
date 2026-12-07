package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.RegisteredDevice;
import com.sit.ipmanager.core.port.InventoryRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link InventoryRepository}. */
public class JdbcInventoryRepository implements InventoryRepository {

    private final JdbcSupport jdbc;

    public JdbcInventoryRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(RegisteredDevice device) {
        if (device == null) return;
        jdbc.executeUpdate("""
                INSERT INTO inventory_devices
                    (id, mac_address, assigned_ip, hostname, owner, department, notes, registered_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    mac_address = excluded.mac_address,
                    assigned_ip = excluded.assigned_ip,
                    hostname = excluded.hostname,
                    owner = excluded.owner,
                    department = excluded.department,
                    notes = excluded.notes
                """, ps -> {
            ps.setString(1, device.getId());
            ps.setString(2, device.getMacAddress().toString());
            ps.setString(3, device.getAssignedIp() != null ? device.getAssignedIp().toString() : null);
            ps.setString(4, device.getHostname());
            ps.setString(5, device.getOwner());
            ps.setString(6, device.getDepartment());
            ps.setString(7, device.getNotes());
            ps.setString(8, device.getRegisteredAt().toString());
        });
    }

    @Override
    public Optional<RegisteredDevice> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM inventory_devices WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public Optional<RegisteredDevice> findByMac(MacAddress macAddress) {
        if (macAddress == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM inventory_devices WHERE mac_address = ?",
                ps -> ps.setString(1, macAddress.toString()), this::mapRow).stream().findFirst();
    }

    @Override
    public List<RegisteredDevice> findAll() {
        return jdbc.queryList("SELECT * FROM inventory_devices ORDER BY hostname, mac_address", null, this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM inventory_devices WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private RegisteredDevice mapRow(ResultSet rs) throws SQLException {
        String ipStr = rs.getString("assigned_ip");
        return new RegisteredDevice(
                rs.getString("id"),
                MacAddress.parse(rs.getString("mac_address")),
                ipStr != null && !ipStr.isBlank() ? IPAddress.parse(ipStr) : null,
                rs.getString("hostname"),
                rs.getString("owner"),
                rs.getString("department"),
                rs.getString("notes"),
                Instant.parse(rs.getString("registered_at")));
    }
}

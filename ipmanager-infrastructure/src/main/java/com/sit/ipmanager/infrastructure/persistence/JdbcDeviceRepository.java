package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DeviceStatus;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.DeviceRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link DeviceRepository}. */
public class JdbcDeviceRepository implements DeviceRepository {

    private final JdbcSupport jdbc;

    public JdbcDeviceRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(Device device) {
        if (device == null) return;
        jdbc.executeUpdate("""
                INSERT INTO devices (mac_address, ip_address, hostname, status, last_seen)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(mac_address) DO UPDATE SET
                    ip_address = excluded.ip_address,
                    hostname = excluded.hostname,
                    status = excluded.status,
                    last_seen = excluded.last_seen
                """, ps -> {
            ps.setString(1, device.getMacAddress().toString());
            ps.setString(2, device.getIpAddress().toString());
            ps.setString(3, device.getHostname());
            ps.setString(4, device.getStatus().name());
            ps.setString(5, device.getLastSeen().toString());
        });
    }

    @Override
    public Optional<Device> findByMac(MacAddress mac) {
        if (mac == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM devices WHERE mac_address = ?",
                ps -> ps.setString(1, mac.toString()), this::mapRow).stream().findFirst();
    }

    @Override
    public Optional<Device> findByIp(IPAddress ip) {
        if (ip == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM devices WHERE ip_address = ?",
                ps -> ps.setString(1, ip.toString()), this::mapRow).stream().findFirst();
    }

    @Override
    public List<Device> findAll() {
        return jdbc.queryList("SELECT * FROM devices ORDER BY ip_address", null, this::mapRow);
    }

    @Override
    public boolean deleteByMac(MacAddress mac) {
        if (mac == null) return false;
        return jdbc.executeUpdate("DELETE FROM devices WHERE mac_address = ?",
                ps -> ps.setString(1, mac.toString())) > 0;
    }

    private Device mapRow(ResultSet rs) throws SQLException {
        return new Device(
                IPAddress.parse(rs.getString("ip_address")),
                MacAddress.parse(rs.getString("mac_address")),
                rs.getString("hostname"),
                DeviceStatus.valueOf(rs.getString("status")),
                Instant.parse(rs.getString("last_seen")));
    }
}

package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.AllocationState;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.IpAllocation;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.IpAllocationRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link IpAllocationRepository}. */
public class JdbcIpAllocationRepository implements IpAllocationRepository {

    private final JdbcSupport jdbc;

    public JdbcIpAllocationRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(IpAllocation allocation) {
        if (allocation == null) return;
        jdbc.executeUpdate("""
                INSERT INTO ip_allocations (ip_address, mac_address, hostname, state, allocated_at)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(ip_address) DO UPDATE SET
                    mac_address = excluded.mac_address,
                    hostname = excluded.hostname,
                    state = excluded.state,
                    allocated_at = excluded.allocated_at
                """, ps -> {
            ps.setString(1, allocation.getIpAddress().toString());
            ps.setString(2, allocation.getMacAddress() != null ? allocation.getMacAddress().toString() : null);
            ps.setString(3, allocation.getHostname());
            ps.setString(4, allocation.getState().name());
            ps.setString(5, allocation.getAllocatedAt().toString());
        });
    }

    @Override
    public Optional<IpAllocation> findByIp(IPAddress ipAddress) {
        if (ipAddress == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM ip_allocations WHERE ip_address = ?",
                ps -> ps.setString(1, ipAddress.toString()), this::mapRow).stream().findFirst();
    }

    @Override
    public List<IpAllocation> findAll() {
        return jdbc.queryList("SELECT * FROM ip_allocations ORDER BY ip_address", null, this::mapRow);
    }

    @Override
    public boolean deleteByIp(IPAddress ipAddress) {
        if (ipAddress == null) return false;
        return jdbc.executeUpdate("DELETE FROM ip_allocations WHERE ip_address = ?",
                ps -> ps.setString(1, ipAddress.toString())) > 0;
    }

    private IpAllocation mapRow(ResultSet rs) throws SQLException {
        String macStr = rs.getString("mac_address");
        return new IpAllocation(
                IPAddress.parse(rs.getString("ip_address")),
                macStr != null && !macStr.isBlank() ? MacAddress.parse(macStr) : null,
                rs.getString("hostname"),
                AllocationState.valueOf(rs.getString("state")),
                Instant.parse(rs.getString("allocated_at")));
    }
}

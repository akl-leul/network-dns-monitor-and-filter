package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.exception.DatabaseException;
import com.sit.ipmanager.core.model.DeviceGroup;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.DeviceGroupRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link DeviceGroupRepository}. */
public class JdbcDeviceGroupRepository implements DeviceGroupRepository {

    private final JdbcSupport jdbc;

    public JdbcDeviceGroupRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(DeviceGroup group) {
        if (group == null) return;
        try (Connection conn = jdbc.openConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("""
                        INSERT INTO device_groups (id, name, description)
                        VALUES (?, ?, ?)
                        ON CONFLICT(id) DO UPDATE SET name = excluded.name, description = excluded.description
                        """)) {
                    ps.setString(1, group.getId());
                    ps.setString(2, group.getName());
                    ps.setString(3, group.getDescription());
                    ps.executeUpdate();
                }
                try (PreparedStatement del = conn.prepareStatement("DELETE FROM device_group_members WHERE group_id = ?")) {
                    del.setString(1, group.getId());
                    del.executeUpdate();
                }
                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO device_group_members (group_id, mac_address) VALUES (?, ?)")) {
                    for (MacAddress mac : group.getMemberMacs()) {
                        ins.setString(1, group.getId());
                        ins.setString(2, mac.toString());
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to save DeviceGroup " + group.getId(), ex);
        }
    }

    @Override
    public Optional<DeviceGroup> findById(String id) {
        if (id == null) return Optional.empty();
        List<DeviceGroup> list = jdbc.queryList("SELECT * FROM device_groups WHERE id = ?",
                ps -> ps.setString(1, id), this::mapGroup);
        if (list.isEmpty()) return Optional.empty();
        DeviceGroup group = list.get(0);
        loadMembers(group);
        return Optional.of(group);
    }

    @Override
    public List<DeviceGroup> findAll() {
        List<DeviceGroup> groups = jdbc.queryList("SELECT * FROM device_groups ORDER BY name", null, this::mapGroup);
        for (DeviceGroup group : groups) {
            loadMembers(group);
        }
        return new ArrayList<>(groups);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM device_groups WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private DeviceGroup mapGroup(ResultSet rs) throws SQLException {
        return new DeviceGroup(rs.getString("id"), rs.getString("name"), rs.getString("description"));
    }

    private void loadMembers(DeviceGroup group) {
        List<MacAddress> macs = jdbc.queryList(
                "SELECT mac_address FROM device_group_members WHERE group_id = ?",
                ps -> ps.setString(1, group.getId()),
                rs -> MacAddress.parse(rs.getString("mac_address")));
        macs.forEach(group::addMember);
    }
}

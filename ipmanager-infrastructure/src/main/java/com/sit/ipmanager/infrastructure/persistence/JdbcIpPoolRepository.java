package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.IpPool;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.IpPoolRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link IpPoolRepository}. */
public class JdbcIpPoolRepository implements IpPoolRepository {

    private final JdbcSupport jdbc;

    public JdbcIpPoolRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(IpPool pool) {
        if (pool == null) return;
        jdbc.executeUpdate("""
                INSERT INTO ip_pools (id, name, subnet_name, subnet_cidr, range_start, range_end, description)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    name = excluded.name,
                    subnet_name = excluded.subnet_name,
                    subnet_cidr = excluded.subnet_cidr,
                    range_start = excluded.range_start,
                    range_end = excluded.range_end,
                    description = excluded.description
                """, ps -> {
            ps.setString(1, pool.getId());
            ps.setString(2, pool.getName());
            ps.setString(3, pool.getSubnet().getName());
            ps.setString(4, pool.getSubnet().getCidr());
            ps.setString(5, pool.getRangeStart().toString());
            ps.setString(6, pool.getRangeEnd().toString());
            ps.setString(7, pool.getDescription());
        });
    }

    @Override
    public Optional<IpPool> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM ip_pools WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public List<IpPool> findAll() {
        return jdbc.queryList("SELECT * FROM ip_pools ORDER BY name", null, this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM ip_pools WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private IpPool mapRow(ResultSet rs) throws SQLException {
        Subnet subnet = new Subnet(rs.getString("subnet_name"), rs.getString("subnet_cidr"));
        return new IpPool(
                rs.getString("id"),
                rs.getString("name"),
                subnet,
                IPAddress.parse(rs.getString("range_start")),
                IPAddress.parse(rs.getString("range_end")),
                rs.getString("description"));
    }
}

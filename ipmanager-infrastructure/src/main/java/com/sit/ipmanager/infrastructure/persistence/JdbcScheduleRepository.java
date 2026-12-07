package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.Schedule;
import com.sit.ipmanager.core.port.ScheduleRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** SQLite-backed implementation of {@link ScheduleRepository}. */
public class JdbcScheduleRepository implements ScheduleRepository {

    private final JdbcSupport jdbc;

    public JdbcScheduleRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(Schedule schedule) {
        if (schedule == null) return;
        String days = schedule.getActiveDays().stream()
                .map(DayOfWeek::name)
                .collect(Collectors.joining(","));
        jdbc.executeUpdate("""
                INSERT INTO schedules (id, name, active_days, start_time, end_time, enabled)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    name = excluded.name,
                    active_days = excluded.active_days,
                    start_time = excluded.start_time,
                    end_time = excluded.end_time,
                    enabled = excluded.enabled
                """, ps -> {
            ps.setString(1, schedule.getId());
            ps.setString(2, schedule.getName());
            ps.setString(3, days);
            ps.setString(4, schedule.getStartTime().toString());
            ps.setString(5, schedule.getEndTime().toString());
            ps.setInt(6, schedule.isEnabled() ? 1 : 0);
        });
    }

    @Override
    public Optional<Schedule> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM schedules WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public List<Schedule> findAll() {
        return jdbc.queryList("SELECT * FROM schedules ORDER BY name", null, this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM schedules WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private Schedule mapRow(ResultSet rs) throws SQLException {
        Set<DayOfWeek> days = Arrays.stream(rs.getString("active_days").split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(DayOfWeek::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
        return new Schedule(
                rs.getString("id"),
                rs.getString("name"),
                days,
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")),
                rs.getInt("enabled") != 0);
    }
}

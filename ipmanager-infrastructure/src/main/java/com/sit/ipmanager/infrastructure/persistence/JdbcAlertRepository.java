package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.alert.DeviceOfflineAlert;
import com.sit.ipmanager.core.alert.DuplicateIpAlert;
import com.sit.ipmanager.core.alert.UnknownDeviceAlert;
import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.AlertRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link AlertRepository}. */
public class JdbcAlertRepository implements AlertRepository {

    private final JdbcSupport jdbc;

    public JdbcAlertRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(Alert alert) {
        if (alert == null) return;
        String payload = encodePayload(alert);
        jdbc.executeUpdate("""
                INSERT INTO alerts (id, type, severity, message, timestamp, acknowledged, payload_json)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    acknowledged = excluded.acknowledged,
                    message = excluded.message,
                    payload_json = excluded.payload_json
                """, ps -> {
            ps.setString(1, alert.getId());
            ps.setString(2, alert.getType().name());
            ps.setString(3, alert.getSeverity().name());
            ps.setString(4, alert.getMessage());
            ps.setString(5, alert.getTimestamp().toString());
            ps.setInt(6, alert.isAcknowledged() ? 1 : 0);
            ps.setString(7, payload);
        });
    }

    @Override
    public Optional<Alert> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM alerts WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public List<Alert> findAll() {
        return jdbc.queryList("SELECT * FROM alerts ORDER BY timestamp DESC", null, this::mapRow);
    }

    @Override
    public List<Alert> findUnacknowledged() {
        return jdbc.queryList("SELECT * FROM alerts WHERE acknowledged = 0 ORDER BY timestamp DESC", null, this::mapRow);
    }

    @Override
    public boolean acknowledge(String alertId) {
        if (alertId == null) return false;
        return jdbc.executeUpdate("UPDATE alerts SET acknowledged = 1 WHERE id = ?",
                ps -> ps.setString(1, alertId)) > 0;
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM alerts WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private String encodePayload(Alert alert) {
        if (alert instanceof DuplicateIpAlert dup) {
            return dup.getIpAddress() + "|" + dup.getFirstMac() + "|" + dup.getSecondMac();
        }
        if (alert instanceof UnknownDeviceAlert unk) {
            return unk.getIpAddress() + "|" + unk.getMacAddress();
        }
        if (alert instanceof DeviceOfflineAlert off) {
            return off.getIpAddress().toString();
        }
        return "";
    }

    private Alert mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        AlertType type = AlertType.valueOf(rs.getString("type"));
        AlertSeverity severity = AlertSeverity.valueOf(rs.getString("severity"));
        String message = rs.getString("message");
        Instant ts = Instant.parse(rs.getString("timestamp"));
        boolean ack = rs.getInt("acknowledged") != 0;
        String payload = rs.getString("payload_json");
        String[] parts = payload != null && !payload.isBlank() ? payload.split("\\|") : new String[0];

        return switch (type) {
            case DUPLICATE_IP -> parts.length >= 3
                    ? new DuplicateIpAlert(id, IPAddress.parse(parts[0]), MacAddress.parse(parts[1]),
                    MacAddress.parse(parts[2]), message, ts, ack)
                    : new GenericAlert(id, type, severity, message, ts, ack);
            case UNKNOWN_DEVICE -> parts.length >= 2
                    ? new UnknownDeviceAlert(id, IPAddress.parse(parts[0]), MacAddress.parse(parts[1]),
                    message, ts, ack)
                    : new GenericAlert(id, type, severity, message, ts, ack);
            case DEVICE_OFFLINE -> parts.length >= 1
                    ? new DeviceOfflineAlert(id, IPAddress.parse(parts[0]), message, ts, ack)
                    : new GenericAlert(id, type, severity, message, ts, ack);
            default -> new GenericAlert(id, type, severity, message, ts, ack);
        };
    }

    private static final class GenericAlert extends Alert {
        GenericAlert(String id, AlertType type, AlertSeverity severity, String message, Instant timestamp, boolean ack) {
            super(id, type, severity, message, timestamp, ack);
        }
    }
}

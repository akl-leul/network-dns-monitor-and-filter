package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.alert.Alert;

/** Table row viewmodel for {@link Alert} entries. */
public record AlertRow(String id, String type, String severity, String message, String timestamp, boolean acknowledged) {
    public static AlertRow from(Alert alert) {
        return new AlertRow(
                alert.getId(),
                alert.getType().name(),
                alert.getSeverity().name(),
                alert.getMessage(),
                alert.getTimestamp().toString(),
                alert.isAcknowledged());
    }
}

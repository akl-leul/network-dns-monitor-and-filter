package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.alert.Alert;
import java.util.List;

/** Port for persisting and querying {@link Alert} records. */
public interface AlertRepository extends Repository<Alert, String> {
    List<Alert> findUnacknowledged();
    boolean acknowledge(String alertId);
}

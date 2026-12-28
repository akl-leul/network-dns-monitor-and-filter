
package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.alert.Alert;
import java.util.List;

/**
 * Defines the repository operations for storing, retrieving, and managing
 * {@link Alert} records.
 *
 * <p>Extends {@link Repository} to provide the standard operations for
 * working with alerts. It also provides methods for retrieving alerts that
 * have not been acknowledged and marking individual alerts as acknowledged.
 */
public interface AlertRepository extends Repository<Alert, String> {

    /**
     * Retrieves all alerts that have not yet been acknowledged.
     *
     * @return a list of unacknowledged alerts; the list may be empty if
     *         there are no unacknowledged alerts
     */
    List<Alert> findUnacknowledged();

    /**
     * Marks the alert with the specified identifier as acknowledged.
     *
     * @param alertId unique identifier of the alert to acknowledge
     * @return {@code true} if the alert was successfully acknowledged,
     *         or {@code false} otherwise
     */
    boolean acknowledge(String alertId);
}

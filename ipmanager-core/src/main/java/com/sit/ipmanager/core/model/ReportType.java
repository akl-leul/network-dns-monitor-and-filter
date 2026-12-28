
package com.sit.ipmanager.core.model;

/**
 * Defines the different categories of reports that the IP and DNS monitoring
 * system can generate and export.
 *
 * <p>Reporting services and export workflows use this enum to determine
 * which type of information should be collected and included in a report.
 * Each value represents a different dataset or summary of network activity,
 * ranging from device inventory information to complete audit records.
 */
public enum ReportType {

    /**
     * Represents a report containing information about network devices
     * and their IP address assignments.
     *
     * <p>This report can include tracked devices, registered devices,
     * and IP addresses currently allocated within the network.
     */
    INVENTORY,

    /**
     * Represents a report containing alerts detected by the monitoring system.
     *
     * <p>Examples include duplicate IP address assignments, devices that
     * are offline, and devices that are detected but not recognized by
     * the system.
     */
    ALERTS,

    /**
     * Represents a report containing DNS query activity and filtering results.
     *
     * <p>This report can include DNS queries collected through interception
     * or imported from external sources, together with the decisions made
     * by DNS filtering policies.
     */
    DNS_QUERIES,

    /**
     * Represents a report summarizing network usage statistics.
     *
     * <p>The summary can include bandwidth consumption and usage grouped
     * by applications or traffic categories.
     */
    USAGE_SUMMARY,

    /**
     * Represents a comprehensive report combining multiple types of
     * network monitoring and audit information.
     *
     * <p>This report brings together device inventory, monitoring alerts,
     * DNS activity, and audit records to provide a broader view of
     * network operations.
     */
    FULL_AUDIT
}

package com.sit.ipmanager.core.model;

/**
 * Categories of reports that can be generated and exported by the system.
 *
 * <p>Used by reporting services and UI export workflows to choose which dataset
 * or audit summary to compile.
 */
public enum ReportType {

    /** Snapshot of tracked, registered, or allocated network devices and IP assignments. */
    INVENTORY,

    /** Monitoring alerts such as duplicate IPs, offline hosts, or unknown devices. */
    ALERTS,

    /** Intercepted or imported DNS query logs and filtering decisions. */
    DNS_QUERIES,

    /** Aggregated bandwidth, application, or category usage statistics. */
    USAGE_SUMMARY,

    /** Comprehensive export combining inventory, alerts, DNS activity, and audit records. */
    FULL_AUDIT
}

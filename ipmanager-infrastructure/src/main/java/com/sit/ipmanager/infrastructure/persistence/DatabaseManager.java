package com.sit.ipmanager.infrastructure.persistence;

import java.nio.file.Path;
import java.util.Objects;

/** Central SQLite database initializer and repository factory. */
public class DatabaseManager {

    private final String jdbcUrl;

    public DatabaseManager(Path dbFile) {
        Objects.requireNonNull(dbFile, "dbFile must not be null");
        this.jdbcUrl = "jdbc:sqlite:" + dbFile.toAbsolutePath();
    }

    public DatabaseManager(String jdbcUrl) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "jdbcUrl must not be null");
    }

    public void initialize() {
        new MigrationRunner(jdbcUrl).migrate();
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public JdbcDeviceRepository devices() { return new JdbcDeviceRepository(jdbcUrl); }
    public JdbcInventoryRepository inventory() { return new JdbcInventoryRepository(jdbcUrl); }
    public JdbcDeviceGroupRepository deviceGroups() { return new JdbcDeviceGroupRepository(jdbcUrl); }
    public JdbcIpPoolRepository ipPools() { return new JdbcIpPoolRepository(jdbcUrl); }
    public JdbcIpAllocationRepository ipAllocations() { return new JdbcIpAllocationRepository(jdbcUrl); }
    public JdbcBlockRuleRepository blockRules() { return new JdbcBlockRuleRepository(jdbcUrl); }
    public JdbcScheduleRepository schedules() { return new JdbcScheduleRepository(jdbcUrl); }
    public JdbcDomainPolicyRepository domainPolicies() { return new JdbcDomainPolicyRepository(jdbcUrl); }
    public JdbcDnsQueryRepository dnsQueries() { return new JdbcDnsQueryRepository(jdbcUrl); }
    public JdbcDnsLogRepository dnsLogs() { return new JdbcDnsLogRepository(jdbcUrl); }
    public JdbcAlertRepository alerts() { return new JdbcAlertRepository(jdbcUrl); }
    public JdbcScanRepository scans() { return new JdbcScanRepository(jdbcUrl); }
    public JdbcScanResultRepository scanResults() { return new JdbcScanResultRepository(jdbcUrl); }
    public JdbcAdminUserRepository adminUsers() { return new JdbcAdminUserRepository(jdbcUrl); }
    public JdbcConsentRepository consents() { return new JdbcConsentRepository(jdbcUrl); }
    public JdbcAuditLogRepository auditLogs() { return new JdbcAuditLogRepository(jdbcUrl); }
    public JdbcAppCatalogRepository appCatalog() { return new JdbcAppCatalogRepository(jdbcUrl); }
    public JdbcSiteNameRepository siteNames() { return new JdbcSiteNameRepository(jdbcUrl); }
    public JdbcSettingsRepository settings() { return new JdbcSettingsRepository(jdbcUrl); }
}

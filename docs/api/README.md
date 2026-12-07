# Core Ports & Service API

The application follows a hexagonal (ports-and-adapters) architecture:

- **Domain & Ports (`ipmanager-core`)**:
  - Persistence ports: `DeviceRepository`, `InventoryRepository`, `BlockRuleRepository`, `AlertRepository`, `IpPoolRepository`, `IpAllocationRepository`, `ScanRepository`, `ScanResultRepository`, `DnsQueryRepository`, `DnsLogRepository`, `ScheduleRepository`, `SettingsRepository`, `AdminUserRepository`, `ConsentRepository`, `AuditLogRepository`, `AppCatalogRepository`, `SiteNameRepository`.
  - Discovery & filtering ports: `DiscoveryStrategy`, `Detector`, `ScanListener`, `LogParser`, `Exportable`.
- **Application Services (`ipmanager-application`)**:
  - `InventoryService`, `IpPoolService`, `ScanService`, `MonitoringService`, `FilterEngine`, `RuleService`, `QueryLogService`, `UsageLogService`, `ReportService`, `AdminAuthService`, `ConsentService`, `AuditService`.
- **Infrastructure (`ipmanager-infrastructure`)**:
  - JDBC SQLite repositories (`Jdbc*Repository`), `MigrationRunner`, `DnsFilterServer`, `BlockPageServer`, `LiveArpDiscoveryStrategy`, `PingArpDiscoveryStrategy`, `CsvLogParser`, `DnsmasqLogParser`, `SquidLogParser`, `CsvReport`, `PdfReport`.

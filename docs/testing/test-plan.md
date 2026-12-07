# Test Plan

## 1. Unit Tests
- `ipmanager-core`: Value object parsing/validation (`IPAddressTest`, `MacAddressTest`, `SubnetTest`, `CidrUtilsTest`, `ValidatorsTest`, `AlertTest`, `DeviceTest`, `ScanTest`, `RegisteredDeviceTest`).
- `ipmanager-application`: Engine & service tests (`FilterEngineTest`, `RuleServiceTest`, `BlockResponsePolicyTest`, `ScheduleEvaluatorTest`, `InventoryServiceTest`, `IpPoolServiceTest`, `CategoryClassifierTest`, `AppResolverTest`, `SiteNameResolverTest`, `UsageLogServiceTest`, `AdminAuthServiceTest`, `ConsentServiceTest`, `MonitoringServiceTest`, `ReportServiceTest`).

## 2. Integration Tests
- `ipmanager-infrastructure`: SQLite migrations & JDBC CRUD (`MigrationRunnerTest`, `SchemaCreationSmokeTest`, `Jdbc*RepositoryTest`), UDP DNS server (`DnsFilterServerIntegrationTest`), HTTP block page (`BlockPageServerTest`), log parsers (`CsvLogParserTest`, `DnsmasqLogParserTest`, `SquidLogParserTest`), and report exporters (`CsvReportTest`, `PdfReportTest`).
- `ipmanager-ui`: FXML resource integrity (`ScreenTest`) and module wiring (`ArchitectureDependencyTest`).

## 3. Execution
```bash
gradle test
```

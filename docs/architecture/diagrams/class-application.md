# Application Services Class Diagram

```mermaid
classDiagram
    class FilterEngine
    class RuleService
    class InventoryService
    class ScanService
    class MonitoringService
    class UsageLogService
    class ReportService
    RuleService --> FilterEngine
    MonitoringService --> ScanService
    MonitoringService --> InventoryService
```

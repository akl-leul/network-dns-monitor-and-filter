# Infrastructure Class Diagram

```mermaid
classDiagram
    class DnsFilterServer
    class BlockPageServer
    class MigrationRunner
    class JdbcDeviceRepository
    class LiveArpDiscoveryStrategy
    class CsvLogParser
    JdbcDeviceRepository ..|> DeviceRepository
    LiveArpDiscoveryStrategy ..|> DiscoveryStrategy
    CsvLogParser ..|> LogParser
```

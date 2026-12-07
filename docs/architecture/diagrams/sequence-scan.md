# Subnet Scan Sequence Diagram

```mermaid
sequenceDiagram
    Admin->>ScanService: executeScan(subnet)
    ScanService->>DiscoveryStrategy: discover(subnet)
    DiscoveryStrategy-->>ScanService: List of DiscoveredHost
    ScanService-->>Admin: Scan Results
```

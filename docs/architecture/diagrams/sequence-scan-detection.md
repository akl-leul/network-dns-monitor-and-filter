# Scan & Detection Sequence Diagram

```mermaid
sequenceDiagram
    MonitoringService->>ScanService: executeScan(subnet)
    ScanService->>DiscoveryStrategy: discover(subnet)
    DiscoveryStrategy-->>ScanService: DiscoveredHosts
    MonitoringService->>Detector: detect(devices)
    Detector-->>MonitoringService: Alerts
```

# Log Import Sequence Diagram

```mermaid
sequenceDiagram
    Admin->>LogParser: parse(filePath)
    LogParser-->>Admin: List of DnsLogEntry
    Admin->>DnsLogRepository: saveAll(entries)
```

# Design Report

## Key Design Decisions
- **Unsigned 32-bit `long` IPv4 Representation**: Avoids repeated string parsing and enables $O(1)$ bitwise subnet containment.
- **Longest-Suffix Domain Matching**: Evaluates `sub.example.com` -> `example.com` -> `com` in $O(k)$ labels using `ConcurrentHashMap` for lock-free DNS lookups.
- **Polymorphic Alerts in SQLite**: `JdbcAlertRepository` stores common alert columns alongside a typed `payload_json` column to reconstruct `DuplicateIpAlert`, `UnknownDeviceAlert`, and `DeviceOfflineAlert`.
- **Pure-Java PDF Export**: `PdfReport` generates valid PDF 1.4 documents without heavy external PDF dependencies.

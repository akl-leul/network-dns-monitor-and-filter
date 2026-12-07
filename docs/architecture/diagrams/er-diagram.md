# Entity-Relationship Diagram

```mermaid
erDiagram
    devices ||--o{ ip_allocations : "assigned"
    device_groups ||--o{ device_group_members : "contains"
    scans ||--o{ scan_results : "produces"
    block_rules }o--|| schedules : "optional"
```

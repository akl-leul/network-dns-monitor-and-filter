# IP Allocation State Diagram

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE
    AVAILABLE --> ALLOCATED : allocate()
    AVAILABLE --> RESERVED : reserve()
    ALLOCATED --> AVAILABLE : release()
    RESERVED --> AVAILABLE : release()
```

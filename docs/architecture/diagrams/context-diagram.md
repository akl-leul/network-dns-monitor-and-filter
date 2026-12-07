# System Context Diagram

```mermaid
flowchart TB
    Admin["Lab Administrator"] --> App["Network IP Monitor & DNS Filter"]
    Clients["Lab Client PCs"] -->|DNS Queries UDP 53| App
    App -->|Forward Allowed Queries| Upstream["Upstream DNS (8.8.8.8)"]
    App -->|ICMP/ARP Discovery| LAN["Local Subnet"]
```

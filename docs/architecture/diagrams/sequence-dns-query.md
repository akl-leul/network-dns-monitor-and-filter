# DNS Query Sequence Diagram

```mermaid
sequenceDiagram
    Client->>DnsFilterServer: UDP DNS Query
    DnsFilterServer->>FilterEngine: evaluate(domain)
    alt Blocked
        DnsFilterServer-->>Client: Sinkhole IP / NXDOMAIN
    else Allowed
        DnsFilterServer->>UpstreamResolver: Forward Query
        UpstreamResolver-->>Client: DNS Answer
    end
```

# Software Requirements Specification (SRS)

## 1. Purpose
Provide school computer labs and small office administrators with a lightweight desktop tool to track IPv4 host allocations, detect network anomalies, and enforce DNS-level domain filtering.

## 2. Functional Requirements
- **FR-1 Subnet & IP Pool Management**: Define CIDR subnets, reserve static IPs, and track allocations.
- **FR-2 Host Discovery**: Discover active hosts via OS ARP tables and ICMP ping sweeps.
- **FR-3 Anomaly Alerting**: Detect duplicate IP conflicts, unknown/unauthorized MACs, and offline hosts.
- **FR-4 DNS Filtering**: Intercept UDP DNS queries, evaluate allow/block rules with longest-suffix matching, and return sinkhole/NXDOMAIN or forward upstream.
- **FR-5 Usage Analytics & Log Import**: Classify domains into categories, import CSV/dnsmasq/Squid logs, and summarize usage.
- **FR-6 Persistence & Reporting**: Persist state in SQLite and export structured CSV/PDF reports.

## 3. Non-Functional Requirements
- **NFR-1**: Java 21 LTS compatibility across Windows and Linux.
- **NFR-2**: Lock-free, thread-safe DNS query evaluation (`ConcurrentHashMap`).
- **NFR-3**: No raw packet inspection or TLS interception; DNS-level enforcement only.

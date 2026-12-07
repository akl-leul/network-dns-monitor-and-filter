# ADR 0002: Ping and ARP Host Discovery

## Status
Accepted

## Decision
Use OS `ping` sweeps combined with `arp -a` / `ip neigh` table parsing via `DiscoveryStrategy` instead of raw libpcap/NPF packet capture so the tool runs without native driver installation.

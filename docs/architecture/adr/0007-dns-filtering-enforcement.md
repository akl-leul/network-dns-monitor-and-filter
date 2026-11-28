# ADR 0007: DNS Filtering Enforcement Architecture

## Status
Accepted

## Context
Network clients perform DNS lookups for internet resources. An administrative policy requires blocking known malicious, distracting, or unauthorized domains without installing software on client endpoints.

## Decision
We implement a DNS-level filtering mechanism:
1. `FilterEngine` evaluates incoming domain queries against `BlockRule` entries using longest-suffix matching.
2. Allow rules take precedence over block rules when specificity matches.
3. Blocked queries return the IP address of an internal block notification page or NXDOMAIN depending on configuration.

## Consequences
- Fast evaluation in memory using prefix/suffix label trees.
- No client-side software installation required.
- Full audit log of allowed and blocked queries.

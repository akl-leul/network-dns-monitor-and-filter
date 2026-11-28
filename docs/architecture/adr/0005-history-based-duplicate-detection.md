# ADR 0005: History-Based Duplicate IP Detection

## Status
Accepted

## Context
When scanning local subnets, multiple MAC addresses may be observed responding to or claiming the same IPv4 address over time. This causes routing conflicts and security vulnerabilities (e.g. ARP spoofing or static misconfigurations).

## Decision
We maintain a scan history of `(IPAddress, MacAddress, Timestamp)` mappings.
When a new scan finds an IP address associated with a MAC address distinct from the previously recorded active host within a configurable time window, a `DuplicateIpAlert` is triggered with `AlertSeverity.CRITICAL`.

## Consequences
- Immediate visibility into IP address collisions across managed subnets.
- Minimal runtime overhead as detection runs against the cached host scan history.

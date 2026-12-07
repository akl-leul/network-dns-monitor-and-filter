# ADR 0004: No Raw Traffic or TLS Interception

## Status
Accepted

## Decision
Enforce web access policies strictly at the DNS layer (`DnsFilterServer`) and optional HTTP block-page redirection (`BlockPageServer`), avoiding HTTPS MITM certificates or deep packet inspection.

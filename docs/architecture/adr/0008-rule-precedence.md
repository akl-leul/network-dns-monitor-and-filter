# ADR 0008: DNS Rule Precedence

## Status
Accepted

## Decision
Evaluate DNS queries by walking domain labels from most-specific (`sub.example.com`) to least-specific (`example.com`, `com`). `ALLOW` rules at the most specific matching level override broader `BLOCK` rules.

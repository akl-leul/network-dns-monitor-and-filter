# ADR 0001: Multi-Module Gradle Architecture

## Status
Accepted

## Decision
Split the codebase into `ipmanager-core`, `ipmanager-application`, `ipmanager-infrastructure`, and `ipmanager-ui` to isolate pure domain logic from JDBC, OS commands, sockets, and JavaFX.

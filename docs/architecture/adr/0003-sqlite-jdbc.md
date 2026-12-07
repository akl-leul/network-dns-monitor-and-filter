# ADR 0003: SQLite with JDBC Persistence

## Status
Accepted

## Decision
Use embedded SQLite via `org.xerial:sqlite-jdbc` and plain JDBC repositories (`Jdbc*Repository`) with embedded SQL migrations (`MigrationRunner`) to keep deployment zero-config for school labs.

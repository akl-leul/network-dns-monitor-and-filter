# Network DNS Monitor and Filter

A Java tool for managing IP addresses on a small network and filtering DNS
queries by domain.

## Modules

| Module | Purpose |
| --- | --- |
| `ipmanager-core` | Domain model (IP and MAC addresses) and shared utilities |
| `ipmanager-application` | Services such as the DNS filter engine |
| `ipmanager-infrastructure` | Persistence, discovery and the DNS server (planned) |
| `ipmanager-ui` | JavaFX desktop UI (planned) |

## Build

Requires JDK 21 or newer and Gradle 9.

```
gradle build
```

See [docs/operations/build-and-run.md](docs/operations/build-and-run.md) for details
and [docs/operations/dns-filter-setup.md](docs/operations/dns-filter-setup.md) for
how the filter decides what to block.


group 3, Nuclear engineering Dept
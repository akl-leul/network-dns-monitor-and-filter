# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- MIT `LICENSE`, `CONTRIBUTING.md`, `SECURITY.md`, `CODE_OF_CONDUCT.md` and this changelog.

### Changed
- Rewrote `README.md`: quick start, system requirements, full CLI and configuration reference,
  architecture and threading model, security considerations, known limitations,
  troubleshooting, packaging checklist and roadmap.

## [0.1.0] - 2026-12-07

First functional release.

### Added
- **Interactive CLI (`ndmf`)** — two-column live TUI with a connected-devices table, a
  live DNS & app feed refreshed every 2 s (scrolling and filtering), numbered
  interface and device selection, and `ndmf` / `ndmf.bat` launchers.
- **Three-layer enforcement for Windows Mobile Hotspot and LAN:**
  - Npcap/Pcap4J port-53 capture with forged sinkhole `A` and `NXDOMAIN`
    (`AAAA`/`HTTPS`) replies.
  - `/32` loopback blackhole routes and bidirectional Windows Defender Firewall rules for
    blocked domains' IPs, including IPs observed in live DNS answers.
  - TCP `RST+ACK` injection for blocked destinations and cut-off clients.
- **Application catalog** of 2,039 apps / 2,297 domain patterns in 18 categories, with
  `apps`, `block-app` and `allow-app` commands.
- `cutoff` / `restore` per-device internet cut-off.
- `block-msg` to customise the HTTP block page message.
- `device`, `devices [N]`, `subnet [N]`, `interfaces`, `stats`, `alerts`, `status`, `report`,
  `import-logs`, `log-add`, `ignore`/`unignore`, `websites`, `systems` commands.
- CLI `login`, `logout`, `whoami` and `create-admin`, backed by SQLite.
- SQLite persistence of rules and DNS queries in CLI mode; restoration on start-up.
- **JavaFX 21 desktop UI** with 14 FXML screens.
- SQLite schema (21 tables), migration runner and JDBC repositories.
- Admin authentication (PBKDF2-HMAC-SHA256), consent records, audit log, retention service.
- Log parsers for CSV, dnsmasq and Squid; CSV (RFC 4180) and PDF 1.4 report exporters.
- RFC 1035 DNS packet codec, UDP DNS filter server, upstream resolver, TTL-aware DNS cache,
  caching forwarder and per-client rate limiter.
- Embedded HTTP block-page server.
- Live ARP + virtual-thread ping discovery, ping/ARP parsers, OUI vendor lookup,
  hostname resolution, hotspot-first interface selection.
- Duplicate-IP, unknown-device and availability (offline) detectors; monitoring
  service with listeners; background scan scheduler.
- Rule service with suffix matching and specificity-based precedence;
  sinkhole/NXDOMAIN block response policy; schedule evaluator; device groups.
- IP pool allocation and inventory services.
- Core domain model: `IPAddress`, `MacAddress`, `Subnet`, `Device`, `BlockRule`, `DnsQuery`,
  alerts, validators and CIDR utilities.
- GitHub Actions CI (JDK 21 build, tests and smoke run), issue and PR templates.
- Documentation: SRS, 8 ADRs, architecture diagrams, design report, test plan, user manual.
- 72 JUnit 5 tests across all modules.

### Changed
- Gradle wrapper upgraded to 9.4.1 (supports running on JDK 27).
- Interface detection prefers hotspot and physical adapters over virtual switches.

### Fixed
- Blocked subdomains are now blocked in both directions by the Windows Firewall.
- Gradle module cycle between `ipmanager-infrastructure` and `ipmanager-application`.
- CLI layout issues: prompt overlap, pane height, header offset and help-text wrapping.

### Security
- Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes with constant-time verification.
- Block-page placeholders are HTML-escaped.

[Unreleased]: https://github.com/akl-leul/network-dns-monitor-and-filter/compare/d915266...HEAD
[0.1.0]: https://github.com/akl-leul/network-dns-monitor-and-filter/commits/d915266

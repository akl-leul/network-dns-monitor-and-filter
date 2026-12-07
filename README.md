# Network IP Monitor & DNS Filtering System (`ndmf`)

A lightweight, multi-module Java 21 network visibility, anomaly detection, and DNS-level web/application filtering system designed for **school computer laboratories** and **small office networks**. It operates from an administrative Windows or Linux workstation without requiring expensive enterprise firewalls or endpoint client software.

---

## Key Capabilities

- **Live Subnet & Hotspot Discovery**
  - Automatic detection of active IPv4 interfaces, prioritizing Windows Mobile Hotspot (`192.168.137.0/24`) and physical Wi-Fi/Ethernet adapters over virtual switches (`Hyper-V`, `WSL`).
  - Concurrent ARP table parsing + virtual-thread ICMP reachability sweeps (`LiveArpDiscoveryStrategy`, `PingArpDiscoveryStrategy`).
  - Dynamic network switching via `interfaces` and `subnet [N]` / `subnet <cidr>`.

- **Real-Time DNS Capture & App/Website Filtering**
  - **Packet-Level Port-53 Capture (`PacketCaptureDnsSniffer`)**: Uses Npcap/Pcap4J to capture live UDP port `53` queries on the hotspot or LAN adapter—even when Windows `SharedAccess` (ICS) holds port `53`.
  - **DNS Sinkhole + IPv6/HTTPS `NXDOMAIN` Injection**: Injects forged DNS sinkhole replies for `A` queries and `NXDOMAIN` for `AAAA`/`HTTPS` queries on blocked domains.
  - **Windows Firewall IP & Device Cut-Off (`WindowsFirewallBlocker`)**: Enforces domain IP blocks (`block <domain|app>`) and per-device internet isolation (`cutoff [N]`, `restore [N]`) via Windows Defender Firewall.
  - **Custom HTTP Block Page (`BlockPageServer`)**: Serves a customizable HTML block notice (default: `"SIT doesn't allow you to access this website/app"`) configurable live via `block-msg <text>`.

- **Interactive Two-Column `ndmf` CLI & JavaFX 21 Desktop UI**
  - **Two-Column Live TUI**: Full-width `CONNECTED DEVICES` table above a live-refreshing `LIVE DNS & APP FEED` (`Time | IP | Device | MAC | Content | App | Status`) and an `INTERACTIVE CONTROL` panel with scrolling (`up`, `down`, `top`).
  - **JavaFX Desktop App (`ipmanager-ui`)**: Dashboard, Devices, Inventory, IP Pool, Filter Rules, Live DNS Feed, Alerts, Usage Analytics, History, Reports, and Settings.

- **Anomaly Detection, Persistence & Reporting**
  - **Detectors**: `DuplicateIpDetector` (IP collision across different MACs), `UnknownDeviceDetector` (unauthorized MACs), and `AvailabilityDetector` (offline hosts).
  - **SQLite Persistence**: Embedded SQLite schema (`V1__init.sql`, `MigrationRunner`) persisting admin users, block rules, DNS query history, devices, scans, alerts, and audit logs.
  - **Exports & Log Import**: RFC-4180 CSV and pure-Java PDF 1.4 report exporters (`CsvReport`, `PdfReport`) plus `csv`, `dnsmasq`, and `squid` log importers.

---

## Architecture

The project follows a clean **hexagonal (ports-and-adapters)** multi-module Gradle architecture:

```mermaid
flowchart LR
    UI["ipmanager-ui (JavaFX 21)"] --> App["ipmanager-application (Services & ndmf CLI)"]
    Infra["ipmanager-infrastructure (SQLite, Npcap, DNS/HTTP, Parsers)"] --> Core["ipmanager-core (Domain & Ports)"]
    App --> Core
    App --> Infra
```

| Module | Responsibility |
| :--- | :--- |
| `ipmanager-core` | Pure Java 21 domain models (`IPAddress`, `MacAddress`, `Subnet`, `Device`, `BlockRule`, `Alert` hierarchy), CIDR/validation utilities, and repository/parser/export ports. |
| `ipmanager-application` | Filtering engine (`FilterEngine`), rule/usage/inventory/monitoring/auth services, and the two-column `ndmf` interactive CLI (`NetworkMonitorApplication`). |
| `ipmanager-infrastructure` | SQLite JDBC repositories (`Jdbc*Repository`), `MigrationRunner`, `DnsFilterServer`, `PacketCaptureDnsSniffer`, `BlockPageServer`, `WindowsFirewallBlocker`, OS discovery, log parsers, and CSV/PDF exporters. |
| `ipmanager-ui` | JavaFX 21 desktop application (`MainApp`, `AppBootstrap`, FXML views, controllers, and viewmodels). |

---

## Prerequisites

- **JDK 21 or newer** (tested with JDK 21 and JDK 27; Gradle wrapper `9.4.1` is included).
- **Npcap** (Windows only, for live port-53 capture on Mobile Hotspot): install from [npcap.com](https://npcap.com/#download) with **"Install Npcap in WinPcap API-compatible Mode"** checked.
- **Administrator PowerShell** (Windows): required for binding HTTP port `80` (`BlockPageServer`) and applying Windows Defender Firewall rules (`block`, `cutoff`).

---

## Quick Start

### 1. Build & Run All Tests
```powershell
.\gradlew.bat build --no-daemon
```
*(If your system `JAVA_HOME` defaults to JDK 17, set `$env:JAVA_HOME = "C:\Program Files\Java\jdk-27"` or your JDK 21+ path first.)*

### 2. Launch the Interactive `ndmf` CLI (Recommended)
Run PowerShell **as Administrator** in the repository root:
```powershell
.\ndmf
```
Default seeded admin credentials for `login`: `admin` / `admin123` (stored PBKDF2-hashed in `ipmanager.db`).

### 3. Launch the JavaFX Desktop UI
```powershell
.\gradlew.bat :ipmanager-ui:run
```

---

## `ndmf` CLI Command Reference

| Command | Description |
| :--- | :--- |
| `interfaces` | List numbered active IPv4 network interfaces |
| `subnet [N]` / `subnet <cidr>` | Switch active scan subnet and live Npcap capture adapter |
| `scan` | Run an immediate subnet discovery & anomaly detection cycle |
| `devices` / `devices [N]` | List numbered devices or select & inspect device `#N` |
| `device <ip\|N>` | Show detailed traffic summary & recent queries for one device |
| `cutoff <N\|ip>` / `restore <N\|ip>` | Block or restore all internet traffic for a specific device |
| `block <domain\|app>` | Block a domain or app (DNS sinkhole + `AAAA` NXDOMAIN + Firewall) |
| `allow <domain>` / `unblock <domain>` | Allow a domain or remove its block rule & firewall rule |
| `block-app <app>` / `allow-app <app>` | Block or allow all domains belonging to a cataloged app |
| `block-msg <text>` | Customize the heading shown on the HTTP block page |
| `rules` / `apps` / `websites` / `systems` | View active rules, app catalog, site names, and ignored system domains |
| `ignore <d>` / `unignore <d>` | Manage ignored background system domains |
| `logs [n\|clear\|filter <term>]` | View, clear, or filter the live DNS & app feed |
| `up` / `down` / `top` / `scroll <N>` | Scroll through `LIVE DNS & APP FEED` |
| `log-add <ip> <domain>` | Record/evaluate a test DNS query into the live feed |
| `import-logs <csv\|dnsmasq\|squid> <path>` | Import external DNS or proxy log files |
| `stats` / `alerts` / `status` | View category statistics, raised anomaly alerts, and daemon metrics |
| `report [file.csv]` | Export a structured CSV network & DNS audit report |
| `login <u> <p>` / `logout` / `whoami` / `create-admin <u> <p>` | Manage and authenticate administrator accounts |
| `help` / `exit` / `quit` | Show command reference or stop all servers cleanly |

---

## Documentation

- [Documentation Index](docs/README.md)
- [Software Requirements Specification](docs/srs/SRS.md)
- [Architecture Overview](docs/architecture/architecture-overview.md) & [Diagrams](docs/architecture/diagrams/)
- [Test Plan](docs/testing/test-plan.md)
- [User Manual](docs/user-manual/user-manual.md)
- [Operations: Build, CI & Packaging](docs/operations/build-and-run.md)

---

**Group 4 — Software Engineering / Networking Project** (`akl-leul/network-dns-monitor-and-filter`)

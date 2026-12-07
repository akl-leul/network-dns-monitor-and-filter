# Network IP Monitor & DNS Filtering System (`ndmf`)

A lightweight, multi-module **Java 21** network visibility, anomaly detection, and DNS/firewall enforcement system built for **school computer laboratories** and **small office networks**. It runs directly from an administrative Windows or Linux workstation without expensive enterprise firewalls or endpoint client software.

---

## Table of Contents

1. [Overview & Key Features](#overview--key-features)
2. [Architecture & How It Works (Mermaid Diagrams)](#architecture--how-it-works)
3. [Project File Structure](#project-file-structure)
4. [Prerequisites & Environment Setup](#prerequisites--environment-setup)
5. [How to Run & Use (`ndmf` CLI & JavaFX UI)](#how-to-run--use)
6. [`ndmf` CLI Command Reference](#ndmf-cli-command-reference)
7. [Testing & CI](#testing--ci)
8. [Group 3 — Team Members & Roles](#group-3--team-members--roles)
9. [Documentation Index](#documentation-index)

---

## Overview & Key Features

![ndmf Live CLI Screenshot](docs/user-manual/screenshots/ndmf-cli-live.png)

- **Live Subnet & Mobile Hotspot Discovery**
  - Automatically detects active IPv4 interfaces, prioritizing Windows Mobile Hotspot (`192.168.137.0/24`) and physical Wi-Fi/Ethernet adapters over virtual switches (`Hyper-V`, `WSL`).
  - Sweeps subnets with native OS ARP parsing and virtual-thread ICMP pings (`LiveArpDiscoveryStrategy`, `PingArpDiscoveryStrategy`).
  - Switch monitored networks live with `interfaces` and `subnet [N]`.

- **Real-Time DNS Capture & App/Website Blocking**
  - **Packet-Level Port-53 Capture (`PacketCaptureDnsSniffer`)**: Uses Npcap/Pcap4J to capture live UDP port `53` queries on the hotspot or LAN adapter even while Windows `SharedAccess` (ICS) holds port `53`.
  - **DNS Sinkhole + IPv6/HTTPS `NXDOMAIN` Injection**: Injects forged DNS sinkhole replies for `A` queries and `NXDOMAIN` replies for `AAAA`/`HTTPS` queries on blocked domains.
  - **Windows Defender Firewall Enforcement (`WindowsFirewallBlocker`)**: Blocks resolved IPv4 addresses of filtered domains/apps (`block <domain|app>`) and isolates individual devices (`cutoff [N]`, `restore [N]`).
  - **Custom HTTP Block Page (`BlockPageServer`)**: Serves an HTML notice on port `80` customizable live via `block-msg <text>` (default: `"SIT doesn't allow you to access this website/app"`).

- **Two-Column Interactive `ndmf` CLI & JavaFX 21 Desktop UI**
  - **Split-Pane Live TUI (`InteractiveCliShell`)**: Full-width `CONNECTED DEVICES` table above a live-refreshing `LIVE DNS & APP FEED` (`Time | IP | Device | MAC | Content | App | Status`) with scrolling (`up`, `down`, `top`) and an `INTERACTIVE CONTROL` panel.
  - **JavaFX Desktop Application (`ipmanager-ui`)**: 14 FXML screens (`Dashboard`, `Devices`, `Inventory`, `IP Pool`, `Filter Rules`, `Live DNS Feed`, `Alerts`, `Usage Analytics`, `History`, `Reports`, `Settings`, `Login`, `Authorization`).

- **Anomaly Detection, SQLite Persistence & Reporting**
  - **Detectors**: `DuplicateIpDetector` (IP collisions), `UnknownDeviceDetector` (unauthorized MACs), and `AvailabilityDetector` (offline hosts).
  - **SQLite Persistence**: `MigrationRunner` (`V1__init.sql`) + 19 `Jdbc*Repository` classes persisting admin accounts, rules, DNS query logs, devices, scans, alerts, and audit trails in `ipmanager.db`.
  - **Reports & Log Import**: Exports RFC-4180 CSV (`CsvReport`) and pure-Java PDF 1.4 (`PdfReport`) reports; imports `csv`, `dnsmasq`, and `squid` logs.

---

## Architecture & How It Works

### 1. Multi-Module Hexagonal Architecture

```mermaid
flowchart LR
    UI["ipmanager-ui\n(JavaFX 21 Desktop App)"] --> App["ipmanager-application\n(Services, Detectors & ndmf CLI)"]
    Infra["ipmanager-infrastructure\n(SQLite, Npcap, DNS/HTTP, Firewall, Parsers)"] --> Core["ipmanager-core\n(Domain Models, Utils & Ports)"]
    App --> Core
    App --> Infra
```

### 2. Live Hotspot DNS Capture, Sinkhole & Firewall Blocking

```mermaid
sequenceDiagram
    participant Phone as Student Device (192.168.137.202)
    participant Npcap as PacketCaptureDnsSniffer (UDP 53)
    participant Engine as FilterEngine & QueryRecorder
    participant DB as SQLite (ipmanager.db)
    participant FW as WindowsFirewallBlocker
    participant Web as BlockPageServer (HTTP :80)

    Phone->>Npcap: DNS Query (A / AAAA / HTTPS)
    Npcap->>Engine: recordEvaluation(clientIp, domain)
    Engine->>DB: Save DnsQuery asynchronously
    alt Domain / App is ALLOWED
        Engine-->>Npcap: Forward (pass through)
    else Domain / App is BLOCKED
        Engine-->>Npcap: Sinkhole(192.168.137.1)
        Npcap-->>Phone: Forged DNS Sinkhole (A) / NXDOMAIN (AAAA/HTTPS)
        FW->>FW: Block domain real IPv4s via netsh advfirewall
        Phone->>Web: HTTP GET :80
        Web-->>Phone: Custom HTML Block Page ("SIT doesn't allow...")
    end
```

### 3. Subnet Discovery & Anomaly Detection Pipeline

```mermaid
flowchart TD
    Start["15s Background Scan / 'scan' command"] --> Ifaces["NetworkInterfaceInspector\n(Prioritize Hotspot / Physical LAN)"]
    Ifaces --> Arp["LiveArpDiscoveryStrategy\n(arp -a + Virtual-Thread Ping + Hostname)"]
    Arp --> Inv["InventoryService\n(Register / Update Device & Status)"]
    Inv --> Det1["DuplicateIpDetector\n(Same IP, Different MAC)"]
    Inv --> Det2["UnknownDeviceDetector\n(Unauthorized MAC)"]
    Inv --> Det3["AvailabilityDetector\n(Offline Threshold)"]
    Det1 & Det2 & Det3 --> Alerts["Accumulated Alerts ('alerts' command)"]
```

### 4. Core SQLite Persistence Schema

```mermaid
erDiagram
    devices ||--o{ ip_allocations : "assigned"
    device_groups ||--o{ device_group_members : "contains"
    scans ||--o{ scan_results : "produces"
    block_rules }o--|| schedules : "optional"
    admin_users ||--o{ audit_logs : "records"
```

---

## Project File Structure

```text
network-dns-monitor-and-filter/
├── build.gradle.kts                  # Root Gradle config (Java 21 target)
├── settings.gradle.kts               # Includes core, application, infrastructure, ui
├── gradlew / gradlew.bat             # Gradle 9.4.1 wrapper scripts
├── ndmf / ndmf.bat                   # One-command interactive CLI launcher
├── README.md                         # Project documentation
├── build-logic/                      # Shared Gradle Java conventions
├── config/checkstyle/                # Checkstyle rules and suppressions
├── gradle/
│   ├── libs.versions.toml            # Centralized dependency versions
│   └── wrapper/                      # Gradle wrapper JAR & properties
├── ipmanager-core/
│   └── src/main/java/com/sit/ipmanager/core/
│       ├── alert/                    # Alert, DuplicateIpAlert, UnknownDeviceAlert, DeviceOfflineAlert
│       ├── exception/                # DatabaseException, ImportException, InvalidAddressException, ScanException
│       ├── model/                    # IPAddress, MacAddress, Subnet, Device, BlockRule, DnsQuery, Scan, AdminUser, ...
│       ├── port/                     # Repository interfaces, DiscoveryStrategy, Detector, LogParser, Exportable
│       ├── report/                   # Report, ReportSection
│       └── util/                     # CidrUtils, Validators
├── ipmanager-application/
│   └── src/main/java/com/sit/ipmanager/application/
│       ├── NetworkMonitorApplication.java  # Main CLI & daemon bootstrap
│       ├── cli/                      # InteractiveCliShell, CliCommandProcessor, CliTableFormatter
│       ├── config/                   # AppConfig
│       ├── detection/                # DuplicateIpDetector, UnknownDeviceDetector, AvailabilityDetector
│       ├── filtering/                # FilterEngine, RuleService, QueryLogService, QueryRecorder, ScheduleEvaluator
│       ├── inventory/                # InventoryService, CsvImportResult
│       ├── monitoring/               # MonitoringService, MonitoringListener
│       ├── pool/                     # IpPoolService
│       ├── report/                   # ReportService
│       ├── scan/                     # ScanService, ScanContext
│       ├── security/                 # AdminAuthService, ConsentService, AuditService, PasswordHasher
│       └── usage/                    # AppResolver, CategoryClassifier, SiteNameResolver, IgnoreListService, UsageLogService
├── ipmanager-infrastructure/
│   └── src/main/
│       ├── java/com/sit/ipmanager/infrastructure/
│       │   ├── discovery/            # LiveArpDiscoveryStrategy, PingArpDiscoveryStrategy, ArpTableParser, NetworkInterfaceInspector
│       │   ├── dns/                  # DnsFilterServer, PacketCaptureDnsSniffer, DnsPacketCodec, DnsCache, UpstreamResolver
│       │   ├── logparser/            # CsvLogParser, DnsmasqLogParser, SquidLogParser
│       │   ├── persistence/          # DatabaseManager, MigrationRunner, 19 Jdbc*Repository classes
│       │   ├── report/               # CsvReport, PdfReport, ReportFactory
│       │   └── web/                  # BlockPageServer, WindowsFirewallBlocker
│       └── resources/
│           ├── data/                 # app_catalog.csv, domain_categories.csv, ignore_domains.csv, oui.csv, site_names.csv
│           ├── db/migration/         # V1__init.sql
│           └── web/                  # block-page.html
├── ipmanager-ui/
│   └── src/main/
│       ├── java/com/sit/ipmanager/ui/
│       │   ├── MainApp.java          # JavaFX entry point
│       │   ├── AppBootstrap.java     # Service & SQLite DI wiring
│       │   ├── controller/           # 14 JavaFX FXML controllers
│       │   ├── navigation/           # Screen, Navigator
│       │   └── viewmodel/            # 10 TableView row records
│       └── resources/                # 14 FXML layouts, theme.css, logback.xml
└── docs/                             # SRS, ADRs, Mermaid diagrams, Test Plan, User Manual, Progress Report
```

---

## Prerequisites & Environment Setup

1. **Java Development Kit (JDK 21+)**
   - Install JDK 21 or newer (verified on JDK 21 and JDK 27).
   - If your system `JAVA_HOME` defaults to an older JDK (e.g., JDK 17), `ndmf.bat` automatically selects JDK 27 if installed at `C:\Program Files\Java\jdk-27`, or you can set:
     ```powershell
     $env:JAVA_HOME = "C:\Program Files\Java\jdk-27"
     $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
     ```

2. **Npcap Driver (Windows — Required for Live Hotspot Port-53 Capture)**
   - Download and install Npcap from [https://npcap.com/#download](https://npcap.com/#download).
   - During installation, check **"Install Npcap in WinPcap API-compatible Mode"**.

3. **Windows Mobile Hotspot / Wi-Fi Setup**
   - Enable **Windows Mobile Hotspot** (creates adapter `192.168.137.1/24`) or connect your PC to the lab Wi-Fi router.
   - Open PowerShell **as Administrator** so `ndmf` can:
     - Open Npcap in promiscuous mode on port `53`
     - Bind `BlockPageServer` on HTTP port `80`
     - Apply Windows Defender Firewall rules (`block`, `cutoff`)

4. **Optional: Add `ndmf` to PATH**
   - Add the repository folder (e.g. `D:\network-dns-monitor-and-filter`) to your Windows `PATH` environment variable to launch `ndmf` from any directory.

---

## How to Run & Use

### Option 1: Interactive `ndmf` CLI (Recommended for Live Lab Control)

```powershell
# In an Administrator PowerShell inside the repository root:
.\ndmf
```

Typical workflow inside `ndmf>`:
1. **Sign in as Admin** (default seeded account: `admin` / `admin123`):
   ```text
   login admin admin123
   ```
2. **Select a Network / Interface:**
   - View active networks in the right pane under `Networks` (`[1]`, `[2]`, ...) or run `interfaces`.
   - Switch between Mobile Hotspot and Wi-Fi LAN:
     ```text
     subnet [4]
     ```
3. **Inspect Connected Devices:**
   - Look at `CONNECTED DEVICES` at the top, then inspect device `#1`:
     ```text
     devices [1]
     ```
4. **Monitor & Scroll Live Traffic:**
   - Watch the left `LIVE DNS & APP FEED` update every 2 seconds.
   - Scroll older/newer entries: `down`, `up`, `top`.
   - Filter the live feed: `logs filter instagram` or `logs filter blocked` or `logs filter all`.
5. **Block Apps/Websites & Customize Block Page:**
   ```text
   block-msg SIT doesn't allow you to access this website/app
   block instagram
   block youtube.com
   ```
6. **Cut Off or Restore a Specific Student Device:**
   ```text
   cutoff [1]
   restore [1]
   ```
7. **Export a Report:**
   ```text
   report reports/lab-audit.csv
   ```

### Option 2: JavaFX Desktop UI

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

## Testing & CI

Run the full build and JUnit 5 test suite across all 4 modules:

```powershell
.\gradlew.bat build --no-daemon
```

GitHub Actions CI (`.github/workflows/ci.yml`) automatically runs `gradle build --no-daemon` and `:ipmanager-application:run --no-daemon` on pushes and pull requests to `main`.

---

## Group 3 — Team Members & Roles

| Name | Student ID | Roles & Contributions |
| :--- | :--- | :--- |
| **Leul A. Kassahun** *(Owner)* | `SIT-ST-2029-00049` | Multi-module Gradle & wrapper setup, interactive `ndmf` CLI & two-column TUI, JavaFX UI (`ipmanager-ui`), Npcap/Firewall enforcement, CI/CD & documentation |
| **Geleta S. Jarso** | `SIT-ST-2029-00098` | Numeric `IPAddress` model, `InvalidAddressException`, `FilterDecision` & DNS rule precedence, core domain models & repository ports (`ipmanager-core`), DNS server & cache wiring |
| **Imran N. Abajebal** | `SIT-ST-2029-00102` | Core `Device` entity, `DuplicateIpAlert`, `Subnet` model, `InventoryService`, `NetworkInterfaceInspector`, SQLite schema (`V1__init.sql`), `MigrationRunner` & `Jdbc*Repository` persistence |
| **Mulisa T. Chali** | `SIT-ST-2029-00209` | `UnknownDeviceAlert`, `BlockRule`/`BlockMode`, `DnsQuery`, `IpPoolService`, `BlockPageServer`, log parsers (`Csv`/`Dnsmasq`/`Squid`), usage resolvers, and CSV/PDF reporting |
| **Siyam S. Buzuneh** | `SIT-ST-2029-00241` | `Validators`, `CidrUtils`, `MacAddress`, `LiveArpDiscoveryStrategy`, anomaly detectors (`DuplicateIpDetector`, `AvailabilityDetector`), `AdminAuthService`, `ConsentService`, and unit/integration test suites |

---

## Documentation Index

- [Documentation Home](docs/README.md)
- [Software Requirements Specification (SRS)](docs/srs/SRS.md)
- [Architecture Overview](docs/architecture/architecture-overview.md) & [Diagrams](docs/architecture/diagrams/)
- [Design Report](docs/design/design-report.md)
- [Test Plan](docs/testing/test-plan.md)
- [User Manual](docs/user-manual/user-manual.md)
- [Operations: Build, CI & Packaging](docs/operations/build-and-run.md)

# Network IP Monitor & DNS Filtering System (`ndmf`)

![Java](https://img.shields.io/badge/Java-21%2B-orange?style=flat-square&logo=openjdk)
![Gradle](https://img.shields.io/badge/Gradle-9.4.1-02303A?style=flat-square&logo=gradle)
![JavaFX](https://img.shields.io/badge/UI-JavaFX%2021-blue?style=flat-square)
![Database](https://img.shields.io/badge/Storage-SQLite%20JDBC-003B57?style=flat-square&logo=sqlite)
![Packet Capture](https://img.shields.io/badge/Packet%20Capture-Npcap%20%2F%20Pcap4J-green?style=flat-square)

**`ndmf` (Network IP Monitor & DNS Filtering System)** is a lightweight, multi-module **Java 21** network visibility, anomaly detection, and packet-level DNS/IP enforcement platform built for **school computer laboratories**, **Windows Mobile Hotspot gateways**, and **small office LANs**.

It operates directly from an administrative workstation—requiring **no dedicated hardware firewall** and **no client-side endpoint agents**—to discover connected devices, monitor live DNS & application traffic, detect IP/MAC anomalies, and actively enforce domain, application, and per-device access policies in real time.

---

## Table of Contents

1. [Live Interface Preview](#live-interface-preview)
2. [Key Capabilities](#key-capabilities)
3. [Architecture & Enforcement Pipeline](#architecture--enforcement-pipeline)
4. [Application Catalog (2,039+ Apps / 2,297+ Domains)](#application-catalog-2039-apps--2297-domains)
5. [Project Structure](#project-structure)
6. [Prerequisites & Installation](#prerequisites--installation)
7. [Quickstart & Operational Playbook](#quickstart--operational-playbook)
8. [`ndmf` CLI Command Reference](#ndmf-cli-command-reference)
9. [Building, Testing & CI](#building-testing--ci)
10. [Troubleshooting & Security Notes](#troubleshooting--security-notes)
11. [Group 3 — Team Members & Roles](#group-3--team-members--roles)
12. [Documentation Index](#documentation-index)

---

## Live Interface Preview

![ndmf Live CLI Screenshot](docs/user-manual/screenshots/ndmf-cli-live.png)

> *Two-column split-pane `ndmf` terminal console showing the live `CONNECTED DEVICES` inventory bar, scrolling `LIVE DNS & APP FEED` (`Time | IP | Device | MAC | Content | App | Status`), active network switcher, and `INTERACTIVE CONTROL` command prompt.*

---

## Key Capabilities

### 1. 3-Layer Mobile Hotspot & LAN Traffic Enforcement
Windows Mobile Hotspot (`SharedAccess` / ICS) NAT-forwards client packets directly through the host IPv4 routing table, bypassing standard host-level firewall rules. `ndmf` solves this with three coordinated enforcement layers:
- **Layer 1 — Packet-Level DNS Sinkhole & `NXDOMAIN` Injection (`PacketCaptureDnsSniffer`)**: Uses Npcap/Pcap4J in promiscuous mode (`udp port 53 or tcp`) to capture live DNS queries even when Windows ICS owns port `53`, injecting forged Sinkhole `A` responses (`192.168.137.1`) and `NXDOMAIN` responses for `AAAA`/`HTTPS` queries.
- **Layer 2 — Live DNS Answer Sniffing & Loopback Blackhole Routing (`DnsPacketCodec` + `WindowsFirewallBlocker`)**: Extracts resolved IPv4 `A` records from live DNS responses for blocked domains and installs `/32` host blackhole routes (`route add <ip> mask 255.255.255.255 127.0.0.1 metric 1 if 1`) alongside bidirectional Windows Defender Firewall rules (`dir=in` / `dir=out`), stopping ICS-forwarded TCP, HTTPS, and UDP/QUIC (port `443`) traffic.
- **Layer 3 — Active Npcap `TCP RST+ACK` Injection**: Inspects live TCP frames on the hotspot/LAN interface and immediately injects forged `TCP RST+ACK` packets toward any blocked destination IP or cut-off client IP (`cutoff`), terminating both new connections and pre-existing persistent HTTP/2 sockets instantly.
- **Customizable HTTP Block Page (`BlockPageServer`)**: Serves a clean HTML notice on port `80` with live-updatable admin messaging via `block-msg <text>` (default: `"SIT doesn't allow you to access this website/app"`).

### 2. Built-In 2,039+ Application & 2,297+ Domain Catalog
- Loaded automatically from `app_catalog.csv` into `AppResolver` and `CategoryClassifier`.
- Covers **18 traffic categories** including **266 AI platforms** (`ChatGPT`, `Claude`, `Google Gemini`, `Perplexity`, `Grok`, `DeepSeek`, `Cursor`, `Midjourney`, etc.), **107 Social Media apps** (`Instagram`, `TikTok`, `Facebook`, `Snapchat`, `X`, `Reddit`, etc.), Streaming, Gaming, Communication, Developer Tools, Cloud, Education, Finance, Shopping, Security, and more.
- Block or allow an entire multi-domain application in one command (`block-app instagram`, `block-app chatgpt`, `block-app google gemini`).

### 3. Live Subnet Discovery & Anomaly Detection
- **Smart Interface Prioritization (`NetworkInterfaceInspector`)**: Automatically detects and prioritizes Windows Mobile Hotspot (`192.168.137.0/24`) and physical Wi-Fi/Ethernet adapters over virtual switches (`Hyper-V`, `WSL`).
- **Fast Host Discovery (`LiveArpDiscoveryStrategy`)**: Combines OS ARP table inspection, virtual-thread ICMP sweeps, and reverse hostname lookups.
- **Automated Anomaly Detectors**:
  - `DuplicateIpDetector`: Flags multiple MAC addresses claiming the same IPv4 address.
  - `UnknownDeviceDetector`: Alerts when unauthorized MAC addresses join the monitored subnet.
  - `AvailabilityDetector`: Tracks device availability and offline transitions.

### 4. Dual Interfaces: Interactive `ndmf` CLI & JavaFX 21 Desktop UI
- **Interactive `ndmf` CLI (`InteractiveCliShell`)**: Full-width live device table, 2-second auto-refreshing `LIVE DNS & APP FEED` with scroll (`up`, `down`, `top`) and search (`logs filter <term>`), plus instant rule/device control.
- **JavaFX 21 Desktop Application (`ipmanager-ui`)**: 14 FXML views (`Dashboard`, `Devices`, `Inventory`, `IP Pool`, `Filter Rules`, `Live DNS Feed`, `Alerts`, `Usage Analytics`, `History`, `Reports`, `Settings`, `Login`, `Authorization`).

### 5. SQLite Persistence, Log Ingestion & Reporting
- **SQLite (`ipmanager.db`)**: Schema-versioned via `MigrationRunner` (`V1__init.sql`) with 19 `Jdbc*Repository` implementations storing admin accounts, rules, DNS queries, devices, scans, alerts, and audit logs.
- **Log Import & Reports**: Ingests external `csv`, `dnsmasq`, and `squid` logs; exports RFC-4180 CSV (`CsvReport`) and pure-Java PDF 1.4 (`PdfReport`) audit reports.

---

## Architecture & Enforcement Pipeline

### 1. Multi-Module Hexagonal Architecture

```mermaid
flowchart LR
    UI["ipmanager-ui\n(JavaFX 21 Desktop App)"] --> App["ipmanager-application\n(Services, Detectors, App Catalog & ndmf CLI)"]
    Infra["ipmanager-infrastructure\n(SQLite, Npcap/Pcap4J, DNS/HTTP, Blackhole/Firewall, Parsers)"] --> Core["ipmanager-core\n(Domain Models, Ports & Utilities)"]
    App --> Core
    App --> Infra
```

### 2. 3-Layer Hotspot Capture, Sinkhole & Active Blocking Flow

```mermaid
sequenceDiagram
    participant Phone as Client Device (192.168.137.x)
    participant Npcap as PacketCaptureDnsSniffer (Npcap)
    participant Engine as FilterEngine & QueryRecorder
    participant DB as SQLite (ipmanager.db)
    participant OS as WindowsFirewallBlocker (Route + netsh)
    participant Web as BlockPageServer (HTTP :80)

    Phone->>Npcap: DNS Query (A / AAAA / HTTPS)
    Npcap->>Engine: recordEvaluation(clientIp, domain)
    Engine->>DB: Persist DnsQuery asynchronously
    alt Domain / App is ALLOWED
        Engine-->>Npcap: Forward (pass through)
    else Domain / App is BLOCKED
        Engine-->>Npcap: Sinkhole(192.168.137.1) / NxDomain
        Npcap-->>Phone: Forged DNS Sinkhole (A) / NXDOMAIN (AAAA, HTTPS)
        Npcap->>OS: blockDomainAsync(domain) + extractAnswerIpv4s(resp)
        OS->>OS: Add /32 loopback blackhole route + netsh dir=in/out rules
        Phone->>Npcap: TCP SYN / Data to blocked IP
        Npcap-->>Phone: Forged TCP RST+ACK (instant socket teardown)
        Phone->>Web: HTTP GET :80
        Web-->>Phone: Custom HTML Block Page
    end
```

### 3. Subnet Discovery & Anomaly Detection Pipeline

```mermaid
flowchart TD
    Start["15s Background Cycle / 'scan' Command"] --> Ifaces["NetworkInterfaceInspector\n(Prioritize Mobile Hotspot / Physical LAN)"]
    Ifaces --> Arp["LiveArpDiscoveryStrategy\n(arp -a + Virtual-Thread Ping + Hostname)"]
    Arp --> Inv["InventoryService\n(Register / Update Device & Status)"]
    Inv --> Det1["DuplicateIpDetector\n(Same IP, Different MAC)"]
    Inv --> Det2["UnknownDeviceDetector\n(Unauthorized MAC)"]
    Inv --> Det3["AvailabilityDetector\n(Offline Threshold)"]
    Det1 & Det2 & Det3 --> Alerts["Raised Alerts ('alerts' command)"]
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

## Application Catalog (`2,039+` Apps / `2,297+` Domains)

`AppResolver` and `CategoryClassifier` load `data/app_catalog.csv` at startup, supporting instant category browsing (`apps`), keyword search (`apps ai`, `apps chatgpt`), and multi-domain blocking (`block-app <appName>`).

| `UsageCategory` | Distinct Apps | Domain Patterns | Examples |
| :--- | :---: | :---: | :--- |
| `AI` | 266 | 303 | ChatGPT, Claude, Google Gemini, Perplexity, Grok, DeepSeek, Cursor, Midjourney, Runway, ElevenLabs |
| `DEVELOPER` | 226 | 260 | GitHub, GitLab, Stack Overflow, Docker Hub, npm, PyPI, Maven Central, Postman, Sentry |
| `PRODUCTIVITY` | 171 | 192 | Google Workspace, Microsoft 365, Notion, Jira, Asana, Figma, Canva, Dropbox, Slack |
| `UTILITIES` | 171 | 180 | Speedtest, Google Translate, Cloudflare Speed, Wireshark, TeamViewer, AnyDesk |
| `SHOPPING` | 157 | 167 | Amazon, eBay, AliExpress, Temu, Shein, Etsy, Walmart, Shopify, Nike |
| `STREAMING` | 144 | 167 | YouTube, Netflix, Spotify, Twitch, Prime Video, Disney+, SoundCloud, Crunchyroll |
| `GAMING` | 125 | 154 | Steam, Epic Games, Roblox, Minecraft, Riot Games, PlayStation, Xbox, Chess.com |
| `EDUCATION` | 122 | 133 | Wikipedia, Khan Academy, Coursera, edX, Duolingo, arXiv, Google Scholar, Wolfram Alpha |
| `SOCIAL_MEDIA` | 107 | 132 | Instagram, Facebook, TikTok, Snapchat, X, Threads, Reddit, LinkedIn, Pinterest |
| `NEWS` | 96 | 96 | BBC, CNN, Reuters, NYTimes, Bloomberg, TechCrunch, Substack, Medium |
| `SECURITY` | 95 | 99 | 1Password, Bitwarden, NordVPN, Tailscale, VirusTotal, Shodan, Cloudflare WARP |
| `FINANCE` | 94 | 99 | PayPal, Stripe, Wise, Revolut, Coinbase, Binance, TradingView, Bloomberg |
| `CLOUD` | 72 | 95 | AWS, Google Cloud, Azure, Cloudflare, Vercel, Netlify, Supabase, DigitalOcean |
| `TRAVEL` | 72 | 74 | Google Maps, Uber, Bolt, Airbnb, Booking.com, Skyscanner, Flightradar24 |
| `COMMUNICATION` | 66 | 89 | WhatsApp, Discord, Telegram, Signal, Zoom, Microsoft Teams, Google Meet |
| `HEALTH` | 51 | 52 | Strava, MyFitnessPal, Garmin Connect, Fitbit, Headspace, WebMD |
| `OTHER` / `MALWARE` | 3 | 5 | Local mDNS (`mshome.net`), PTR (`in-addr.arpa`), test malware signatures |
| **Total** | **2,039** | **2,297** | **Full suffix-matching resolution across all subdomains & CDNs** |

---

## Project Structure

```text
network-dns-monitor-and-filter/
├── build.gradle.kts                  # Root Gradle config (Java 21 target)
├── settings.gradle.kts               # Multi-module declaration (core, application, infrastructure, ui)
├── gradlew / gradlew.bat             # Gradle 9.4.1 wrapper scripts
├── ndmf / ndmf.bat                   # One-command interactive CLI launcher (auto-selects JDK)
├── README.md                         # Project documentation
├── build-logic/                      # Shared Gradle Java conventions & Checkstyle
├── config/checkstyle/                # Checkstyle rules and suppressions
├── gradle/
│   ├── libs.versions.toml            # Centralized dependency version catalog
│   └── wrapper/                      # Gradle wrapper JAR & properties
├── ipmanager-core/
│   └── src/main/java/com/sit/ipmanager/core/
│       ├── alert/                    # Alert, DuplicateIpAlert, UnknownDeviceAlert, DeviceOfflineAlert
│       ├── exception/                # DatabaseException, ImportException, InvalidAddressException, ScanException
│       ├── model/                    # IPAddress, MacAddress, Subnet, Device, BlockRule, DnsQuery, UsageCategory, ...
│       ├── port/                     # Repository interfaces, DiscoveryStrategy, Detector, LogParser, Exportable
│       ├── report/                   # Report, ReportSection
│       └── util/                     # CidrUtils, Validators
├── ipmanager-application/
│   └── src/main/
│       ├── java/com/sit/ipmanager/application/
│       │   ├── NetworkMonitorApplication.java  # Main CLI & daemon bootstrap
│       │   ├── cli/                  # InteractiveCliShell, CliCommandProcessor, CliTableFormatter
│       │   ├── config/               # AppConfig
│       │   ├── detection/            # DuplicateIpDetector, UnknownDeviceDetector, AvailabilityDetector
│       │   ├── filtering/            # FilterEngine, RuleService, QueryLogService, QueryRecorder, ScheduleEvaluator
│       │   ├── inventory/            # InventoryService, CsvImportResult
│       │   ├── monitoring/           # MonitoringService, MonitoringListener
│       │   ├── pool/                 # IpPoolService
│       │   ├── report/               # ReportService
│       │   ├── scan/                 # ScanService, ScanContext
│       │   ├── security/             # AdminAuthService, ConsentService, AuditService, PasswordHasher
│       │   └── usage/                # AppResolver, CategoryClassifier, SiteNameResolver, IgnoreListService, UsageLogService
│       └── resources/data/
│           └── app_catalog.csv       # 2,039+ apps / 2,297+ domain patterns loaded at startup
├── ipmanager-infrastructure/
│   └── src/main/
│       ├── java/com/sit/ipmanager/infrastructure/
│       │   ├── discovery/            # LiveArpDiscoveryStrategy, PingArpDiscoveryStrategy, ArpTableParser, NetworkInterfaceInspector
│       │   ├── dns/                  # DnsFilterServer, PacketCaptureDnsSniffer, DnsPacketCodec, DnsCache, UpstreamResolver
│       │   ├── logparser/            # CsvLogParser, DnsmasqLogParser, SquidLogParser
│       │   ├── persistence/          # DatabaseManager, MigrationRunner, 19 Jdbc*Repository classes
│       │   ├── report/               # CsvReport, PdfReport, ReportFactory
│       │   └── web/                  # BlockPageServer, WindowsFirewallBlocker (blackhole routes + netsh)
│       └── resources/
│           ├── data/                 # app_catalog.csv, domain_categories.csv, ignore_domains.csv, oui.csv, site_names.csv
│           ├── db/migration/         # V1__init.sql
│           └── web/                  # block-page.html
├── ipmanager-ui/
│   └── src/main/
│       ├── java/com/sit/ipmanager/ui/
│       │   ├── MainApp.java          # JavaFX 21 entry point
│       │   ├── AppBootstrap.java     # Service & SQLite DI wiring
│       │   ├── controller/           # 14 JavaFX FXML controllers
│       │   ├── navigation/           # Screen, Navigator
│       │   └── viewmodel/            # 10 TableView row records
│       └── resources/                # 14 FXML layouts, theme.css, logback.xml
└── docs/                             # SRS, ADRs, Mermaid diagrams, Test Plan, User Manual, Progress Report
```

---

## Prerequisites & Installation

1. **Java Development Kit (JDK 21+)**
   - Install JDK 21 or newer (verified on JDK 21 and JDK 27).
   - If your system `JAVA_HOME` defaults to an older JDK (such as JDK 17), `ndmf.bat` automatically uses JDK 27 if installed at `C:\Program Files\Java\jdk-27`, or set it manually in PowerShell:
     ```powershell
     $env:JAVA_HOME = "C:\Program Files\Java\jdk-27"
     $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
     ```

2. **Npcap Driver (Windows — Required for Port-53 Capture & TCP RST Enforcement)**
   - Download and install Npcap from [https://npcap.com/#download](https://npcap.com/#download).
   - During setup, enable **"Install Npcap in WinPcap API-compatible Mode"**.

3. **Windows Mobile Hotspot or LAN Adapter + Administrator Privileges**
   - Enable **Windows Mobile Hotspot** (`192.168.137.1/24`) or connect your workstation to the lab router.
   - Always launch PowerShell **as Administrator** so `ndmf` can:
     - Open Npcap in promiscuous mode (`udp port 53 or tcp`)
     - Bind `BlockPageServer` on HTTP port `80`
     - Add `/32` loopback blackhole routes (`route add ... 127.0.0.1 if 1`) and Windows Defender Firewall rules (`netsh advfirewall`)

4. **Optional: Add `ndmf` to System `PATH`**
   - Add the repository root (e.g., `D:\network-dns-monitor-and-filter`) to your Windows `PATH` to launch `ndmf` from any directory.

---

## Quickstart & Operational Playbook

### Option 1: Interactive `ndmf` CLI (Recommended for Live Lab & Hotspot Control)

```powershell
# Run inside an Administrator PowerShell in the repository root:
.\ndmf
```

Typical admin session inside `ndmf>`:
```text
# 1. Authenticate (default seeded admin: admin / admin123)
login admin admin123

# 2. Check interfaces & switch to Mobile Hotspot (e.g., [4] 192.168.137.0/24)
interfaces
subnet [4]

# 3. Inspect connected client devices
devices [1]

# 4. Browse or search the 2,039+ app catalog
apps
apps ai
apps chatgpt

# 5. Customize block page & enforce app/domain blocks
block-msg SIT doesn't allow you to access this website/app
block-app instagram
block-app chatgpt
block tiktok.com

# 6. Monitor & scroll live DNS/app feed
logs filter blocked
down
up
top
logs filter all

# 7. Cut off or restore a specific client device
cutoff [1]
restore [1]

# 8. Export an audit report
report reports/lab-audit.csv
```

### Option 2: JavaFX 21 Desktop Application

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
| `device <ip\|N>` | Show detailed traffic summary & recent queries for a device |
| `cutoff <N\|ip>` / `restore <N\|ip>` | Block or restore all internet access for a specific device (`Firewall + RST`) |
| `block <domain\|app>` | Block a domain or app (DNS sinkhole + `NXDOMAIN` + Blackhole route + Firewall + RST) |
| `allow <domain>` / `unblock <domain>` | Allow a domain or remove its block rule, blackhole route & firewall rule |
| `block-app <app>` / `allow-app <app>` | Block or allow all domains matching a cataloged app (supports multi-word names) |
| `block-msg <text>` | Customize the heading shown on the HTTP block page (`:80`) |
| `apps` / `apps <query\|category\|all>` | View category summary, search 2,039+ apps, or list the full catalog |
| `rules` / `websites` / `systems` | View active filter rules, site display names, and ignored system domains |
| `ignore <d>` / `unignore <d>` | Manage ignored background system domains |
| `logs [n\|clear\|filter <term>]` | View, clear, or filter the live DNS & app feed (`all` resets filter) |
| `up` / `down` / `top` / `scroll <N>` | Scroll through `LIVE DNS & APP FEED` |
| `log-add <ip> <domain>` | Record and evaluate a test DNS query into the live feed |
| `import-logs <csv\|dnsmasq\|squid> <path>` | Import external DNS or proxy log files |
| `stats` / `alerts` / `status` | View category statistics, raised anomaly alerts, and daemon metrics |
| `report [file.csv]` | Export a structured RFC-4180 CSV network & DNS audit report |
| `login <u> <p>` / `logout` / `whoami` / `create-admin <u> <p>` | Manage and authenticate administrator accounts |
| `help` / `exit` / `quit` | Show command reference or stop all servers cleanly |

---

## Building, Testing & CI

Run the full compilation, Checkstyle, and JUnit 5 test suite across all 4 modules:

```powershell
.\gradlew.bat build --no-daemon
```

- **Automated CI**: [`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs `gradle build --no-daemon` and `:ipmanager-application:run --no-daemon` on pushes and pull requests to `main`.

---

## Troubleshooting & Security Notes

- **`error: release version 21 not supported` when running Gradle directly**: Your shell `JAVA_HOME` points to an older JDK (e.g. JDK 17). Point `JAVA_HOME` to JDK 21/27, or launch via `.\ndmf`.
- **Blocked domain still loads on a hotspot phone**:
  1. Ensure PowerShell is running **as Administrator** (non-admin shells cannot add `route` blackhole entries or `netsh advfirewall` rules).
  2. Ensure **Npcap** is installed with WinPcap API-compatible mode enabled (check the `INTERACTIVE CONTROL` status bar for `Npcap live capture + active RST/blackhole blocking`).
  3. On mobile phones with **Private DNS (DNS-over-TLS)** set to *Automatic* or a custom provider (`dns.google`, `1dot1dot1dot1`), DNS queries may bypass port `53`; `ndmf` still terminates IPv4 TCP/HTTPS connections once domain IPs are resolved, and setting Private DNS to *Off* ensures full DNS visibility and HTTP block-page redirection.

---

## Group 3 — Team Members & Roles

| Name | Student ID | Roles & Contributions |
| :--- | :--- | :--- |
| **Leul A. Kassahun** *(Owner)* | `SIT-ST-2029-00049` | Multi-module Gradle & wrapper setup, interactive `ndmf` CLI & two-column TUI, JavaFX UI (`ipmanager-ui`), Npcap/Blackhole/Firewall enforcement, CI/CD & documentation |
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

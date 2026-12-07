<div align="center">

# ndmf — Network IP Monitor & DNS Filtering System

**Agentless network visibility, anomaly detection, and multi-layer DNS / IP enforcement for small networks — run from a single Windows admin workstation.**

[![CI](https://github.com/akl-leul/network-dns-monitor-and-filter/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/akl-leul/network-dns-monitor-and-filter/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](LICENSE)
![Java](https://img.shields.io/badge/Java-21%2B-orange?style=flat-square&logo=openjdk)
![Gradle](https://img.shields.io/badge/Gradle-9.4.1-02303A?style=flat-square&logo=gradle)
![JavaFX](https://img.shields.io/badge/UI-JavaFX%2021-blue?style=flat-square)
![SQLite](https://img.shields.io/badge/Storage-SQLite-003B57?style=flat-square&logo=sqlite)
![Npcap](https://img.shields.io/badge/Capture-Npcap%20%2F%20Pcap4J-green?style=flat-square)
![Version](https://img.shields.io/badge/version-0.1.0-lightgrey?style=flat-square)

[Quick start](#quick-start) ·
[CLI reference](#cli-reference) ·
[Architecture](#architecture) ·
[Configuration](#configuration) ·
[Security](#security-considerations) ·
[Contributing](CONTRIBUTING.md)

</div>

---

## Overview

`ndmf` discovers every device on a subnet, watches the DNS traffic those devices
generate, flags IP/MAC anomalies, and blocks domains, whole applications, or
individual devices — **without a hardware firewall and without installing anything
on the client devices.**

It is designed for networks where one administrator controls the gateway machine:

| Deployment | How `ndmf` sees traffic |
| :--- | :--- |
| **Windows Mobile Hotspot** (ICS, `192.168.137.0/24`) | The admin PC *is* the gateway; Npcap captures client DNS/TCP on the hotspot adapter. |
| **Computer lab / classroom LAN** | Clients use the admin PC as DNS resolver (built-in DNS filter server) or traffic is mirrored to it. |
| **Small office / home LAN** | ARP/ping discovery + DNS filtering for devices pointed at `ndmf`. |

> [!IMPORTANT]
> `ndmf` inspects and manipulates network traffic. Only deploy it on networks you
> own or are explicitly authorised to administer, and inform users that the network
> is monitored. A sample notice is provided in
> [`docs/user-manual/samples/acceptable-use-notice.txt`](docs/user-manual/samples/acceptable-use-notice.txt).

![ndmf live CLI](docs/user-manual/screenshots/ndmf-cli-live.png)

<sub>The interactive `ndmf` console: connected-device table, auto-refreshing live DNS &amp; app feed, network switcher, and command prompt.</sub>

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Quick Start](#quick-start)
- [System Requirements](#system-requirements)
- [Installation](#installation)
- [Usage](#usage)
  - [Interactive CLI daemon](#1-interactive-cli-daemon-recommended)
  - [Demo / smoke-test mode](#2-demo--smoke-test-mode)
  - [JavaFX desktop UI](#3-javafx-desktop-ui-preview)
  - [Typical admin session](#typical-admin-session)
- [CLI Reference](#cli-reference)
- [Configuration](#configuration)
- [Architecture](#architecture)
  - [Module layout](#module-layout)
  - [Enforcement pipeline](#enforcement-pipeline-three-layers)
  - [Discovery & anomaly detection](#discovery--anomaly-detection)
  - [Filtering rules & precedence](#filtering-rules--precedence)
  - [Persistence](#persistence)
  - [Threading model](#threading-model)
- [Application Catalog](#application-catalog)
- [Log Import & Reporting](#log-import--reporting)
- [Project Structure](#project-structure)
- [Building & Testing](#building--testing)
- [Packaging & Deployment](#packaging--deployment)
- [Security Considerations](#security-considerations)
- [Known Limitations](#known-limitations)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [Authors](#authors)
- [License](#license)

---

## Features

### Network visibility
- **Automatic interface selection** — `NetworkInterfaceInspector` prefers the Windows Mobile Hotspot and physical Wi-Fi/Ethernet adapters over virtual switches (Hyper-V, WSL, VirtualBox).
- **Fast host discovery** — `LiveArpDiscoveryStrategy` combines the OS ARP table, a virtual-thread ICMP sweep, and reverse-DNS hostname lookup. A background cycle re-scans every **15 s**.
- **Vendor identification** — MAC OUI lookup (`VendorLookup`) labels devices by manufacturer.
- **Per-device drill-down** — total/allowed/blocked query counts, category breakdown, top domains, and recent queries for any device.

### Anomaly detection
| Detector | Raises | Trigger |
| :--- | :--- | :--- |
| `DuplicateIpDetector` | `DuplicateIpAlert` | Two or more MAC addresses claim the same IPv4 address (history-based, see [ADR 0005](docs/architecture/adr/0005-history-based-duplicate-detection.md)). |
| `UnknownDeviceDetector` | `UnknownDeviceAlert` | A MAC address outside the authorised list joins the subnet. |
| `AvailabilityDetector` | `DeviceOfflineAlert` | A known device has not been seen for longer than the offline threshold (default **5 min**). |

### DNS filtering & enforcement
- **Domain rules** with suffix matching (`example.com` covers every subdomain) and specificity-based allow/block precedence.
- **One-command application blocking** — `block-app instagram` applies rules for every domain of that app in the [2,039-app catalog](#application-catalog).
- **Three enforcement layers** (DNS sinkhole/NXDOMAIN → blackhole routes + Windows Firewall → TCP RST injection) — see [Enforcement pipeline](#enforcement-pipeline-three-layers).
- **Per-device cut-off** — `cutoff [N]` removes a single device's internet access; `restore [N]` reverts it.
- **Block page** — an embedded HTTP server shows a customisable, HTML-escaped notice to users who reach a blocked site.
- **Per-client rate limiting** (default 50 queries / 10 s), a TTL-aware **DNS cache** (512 entries), and an **upstream resolver** with timeout.

### Administration & audit
- **Admin accounts** with PBKDF2-HMAC-SHA256 password hashing (65,536 iterations, 16-byte random salt, constant-time verification).
- **Audit trail** of rule changes, cut-offs, logins, and report exports (`AuditService`).
- **Device consent records** (`ConsentService`) and **data retention** purging (`RetentionService`).
- **Log import** from CSV, dnsmasq, and Squid; **report export** to RFC 4180 CSV and dependency-free PDF.

### Two front-ends
- **Interactive TUI CLI** (`ndmf`) — split-pane terminal console with a live feed refreshed every 2 s.
- **JavaFX 21 desktop UI** (`ipmanager-ui`) — 14 FXML screens backed by the same services and SQLite database (preview; see [Known Limitations](#known-limitations)).

---

## Quick Start

On Windows, in an **Administrator** PowerShell window:

```powershell
git clone https://github.com/akl-leul/network-dns-monitor-and-filter.git
```

```powershell
cd network-dns-monitor-and-filter
```

```powershell
.\ndmf
```

Then, at the `ndmf>` prompt:

```text
login admin admin123          # first run only — change this immediately (see Security)
create-admin <you> <strong-password>
interfaces                    # list adapters
subnet [N]                    # pick the hotspot / LAN adapter
devices                       # see who is connected
block-app tiktok              # block an entire app
```

> [!WARNING]
> The first start seeds a default `admin` / `admin123` account. Replace it before
> using `ndmf` on any real network — see [Security Considerations](#security-considerations).

---

## System Requirements

| Component | Requirement | Notes |
| :--- | :--- | :--- |
| OS | **Windows 10/11** (primary) | Linux/macOS: discovery, DNS server and UI work; firewall/blackhole enforcement is Windows-only. |
| Java | **JDK 21 or newer** | Builds target Java 21 bytecode (`options.release = 21`). Verified on JDK 21 and JDK 27. |
| Build tool | Gradle **9.4.1** via the bundled wrapper | No local Gradle install needed. |
| Packet capture | **[Npcap](https://npcap.com/#download)** ≥ 1.7 with *WinPcap API-compatible mode* | Required for Layer 1 and Layer 3 enforcement. Without it `ndmf` still runs with reduced enforcement. |
| Privileges | **Administrator** | Needed for promiscuous capture, binding port 80, `route add`, and `netsh advfirewall`. |
| Network | Windows Mobile Hotspot enabled, or a LAN adapter on the target subnet | |
| Terminal | ANSI-capable, ≥ **170 columns** wide | Windows Terminal recommended for the split-pane TUI. |
| Disk | ~150 MB (Gradle cache + build) plus the SQLite database | |

---

## Installation

### 1. Install a JDK 21+

Any distribution works (Temurin, Oracle, Microsoft, Zulu). Confirm with:

```powershell
java -version
```

If `JAVA_HOME` points at an older JDK (for example 17), point it at JDK 21+ for the current session:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"; $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

> `ndmf.bat` automatically uses `C:\Program Files\Java\jdk-27` when it exists.

### 2. Install Npcap (Windows)

Download from [npcap.com](https://npcap.com/#download) and, during setup, tick
**"Install Npcap in WinPcap API-compatible Mode"**. Reboot if the installer asks.

### 3. Clone and build

```powershell
git clone https://github.com/akl-leul/network-dns-monitor-and-filter.git
```

```powershell
cd network-dns-monitor-and-filter; .\gradlew.bat build
```

The first build downloads Gradle 9.4.1 and all dependencies.

### 4. (Optional) Put `ndmf` on your PATH

Add the repository root to the system `PATH` to run `ndmf` from any directory.

---

## Usage

### 1. Interactive CLI daemon (recommended)

```powershell
.\ndmf
```

`ndmf.bat` wraps `gradlew :ipmanager-application:run` and starts the daemon with:

```text
--cli --dns-port=5300 --http-port=80 --upstream=8.8.8.8
```

On start-up the daemon:

1. Detects the primary interface and its subnet.
2. Opens (or creates) `ipmanager.db`, runs schema migrations, seeds the default admin if none exists.
3. Restores persisted rules and the 500 most recent DNS queries.
4. Starts the UDP DNS filter server, the HTTP block-page server, and the Npcap sniffer.
5. Runs an initial scan, then rescans every 15 s in the background.
6. Opens the interactive TUI.

On Linux/macOS use the shell launcher (defaults to unprivileged ports 5353/8080):

```bash
sudo ./ndmf
```

Any extra arguments are appended to the defaults, so later flags override earlier ones:

```powershell
.\ndmf --upstream=1.1.1.1 --rate-limit=100
```

### 2. Demo / smoke-test mode

Without `--cli`, the application runs a self-contained, non-interactive demonstration
(sample subnet, sample ARP snapshot, rule evaluation, a live loopback DNS round-trip,
and a CSV report preview) and exits. CI uses this as a smoke test.

```powershell
.\gradlew.bat :ipmanager-application:run
```

### 3. JavaFX desktop UI (preview)

```powershell
.\gradlew.bat :ipmanager-ui:run
```

The UI reads and writes the same SQLite schema. Use a specific database file with
`-Dipmanager.db=<path>` (via `JAVA_OPTS` when running a packaged distribution).

| Screen | Purpose |
| :--- | :--- |
| Dashboard | Device, alert and query totals |
| Devices / Inventory | Discovered devices and the authorised-device inventory |
| IP Pool | Subnet capacity, reservations and allocations |
| Filter Rules | Create, enable/disable and delete allow/block rules |
| Live DNS Feed | Recent queries with decisions |
| Alerts | Raised anomaly alerts |
| Usage | Category, app and website usage analytics |
| History | Past scans and query history |
| Reports | CSV/PDF export |
| Settings | Application settings with audit logging |
| Login / Authorization | Admin sign-in and device-consent dialog |

### Typical admin session

```text
login admin <password>
interfaces                       # [1] 10.0.0.12 ... [4] 192.168.137.1 subnet=192.168.137.0/24 ...
subnet [4]                       # switch scan + capture to the hotspot adapter
devices                          # numbered device table
devices [2]                      # inspect device #2 (usage, top domains, recent queries)

apps ai                          # search the catalog
block-app chatgpt                # block every ChatGPT domain
block tiktok.com                 # block a single domain (+ all subdomains)
allow docs.example.com           # carve out an exception
block-msg Access to this site is restricted on the lab network.

logs filter blocked              # show only blocked queries in the live feed
down | up | top                  # scroll the live feed
logs filter all                  # clear the filter

cutoff [3]                       # cut device #3 off the internet
restore [3]

stats                            # usage statistics
alerts                           # anomaly alerts
report reports/lab-audit.csv     # export an audit report
exit
```

---

## CLI Reference

Arguments in `<angle brackets>` are required; `[N]` is a 1-based index from the
`interfaces` or `devices` listing (brackets optional: `devices 2` works too).

### Network & devices
| Command | Description |
| :--- | :--- |
| `interfaces` | List active, non-loopback IPv4 interfaces with their subnets. |
| `subnet` | Show the active subnet. |
| `subnet [N]` \| `subnet <cidr>` | Switch the scanned subnet and move the Npcap capture to that adapter; triggers a scan. |
| `scan` | Run a discovery + anomaly-detection cycle now. |
| `devices` | List tracked devices in the active subnet (`*` marks the selected one). |
| `devices [N]` \| `device <ip\|N>` | Select a device and show its usage summary and last 20 queries. |
| `cutoff <N\|ip>` | Block all traffic to/from a device (Windows Firewall + TCP RST). |
| `restore <N\|ip>` | Undo `cutoff`. |

### Filtering
| Command | Description |
| :--- | :--- |
| `block <domain\|app> [comment]` | Add a block rule. A word without a dot is first tried as an app name. Also installs IP-level blocks. |
| `allow <domain\|app> [comment]` | Add an allow rule and remove IP-level blocks for that domain. |
| `unblock <domain>` | Delete every rule for that exact domain and its IP-level blocks. |
| `block-app <app>` \| `allow-app <app>` | Apply a rule to every catalog domain whose app name contains `<app>` (multi-word names allowed). |
| `rules` | List active rules. |
| `block-msg <text>` | Change the message on the HTTP block page. |
| `apps` | Catalog summary by category. |
| `apps <query>` \| `apps all` | Search by app name, category or domain (first 80 hits), or list everything. |
| `websites` | Show friendly display names for known domains. |
| `systems` | Show ignored background/system domains. |
| `ignore <domain>` \| `unignore <domain>` | Manage the ignore list. |

### Live feed & logs
| Command | Description |
| :--- | :--- |
| `logs [n]` | Print the last *n* queries (default 15). |
| `logs filter <term>` | Filter the live feed by `blocked`, `allowed`, or any domain/IP/app substring; `logs filter all` clears it. |
| `logs clear` | Clear the in-memory feed. |
| `up` / `down` / `top` | Scroll the live feed by 10 rows, or back to newest (aliases: `prev`, `next`, `live`). |
| `scroll <up\|down\|top\|N>` | Scroll to an explicit offset. |
| `log-add <ip> <domain>` | Inject a test query and evaluate it against current rules (alias: `simulate`). |
| `import-logs <csv\|dnsmasq\|squid> <path>` | Import an external log file into the feed. |

### Reporting & status
| Command | Description |
| :--- | :--- |
| `stats` | Totals, blocked %, category counts and top domains for the last 1,000 queries. |
| `alerts` | The 100 most recent unique alerts. |
| `status` | Subnet, device / rule / query counts, cache hits, audit entries. |
| `report [file.csv]` | Export a network + DNS report (default `build/network-dns-report.csv`). |

### Accounts & session
| Command | Description |
| :--- | :--- |
| `login <user> <password>` | Sign in. |
| `logout` \| `whoami` | Sign out / show the current user. |
| `create-admin <user> <password>` | Create an administrator account. |
| `help` \| `?` | Show the command summary. |
| `exit` \| `quit` | Stop all servers and the capture cleanly. |

---

## Configuration

`ndmf` is configured with command-line flags parsed by
[`AppConfig`](ipmanager-application/src/main/java/com/sit/ipmanager/application/config/AppConfig.java).

| Flag | Default (`AppConfig`) | `ndmf.bat` | `ndmf` (bash) | Description |
| :--- | :--- | :--- | :--- | :--- |
| `--cli` / `--interactive` | off | on | on | Run the interactive daemon instead of the demo. |
| `--dns-port=<port>` | `5353` | `5300` | `5353` | UDP port for the built-in DNS filter server. |
| `--http-port=<port>` | `8080` | `80` | `8080` | Block-page HTTP port. Use `80` so blocked HTTP requests land on it. |
| `--upstream=<host>` | `8.8.8.8` | `8.8.8.8` | `8.8.8.8` | Upstream DNS resolver for allowed queries. |
| `--upstream-port=<port>` | `53` | — | — | Upstream resolver port. |
| `--sinkhole=<ipv4>` | `127.0.0.1` | — | — | Sinkhole address (demo mode). In CLI mode the active interface IP is used so clients reach the block page. |
| `--rate-limit=<n>` | `50` | — | — | Max queries per client per 10-second window. |

Fixed values (change in code):

| Setting | Value | Location |
| :--- | :--- | :--- |
| Background scan interval | 15 s | `NetworkMonitorApplication` |
| Offline threshold | 5 min | `AppConfig.defaults()` |
| Upstream timeout | 2 s | `NetworkMonitorApplication` |
| DNS cache capacity | 512 entries | `NetworkMonitorApplication` |
| In-memory query log | 5,000 queries | `QueryLogService` |
| Live-feed refresh | 2 s | `InteractiveCliShell` |
| Database file | `./ipmanager.db` (working directory) | `NetworkMonitorApplication`; UI: `-Dipmanager.db` |

Seed data lives in
[`ipmanager-infrastructure/src/main/resources/data/`](ipmanager-infrastructure/src/main/resources/data/):
`app_catalog.csv`, `domain_categories.csv`, `ignore_domains.csv`, `oui.csv`, `site_names.csv`.
The block page template is [`web/block-page.html`](ipmanager-infrastructure/src/main/resources/web/block-page.html)
and supports `{{customMessage}}`, `{{domain}}` and `{{clientIp}}` placeholders.

---

## Architecture

`ndmf` follows a **hexagonal (ports & adapters)** design across four Gradle modules.
Domain types and ports have no infrastructure dependencies; adapters implement the
ports. Module boundaries are enforced by the Gradle dependency graph
(`ipmanager-infrastructure` cannot see `ipmanager-application`).

### Module layout

```mermaid
flowchart LR
    UI["ipmanager-ui<br/>JavaFX 21 · FXML · controllers"]
    APP["ipmanager-application<br/>services · detectors · filter engine · CLI"]
    INFRA["ipmanager-infrastructure<br/>SQLite/JDBC · Pcap4J · DNS & HTTP servers · firewall · parsers · reports"]
    CORE["ipmanager-core<br/>domain model · ports · validators"]

    UI --> APP
    UI --> INFRA
    APP --> INFRA
    APP --> CORE
    INFRA --> CORE
```

| Module | Responsibility | Key types |
| :--- | :--- | :--- |
| `ipmanager-core` | Pure domain model, value objects, repository and strategy **ports**, validation. No third-party deps. | `IPAddress`, `MacAddress`, `Subnet`, `Device`, `BlockRule`, `DnsQuery`, `Alert`, `DiscoveryStrategy`, `Detector`, `LogParser`, `*Repository` |
| `ipmanager-application` | Use cases and orchestration; CLI entry point. | `NetworkMonitorApplication`, `MonitoringService`, `ScanService`, `FilterEngine`, `RuleService`, `QueryRecorder`, `AppResolver`, `AdminAuthService`, `InteractiveCliShell` |
| `ipmanager-infrastructure` | Adapters to the OS, network, disk and file formats. | `LiveArpDiscoveryStrategy`, `DnsFilterServer`, `PacketCaptureDnsSniffer`, `DnsPacketCodec`, `WindowsFirewallBlocker`, `BlockPageServer`, `Jdbc*Repository`, `MigrationRunner`, `CsvReport`, `PdfReport` |
| `ipmanager-ui` | JavaFX desktop front-end and its composition root. | `MainApp`, `AppBootstrap`, `Navigator`, 14 controllers, row view-models |

### Enforcement pipeline (three layers)

Windows Mobile Hotspot (ICS) NAT-forwards client traffic in the kernel and owns
UDP port 53, so ordinary host firewall rules and a user-space DNS server are not
enough. `ndmf` stacks three layers:

| Layer | Component | Mechanism | Stops |
| :--- | :--- | :--- | :--- |
| **1. DNS** | `PacketCaptureDnsSniffer` + `DnsPacketCodec` | Captures `udp port 53` in promiscuous mode and races the real resolver with a forged answer: `A` → sinkhole (admin PC IP, TTL 300); `AAAA` / `HTTPS` / other → `NXDOMAIN`. Each reply is sent twice. | New name lookups for blocked domains |
| **2. IP routing & firewall** | `WindowsFirewallBlocker` | Resolves blocked domains and sniffs `A` answers in DNS responses; for each public IPv4 adds a `/32` blackhole route to `127.0.0.1` plus inbound and outbound `netsh advfirewall` block rules (`NDMF_BLOCK_IN_/OUT_<domain>`). | Traffic to already-resolved IPs, QUIC/UDP 443, cached DNS |
| **3. TCP reset** | `PacketCaptureDnsSniffer` | For any TCP segment to/from a blocked IP or cut-off client, injects a forged `RST+ACK` to the sender. | Existing keep-alive / HTTP/2 connections |
| **Block page** | `BlockPageServer` | Serves the HTML notice to clients sent to the sinkhole IP. | — (user feedback) |

```mermaid
sequenceDiagram
    autonumber
    participant C as Client (192.168.137.x)
    participant S as PacketCaptureDnsSniffer
    participant F as QueryRecorder / FilterEngine
    participant DB as SQLite
    participant W as WindowsFirewallBlocker
    participant B as BlockPageServer

    C->>S: DNS query (A / AAAA / HTTPS)
    S->>F: evaluate(clientIp, domain)
    F-->>DB: persist DnsQuery (listener)
    alt allowed or no matching rule
        F-->>S: Forward — real resolver answers normally
        S->>W: if response is for a blocked parent, block answer IPs
    else blocked
        F-->>S: Sinkhole
        S-->>C: forged A = admin IP, or NXDOMAIN
        S->>W: blockDomainAsync(domain)
        W->>W: route add /32 → 127.0.0.1 + netsh in/out rules
        C->>S: TCP SYN / data to a blocked IP
        S-->>C: forged TCP RST+ACK
        C->>B: HTTP GET (to sinkhole IP)
        B-->>C: block page
    end
```

Clients configured to use the admin PC as their DNS server are also served by
`DnsFilterServer`, a UDP resolver that applies the same rules, rate-limits per
client, and forwards allowed queries upstream.

### Discovery & anomaly detection

```mermaid
flowchart TD
    T["Every 15 s, or 'scan' / 'subnet' command"] --> I["NetworkInterfaceInspector<br/>pick hotspot / physical adapter"]
    I --> D["LiveArpDiscoveryStrategy<br/>arp -a · virtual-thread ping sweep · reverse DNS"]
    D --> V["VendorLookup (OUI)"]
    V --> INV["InventoryService<br/>register / update devices"]
    INV --> D1["DuplicateIpDetector"]
    INV --> D2["UnknownDeviceDetector"]
    INV --> D3["AvailabilityDetector"]
    D1 & D2 & D3 --> A["MonitoringListener → alerts"]
```

### Filtering rules & precedence

Implemented by `FilterEngine` and documented in
[ADR 0008](docs/architecture/adr/0008-rule-precedence.md):

1. A rule for `example.com` matches `example.com` **and every subdomain**.
2. Domains are normalised to lower case; a trailing dot is ignored.
3. If both an allow and a block rule match, the **more specific (longer) rule wins**.
4. On a tie, **allow wins**.
5. No matching rule → the query is forwarded.

| Rules | Query | Result |
| :--- | :--- | :--- |
| block `example.com` | `ads.example.com` | blocked |
| block `example.com`, allow `docs.example.com` | `docs.example.com` | allowed |
| allow `example.com`, block `ads.example.com` | `ads.example.com` | blocked |
| — | `example.org` | forwarded |

### Persistence

SQLite via `sqlite-jdbc`, with versioned SQL migrations applied by `MigrationRunner`
([`V1__init.sql`](ipmanager-infrastructure/src/main/resources/db/migration/V1__init.sql), tracked in `schema_migrations`).

| Area | Tables |
| :--- | :--- |
| Devices & addressing | `devices`, `inventory_devices`, `device_groups`, `device_group_members`, `ip_pools`, `ip_allocations` |
| Filtering | `block_rules`, `schedules`, `domain_policies`, `app_catalog`, `site_names` |
| Traffic | `dns_queries`, `dns_logs` |
| Monitoring | `scans`, `scan_results`, `alerts` |
| Security & config | `admin_users`, `device_consents`, `audit_logs`, `settings` |

```mermaid
erDiagram
    devices ||--o{ ip_allocations : "assigned"
    ip_pools ||--o{ ip_allocations : "contains"
    device_groups ||--o{ device_group_members : "contains"
    scans ||--o{ scan_results : "produces"
    block_rules }o--o| schedules : "optional"
    admin_users ||--o{ audit_logs : "performs"
```

In CLI mode, **rules, DNS queries and admin accounts** are persisted; the device
inventory, alerts and audit log are held in memory for the session
(see [Known Limitations](#known-limitations)).

### Threading model

| Thread | Purpose |
| :--- | :--- |
| `main` | Interactive command loop |
| `ndmf-bg-scanner` (daemon) | 15 s discovery + detection cycle |
| `ndmf-pcap-dns-sniffer` (daemon) | Npcap capture, DNS injection, TCP RST injection |
| `ndmf-fw-blocker` pool (daemon) | `route` / `netsh` calls off the capture path |
| CLI refresher (daemon) | Redraws the live feed every 2 s when idle |
| Virtual threads | Parallel ICMP sweep during discovery |

Shared state uses `ConcurrentHashMap` key sets and `AtomicReference`, so subnet
switches swap the active sniffer without stopping the daemon.

---

## Application Catalog

[`app_catalog.csv`](ipmanager-application/src/main/resources/data/app_catalog.csv)
(`domain_pattern,app_name,category`) maps **2,297 domain patterns to 2,039 apps in 18 categories**.
`AppResolver` uses suffix matching, so `cdninstagram.com` covers every subdomain.

| Category | Apps | Domains | Examples |
| :--- | ---: | ---: | :--- |
| `AI` | 266 | 303 | ChatGPT, Claude, Gemini, Perplexity, Grok, DeepSeek, Cursor, Midjourney |
| `DEVELOPER` | 226 | 260 | GitHub, GitLab, Stack Overflow, Docker Hub, npm, PyPI, Maven Central |
| `PRODUCTIVITY` | 171 | 192 | Google Workspace, Microsoft 365, Notion, Jira, Figma, Canva, Slack |
| `UTILITIES` | 171 | 180 | Speedtest, Google Translate, TeamViewer, AnyDesk |
| `SHOPPING` | 157 | 167 | Amazon, eBay, AliExpress, Temu, Shein, Etsy |
| `STREAMING` | 144 | 167 | YouTube, Netflix, Spotify, Twitch, Disney+ |
| `GAMING` | 125 | 154 | Steam, Epic Games, Roblox, Minecraft, Xbox |
| `EDUCATION` | 122 | 133 | Wikipedia, Khan Academy, Coursera, Duolingo |
| `SOCIAL_MEDIA` | 108 | 132 | Instagram, Facebook, TikTok, Snapchat, X, Reddit |
| `NEWS` | 96 | 96 | BBC, CNN, Reuters, Bloomberg |
| `SECURITY` | 95 | 99 | 1Password, Bitwarden, NordVPN, Tailscale |
| `FINANCE` | 94 | 99 | PayPal, Stripe, Wise, Coinbase, Binance |
| `CLOUD` | 72 | 95 | AWS, Google Cloud, Azure, Cloudflare, Vercel |
| `TRAVEL` | 72 | 74 | Google Maps, Uber, Airbnb, Booking.com |
| `COMMUNICATION` | 66 | 89 | WhatsApp, Discord, Telegram, Zoom, Teams |
| `HEALTH` | 51 | 52 | Strava, MyFitnessPal, Fitbit |
| `OTHER` | 2 | 4 | Local mDNS / reverse-lookup zones |
| `MALWARE` | 1 | 1 | Test signature |
| **Total** | **2,039** | **2,297** | |

**Extending the catalog:** append rows to
`ipmanager-application/src/main/resources/data/app_catalog.csv` (and keep the copy in
`ipmanager-infrastructure/src/main/resources/data/` identical), using an existing
`UsageCategory` value, then rebuild.

---

## Log Import & Reporting

| Format | Parser | Sample |
| :--- | :--- | :--- |
| Generic CSV | `CsvLogParser` | [`dns-log-sample.csv`](docs/user-manual/samples/dns-log-sample.csv) |
| dnsmasq | `DnsmasqLogParser` | [`dnsmasq-log-sample.log`](docs/user-manual/samples/dnsmasq-log-sample.log) |
| Squid access log | `SquidLogParser` | [`squid-access-sample.log`](docs/user-manual/samples/squid-access-sample.log) |

```text
import-logs dnsmasq docs/user-manual/samples/dnsmasq-log-sample.log
```

Reports are built by `ReportService` and rendered by `ReportFactory`:

- **CSV** (`CsvReport`) — RFC 4180 quoting, suitable for Excel / pandas.
- **PDF** (`PdfReport`) — dependency-free PDF 1.4 writer (UI *Reports* screen).

---

## Project Structure

```text
network-dns-monitor-and-filter/
├── ndmf, ndmf.bat                 # CLI launchers (bash / Windows)
├── gradlew, gradlew.bat           # Gradle 9.4.1 wrapper
├── settings.gradle.kts            # Module list
├── build.gradle.kts               # Shared config (group, version 0.1.0, Java release 21)
├── gradle/libs.versions.toml      # Dependency version catalog
├── build-logic/                   # Convention plugin (Java 21 toolchain, JUnit Platform)
├── config/checkstyle/             # Checkstyle rules and suppressions
├── .github/                       # CI workflow, issue and PR templates
├── ipmanager-core/                # Domain model, ports, utilities
│   └── src/main/java/com/sit/ipmanager/core/
│       ├── alert/  exception/  model/  port/  report/  util/
├── ipmanager-application/         # Services and CLI
│   └── src/main/java/com/sit/ipmanager/application/
│       ├── NetworkMonitorApplication.java
│       ├── cli/  config/  detection/  filtering/  inventory/
│       ├── monitoring/  pool/  report/  scan/  security/  usage/
├── ipmanager-infrastructure/      # Adapters
│   ├── src/main/java/com/sit/ipmanager/infrastructure/
│   │   ├── discovery/  dns/  logparser/  persistence/  report/  web/
│   └── src/main/resources/
│       ├── data/                  # Catalog and seed CSVs
│       ├── db/migration/          # V1__init.sql
│       └── web/                   # block-page.html
├── ipmanager-ui/                  # JavaFX desktop app
│   └── src/main/{java,resources}/ # controllers, navigation, view-models, FXML, CSS
└── docs/                          # SRS, ADRs, diagrams, design, test plan, user manual
```

Codebase at a glance: ~10.4k lines of Java across 4 modules, 21 SQL tables,
8 Architecture Decision Records, 72 automated tests.

---

## Building & Testing

| Task | Command |
| :--- | :--- |
| Full build + all tests | `.\gradlew.bat build` |
| Tests only | `.\gradlew.bat test` |
| One module | `.\gradlew.bat :ipmanager-application:test` |
| One test class | `.\gradlew.bat :ipmanager-application:test --tests "*FilterEngineTest"` |
| Clean | `.\gradlew.bat clean` |
| Demo smoke run | `.\gradlew.bat :ipmanager-application:run` |

Test suites (JUnit 5):

| Module | Tests | Coverage focus |
| :--- | ---: | :--- |
| `ipmanager-core` | 12 | Value objects, CIDR math, validators, alerts |
| `ipmanager-application` | 37 | Filter engine & precedence, rules, schedules, detectors, inventory, pool, reports, auth, consent, usage resolvers |
| `ipmanager-infrastructure` | 21 | ARP/ping parsers, DNS codec & cache, live UDP DNS server integration, log parsers, JDBC repositories & migrations, CSV/PDF reports, block page |
| `ipmanager-ui` | 2 | UI entry-point smoke check, screen navigation |

**Continuous integration** — [`.github/workflows/ci.yml`](.github/workflows/ci.yml)
runs on every push and pull request to `main`: JDK 21 (Temurin) → `gradle build` →
demo smoke run.

---

## Packaging & Deployment

Build self-contained distributions (launch scripts + all JARs):

```powershell
.\gradlew.bat :ipmanager-application:distZip :ipmanager-ui:distZip
```

Archives are written to `<module>/build/distributions/`. To install on a gateway PC:

1. Install a JDK 21+ runtime and Npcap on the target machine.
2. Unzip `ipmanager-application-0.1.0.zip` to e.g. `C:\Program Files\ndmf`.
3. From an Administrator shell, run:
   ```powershell
   & "C:\Program Files\ndmf\bin\ipmanager-application.bat" --cli --dns-port=5300 --http-port=80 --upstream=8.8.8.8
   ```
4. Run it from a dedicated working directory — `ipmanager.db` is created in the current directory.
5. Back up `ipmanager.db` regularly; it contains rules, admin hashes and query history.

### Production readiness checklist

- [ ] Default `admin` account replaced with a named account and strong password
- [ ] Users notified of monitoring (acceptable-use notice posted)
- [ ] Npcap installed; status bar shows *Npcap live capture + active RST/blackhole blocking*
- [ ] `ipmanager.db` stored on an access-controlled path and backed up
- [ ] Data-retention period decided and purge scheduled (`RetentionService`)
- [ ] Private DNS / DoH policy decided for managed devices (see [Troubleshooting](#troubleshooting))
- [ ] Stale `NDMF_*` firewall rules and blackhole routes reviewed after uninstall

---

## Security Considerations

`ndmf` runs with Administrator rights and changes routing and firewall state, so
treat the host as a security-sensitive system. See [SECURITY.md](SECURITY.md) to
report a vulnerability.

| Area | Current behaviour | Recommendation |
| :--- | :--- | :--- |
| Default credentials | First start seeds `admin` / `admin123`. | Create a new admin and stop using the default account at once. |
| CLI authorisation | Rule, cut-off and `create-admin` commands do **not** currently require `login`; audit entries record `cli-admin`. | Restrict who can open the console (it runs locally as Administrator). Enforcing login per command is on the [roadmap](#roadmap). |
| Command-line passwords | `login` / `create-admin` take the password as an argument. | Avoid running in recorded or shared terminal sessions. |
| Password storage | PBKDF2-HMAC-SHA256, 65,536 iterations, 16-byte salt, constant-time compare. | — |
| Block page | Placeholders are HTML-escaped. Server listens on all interfaces. | Expose port 80 only on the managed network. |
| DNS server | Binds all interfaces; per-client rate limit. | Do not expose to the internet (open-resolver risk). |
| OS commands | `route` / `netsh` are invoked with argument arrays (no shell). | — |
| Data at rest | `ipmanager.db` is unencrypted and contains per-device browsing history. | Protect with file-system ACLs / BitLocker; apply retention. |
| Privacy | Records domain names per client IP/MAC. | Obtain consent where required (GDPR or local law); `ConsentService` stores consent records. |

---

## Known Limitations

| Limitation | Impact |
| :--- | :--- |
| **Encrypted DNS** (Android Private DNS, iOS/Browser DoH/DoT) bypasses port 53. | Layer 1 cannot see those lookups. Layers 2–3 still block domains whose IPs are known, but first visits can succeed. Disable Private DNS on managed devices or block known DoH endpoints. |
| **IPv4 only** for IP-level enforcement. | IPv6 is mitigated by returning `NXDOMAIN` for `AAAA`, not by blocking IPv6 traffic. |
| **Shared CDN IPs** | Blocking a domain's IPs can affect other sites on the same CDN address. |
| **Windows-only** firewall and route enforcement. | On Linux/macOS, `ndmf` reports "skipped (non-Windows)". |
| **Hotspot subnet assumption** | `WindowsFirewallBlocker` treats `192.168.137.0/24` as local and never blocks it. |
| **In-memory state in CLI mode** | Device inventory, alerts and audit log reset on restart; IP-level blocks are rebuilt only as blocked domains are queried again. |
| **Leftover OS rules** | `NDMF_*` firewall rules and blackhole routes are not removed on `exit`; use `unblock` / `restore` first, or clear them manually (see Troubleshooting). |
| **JavaFX UI is a preview** | Opens directly on the dashboard (no login gate), uses a fixed `192.168.1.0/24` subnet, and does not start live capture. |
| **Checkstyle / build-logic not wired** | Rules exist in `config/checkstyle` and `build-logic/`, but `settings.gradle.kts` does not include them, so `build` does not enforce style. |
| **Launcher port defaults differ** | `ndmf.bat` uses DNS 5300 / HTTP 80; `ndmf` and `AppConfig` use 5353 / 8080. |
| **CI Gradle version** | CI pins Gradle 8.10.2 instead of the 9.4.1 wrapper. |
| **ADR 0004** | *No Raw Traffic Interception* predates the Npcap enforcement layer and needs a superseding ADR. |

---

## Troubleshooting

<details>
<summary><b><code>error: release version 21 not supported</code></b></summary>

`JAVA_HOME` points at an older JDK. Point it at JDK 21+ (see [Installation](#1-install-a-jdk-21)) or launch with `.\ndmf`.
</details>

<details>
<summary><b>Status shows <i>Npcap driver not installed</i> or <i>Npcap interface not found</i></b></summary>

1. Install Npcap with *WinPcap API-compatible mode* and reboot.
2. Run the shell **as Administrator**.
3. Run `interfaces` then `subnet [N]` to select the adapter whose IP actually carries client traffic (e.g. `192.168.137.1`).
</details>

<details>
<summary><b>A blocked site still loads on a phone</b></summary>

1. Confirm an Administrator shell — otherwise the result says *OS rule skipped (run PowerShell as Administrator)*.
2. Confirm Npcap is active in the status bar.
3. Set the phone's **Private DNS** to *Off* (Android) or disable DoH in the browser, then toggle Wi-Fi to flush its cache.
4. Check `rules` — a more specific `allow` rule may be overriding the block.
</details>

<details>
<summary><b><code>BlockPage HTTP:80 FAILED</code></b></summary>

Port 80 is in use (IIS, Skype, another web server) or the shell is not elevated. Find the owner with `netstat -ano | findstr :80`, stop it, or start with `--http-port=8080`.
</details>

<details>
<summary><b>The TUI layout is garbled</b></summary>

Use Windows Terminal (ANSI support) and widen the window to at least ~170 columns.
</details>

<details>
<summary><b>Remove all rules and routes that ndmf created</b></summary>

From an Administrator PowerShell, list them first:

```powershell
netsh advfirewall firewall show rule name=all | Select-String "NDMF_"
```

Delete a rule by name, for example:

```powershell
netsh advfirewall firewall delete rule name="NDMF_BLOCK_OUT_tiktok.com"
```

Blackhole routes appear in `route print` as `/32` entries with gateway `127.0.0.1`; delete each with `route delete <ip>`.
</details>

---

## Roadmap

- [ ] Require authentication (and roles) for all state-changing CLI commands
- [ ] Force password change for the seeded admin account; read passwords without echo
- [ ] Persist device inventory, alerts and audit log in CLI mode; restore IP blocks on start
- [ ] Clean up `NDMF_*` firewall rules and routes on shutdown
- [ ] Rule scheduling (`ScheduleEvaluator`) and device-group policies in the CLI
- [ ] Wire `build-logic` and Checkstyle into the build; align CI with the Gradle wrapper
- [ ] Unify launcher port defaults; external configuration file
- [ ] Connect the JavaFX UI to the live daemon (login gate, live feed, subnet selection)
- [ ] IPv6 enforcement and known DoH-endpoint blocking
- [ ] Signed installers (`jpackage`) and a Windows service mode

---

## Documentation

| Document | Description |
| :--- | :--- |
| [Documentation home](docs/README.md) | Index of all project docs |
| [SRS](docs/srs/SRS.md) | Software requirements specification |
| [Architecture overview](docs/architecture/architecture-overview.md) | System design narrative |
| [Diagrams](docs/architecture/diagrams/) | Context, component, class, sequence, ER, state, deployment, use-case |
| [ADRs](docs/architecture/adr/) | 8 architecture decision records |
| [Design report](docs/design/design-report.md) | Design rationale |
| [Test plan](docs/testing/test-plan.md) | Test strategy and cases |
| [User manual](docs/user-manual/user-manual.md) | End-user guide and sample files |
| [Build & run](docs/operations/build-and-run.md) · [CI](docs/operations/ci.md) · [Packaging](docs/operations/packaging.md) · [DNS filter setup](docs/operations/dns-filter-setup.md) | Operations guides |
| [CHANGELOG](CHANGELOG.md) | Release history |

---

## Contributing

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) for the
development setup, branch and commit conventions, and the pull-request checklist,
and follow the [Code of Conduct](CODE_OF_CONDUCT.md). Use the
[issue templates](.github/ISSUE_TEMPLATE/) for bugs and feature requests.

---

## Authors

| Name | Main areas |
| :--- | :--- |
| **Leul A. Kassahun** ([@akl-leul](https://github.com/akl-leul)) — maintainer | Build system, interactive CLI/TUI, JavaFX UI, Npcap/firewall enforcement, CI, documentation |
| **Geleta S. Jarso** | `IPAddress` model, filter decisions and rule precedence, core ports, DNS server & cache wiring |
| **Imran N. Abajebal** | `Device` / `Subnet` models, inventory, interface inspection, SQLite schema, migrations, JDBC repositories |
| **Mulisa T. Chali** | Rules and DNS query models, IP pool, block page server, log parsers, usage resolvers, CSV/PDF reports |
| **Siyam S. Buzuneh** | Validators, CIDR utilities, MAC model, live ARP discovery, anomaly detectors, admin auth, consent, test suites |

---

## License

Released under the [MIT License](LICENSE). Copyright © 2026 the ndmf authors.

Third-party components keep their own licenses: Pcap4J (MIT), sqlite-jdbc
(Apache 2.0), SLF4J (MIT), Logback (EPL 1.0 / LGPL 2.1), OpenJFX (GPL 2.0 with
Classpath Exception), JUnit 5 (EPL 2.0). Npcap is installed separately under
its own license, which restricts redistribution.

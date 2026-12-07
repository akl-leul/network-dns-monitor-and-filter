# Deployment Diagram

```mermaid
flowchart LR
    Host["Admin Desktop PC (JDK 21)"]
    Host --> UI["JavaFX UI / CLI Daemon"]
    Host --> DNS["DnsFilterServer (UDP)"]
    Host --> HTTP["BlockPageServer (HTTP)"]
    Host --> DB["SQLite Database (ipmanager.db)"]
```

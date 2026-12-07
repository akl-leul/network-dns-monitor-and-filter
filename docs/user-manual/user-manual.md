# User Manual

## 1. Starting the Application
- **CLI Daemon**: `gradle :ipmanager-application:run --args="--cli"`
- **Desktop UI**: `gradle :ipmanager-ui:run`

## 2. Managing Devices & IP Pools
- Open **Devices** to view live ARP/ping-discovered hosts.
- Open **Inventory** to register authorized MAC addresses and owners.
- Open **IP Pool** to inspect reserved and allocated addresses in the lab subnet.

## 3. Configuring DNS Filtering
- Open **Filter Rules**, enter a domain (e.g. `youtube.com`), choose `BLOCK` or `ALLOW`, and click **Add Rule**.
- Point client machines' DNS setting to the host running `DnsFilterServer`.

## 4. Exporting Reports
- Open **Reports**, choose `CSV` or `PDF`, specify an output path, and click **Export Report**.

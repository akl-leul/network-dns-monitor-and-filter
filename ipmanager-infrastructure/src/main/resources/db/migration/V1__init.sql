-- Initial SQLite schema for Network IP Monitor & DNS Filtering System

CREATE TABLE IF NOT EXISTS schema_migrations (
    version INTEGER PRIMARY KEY,
    applied_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS devices (
    mac_address TEXT PRIMARY KEY,
    ip_address TEXT NOT NULL,
    hostname TEXT NOT NULL DEFAULT '',
    status TEXT NOT NULL,
    last_seen TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_devices_ip ON devices(ip_address);

CREATE TABLE IF NOT EXISTS inventory_devices (
    id TEXT PRIMARY KEY,
    mac_address TEXT NOT NULL UNIQUE,
    assigned_ip TEXT,
    hostname TEXT NOT NULL DEFAULT '',
    owner TEXT NOT NULL DEFAULT '',
    department TEXT NOT NULL DEFAULT '',
    notes TEXT NOT NULL DEFAULT '',
    registered_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS device_groups (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS device_group_members (
    group_id TEXT NOT NULL,
    mac_address TEXT NOT NULL,
    PRIMARY KEY (group_id, mac_address),
    FOREIGN KEY (group_id) REFERENCES device_groups(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ip_pools (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    subnet_name TEXT NOT NULL,
    subnet_cidr TEXT NOT NULL,
    range_start TEXT NOT NULL,
    range_end TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS ip_allocations (
    ip_address TEXT PRIMARY KEY,
    mac_address TEXT,
    hostname TEXT NOT NULL DEFAULT '',
    state TEXT NOT NULL,
    allocated_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS block_rules (
    id TEXT PRIMARY KEY,
    domain_pattern TEXT NOT NULL,
    mode TEXT NOT NULL,
    comment TEXT NOT NULL DEFAULT '',
    created_at TEXT NOT NULL,
    enabled INTEGER NOT NULL DEFAULT 1
);
CREATE INDEX IF NOT EXISTS idx_block_rules_domain ON block_rules(domain_pattern);

CREATE TABLE IF NOT EXISTS schedules (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    active_days TEXT NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL,
    enabled INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS domain_policies (
    id TEXT PRIMARY KEY,
    scope_type TEXT NOT NULL,
    scope_value TEXT NOT NULL DEFAULT '',
    target_type TEXT NOT NULL,
    target_value TEXT NOT NULL,
    action TEXT NOT NULL,
    schedule_id TEXT,
    enabled INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS dns_queries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    domain TEXT NOT NULL,
    client_ip TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    blocked INTEGER NOT NULL,
    matched_rule TEXT
);
CREATE INDEX IF NOT EXISTS idx_dns_queries_ts ON dns_queries(timestamp);

CREATE TABLE IF NOT EXISTS dns_logs (
    id TEXT PRIMARY KEY,
    timestamp TEXT NOT NULL,
    client_ip TEXT NOT NULL,
    domain TEXT NOT NULL,
    decision TEXT NOT NULL,
    source_format TEXT NOT NULL,
    raw_line TEXT NOT NULL DEFAULT ''
);
CREATE INDEX IF NOT EXISTS idx_dns_logs_ts ON dns_logs(timestamp);

CREATE TABLE IF NOT EXISTS alerts (
    id TEXT PRIMARY KEY,
    type TEXT NOT NULL,
    severity TEXT NOT NULL,
    message TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    acknowledged INTEGER NOT NULL DEFAULT 0,
    payload_json TEXT NOT NULL DEFAULT '{}'
);
CREATE INDEX IF NOT EXISTS idx_alerts_ack ON alerts(acknowledged);

CREATE TABLE IF NOT EXISTS scans (
    id TEXT PRIMARY KEY,
    subnet_cidr TEXT NOT NULL,
    trigger_type TEXT NOT NULL,
    started_at TEXT NOT NULL,
    completed_at TEXT,
    hosts_found INTEGER NOT NULL DEFAULT 0,
    succeeded INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS scan_results (
    id TEXT PRIMARY KEY,
    scan_id TEXT NOT NULL,
    ip_address TEXT NOT NULL,
    mac_address TEXT,
    hostname TEXT NOT NULL DEFAULT '',
    vendor TEXT NOT NULL DEFAULT '',
    reachable INTEGER NOT NULL,
    observed_at TEXT NOT NULL,
    FOREIGN KEY (scan_id) REFERENCES scans(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_scan_results_scan ON scan_results(scan_id);

CREATE TABLE IF NOT EXISTS admin_users (
    id TEXT PRIMARY KEY,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL,
    created_at TEXT NOT NULL,
    last_login_at TEXT
);

CREATE TABLE IF NOT EXISTS device_consents (
    id TEXT PRIMARY KEY,
    mac_address TEXT NOT NULL UNIQUE,
    consented INTEGER NOT NULL,
    recorded_at TEXT NOT NULL,
    recorded_by TEXT NOT NULL,
    notes TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id TEXT PRIMARY KEY,
    timestamp TEXT NOT NULL,
    actor TEXT NOT NULL,
    action TEXT NOT NULL,
    target TEXT NOT NULL,
    details TEXT NOT NULL DEFAULT ''
);
CREATE INDEX IF NOT EXISTS idx_audit_logs_ts ON audit_logs(timestamp);

CREATE TABLE IF NOT EXISTS app_catalog (
    domain_pattern TEXT PRIMARY KEY,
    app_name TEXT NOT NULL,
    category TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS site_names (
    domain_pattern TEXT PRIMARY KEY,
    display_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS settings (
    setting_key TEXT PRIMARY KEY,
    setting_value TEXT NOT NULL
);

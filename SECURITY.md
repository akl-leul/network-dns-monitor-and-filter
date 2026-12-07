# Security Policy

`ndmf` runs with Administrator privileges, captures network traffic, injects
packets, and modifies the host's routing table and firewall. We take security
reports seriously.

## Supported versions

| Version | Supported |
| :--- | :---: |
| `main` branch | ✅ |
| 0.1.x | ✅ |
| older | ❌ |

## Reporting a vulnerability

**Do not open a public issue for security problems.**

Report privately through GitHub:

1. Go to the repository's **Security** tab.
2. Choose **Report a vulnerability** (GitHub private vulnerability reporting).
3. Include:
   - affected version or commit
   - component (e.g. `PacketCaptureDnsSniffer`, `BlockPageServer`, `AdminAuthService`)
   - steps to reproduce or a proof of concept
   - impact (what an attacker gains, and from which network position)

### What to expect

| Step | Target time |
| :--- | :--- |
| Acknowledgement | within 3 business days |
| Initial assessment | within 7 days |
| Fix or mitigation for confirmed high/critical issues | within 30 days |

We will keep you informed, credit you in the release notes unless you prefer to
stay anonymous, and coordinate public disclosure with you after a fix is available.

## Scope

In scope:

- Authentication or authorisation bypass in the CLI or UI
- Injection into OS commands (`route`, `netsh`), SQL, or the block page (XSS)
- Crashes or resource exhaustion triggered by crafted DNS or TCP packets from a client device
- Using the DNS server as an open resolver or amplifier
- Exposure of password hashes, query history or other data in `ipmanager.db`

Out of scope:

- Attacks that require existing Administrator access to the host
- Clients bypassing filtering through encrypted DNS (DoH/DoT), VPNs or proxies — a documented limitation
- Findings in third-party dependencies with no demonstrated impact on `ndmf` (report those upstream)

## Known security considerations

These are already documented and tracked; they do not need a new report:

- A default `admin` / `admin123` account is seeded on first start and must be replaced.
- State-changing CLI commands do not yet require `login`.
- `ipmanager.db` is not encrypted.

See [Security Considerations](README.md#security-considerations) in the README for
hardening guidance.

## Responsible use

`ndmf` is intended only for networks you own or are authorised to administer.
Using it to intercept or disrupt traffic on networks without permission may be illegal.

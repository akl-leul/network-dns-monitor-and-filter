# DNS Filter Rules

The `FilterEngine` in `ipmanager-application` decides whether a DNS query is
blocked.

## How rules match

- A rule for `example.com` matches `example.com` and every subdomain, such as
  `ads.example.com`.
- Domains are compared in lower case, and a trailing dot is ignored.
- When an allow rule and a block rule both match, the more specific one wins.
  On a tie, allow wins.

| Rules | Query | Result |
| --- | --- | --- |
| block `example.com` | `ads.example.com` | blocked |
| block `example.com`, allow `docs.example.com` | `docs.example.com` | allowed |
| allow `example.com`, block `ads.example.com` | `ads.example.com` | blocked |
| none | `example.org` | allowed (no match) |

## Example

```java
FilterEngine engine = new FilterEngine();
engine.block("example.com");
engine.allow("docs.example.com");

engine.evaluate("ads.example.com").blocked();  // true
engine.evaluate("docs.example.com").blocked(); // false
```

## Block replies

`BlockResponsePolicy` turns that decision into the reply from ADR 0007.
Allowed and unmatched queries are forwarded. Blocked queries return either a
configured sinkhole address or NXDOMAIN.

```java
BlockResponsePolicy policy = BlockResponsePolicy.sinkhole(IPAddress.parse("192.168.1.2"));
DnsAnswer answer = policy.answer(engine.evaluate("ads.example.com"));
// answer.kind() == DnsAnswer.Kind.SINKHOLE
```

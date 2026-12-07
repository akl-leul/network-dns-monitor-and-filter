# Contributing to ndmf

Thanks for your interest in improving the Network IP Monitor & DNS Filtering System.
This guide covers how to set up a development environment, the conventions the
project follows, and what a pull request needs before it can be merged.

By participating you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
Security issues must **not** be reported in public issues — see [SECURITY.md](SECURITY.md).

---

## Ways to contribute

- **Report a bug** using the [bug report template](.github/ISSUE_TEMPLATE/bug_report.md).
- **Suggest a feature** using the [feature request template](.github/ISSUE_TEMPLATE/feature_request.md).
- **Extend the app catalog** (`app_catalog.csv`) with new apps or domains.
- **Improve documentation** under `docs/` or the README.
- **Pick up a roadmap item** from the [README roadmap](README.md#roadmap) — comment on or open an issue first so work is not duplicated.

---

## Development setup

### Prerequisites

| Tool | Version |
| :--- | :--- |
| JDK | 21 or newer (the build compiles with `--release 21`) |
| Git | any recent version |
| Npcap (Windows) | needed only to exercise live capture and enforcement manually |
| IDE | IntelliJ IDEA or VS Code with the Java extension pack (import as a Gradle project) |

No local Gradle installation is needed — always use the wrapper.

### Clone, build, test

```powershell
git clone https://github.com/akl-leul/network-dns-monitor-and-filter.git
cd network-dns-monitor-and-filter
.\gradlew.bat build
```

On Linux/macOS use `./gradlew build`.

If you see `error: release version 21 not supported`, your `JAVA_HOME` points at an
older JDK; point it at JDK 21+ before running Gradle.

### Running locally

| What | Command |
| :--- | :--- |
| Interactive CLI daemon (Administrator shell) | `.\ndmf` |
| Demo / smoke run | `.\gradlew.bat :ipmanager-application:run` |
| JavaFX UI | `.\gradlew.bat :ipmanager-ui:run` |
| A single test class | `.\gradlew.bat :ipmanager-application:test --tests "*FilterEngineTest"` |

Use a throw-away database while developing so you do not pollute real data:
run from a scratch directory, or pass `-Dipmanager.db=build/dev.db` to the UI.

---

## Architecture rules

The project uses a hexagonal (ports & adapters) layout. Keep dependencies pointing inward:

```text
ipmanager-ui ─► ipmanager-application ─► ipmanager-core
       └──────► ipmanager-infrastructure ─┘
```

- **`ipmanager-core`** — domain model, value objects and port interfaces only. No third-party or infrastructure dependencies.
- **`ipmanager-application`** — use cases and orchestration. Depend on core ports, not on concrete adapters, wherever possible.
- **`ipmanager-infrastructure`** — adapters (JDBC, Pcap4J, sockets, OS commands, file formats). Must not depend on `ipmanager-application`.
- **`ipmanager-ui`** — JavaFX views and controllers; wiring happens in `AppBootstrap`.

The Gradle module graph enforces the outer boundaries (for example, infrastructure
cannot import application classes); the rest is checked in code review.

Significant design changes need an **Architecture Decision Record** in
`docs/architecture/adr/` (copy the format of an existing ADR and use the next number).

---

## Coding conventions

- **Java 21** language features are welcome (records, sealed types, switch expressions, pattern matching, virtual threads).
- Formatting follows [`.editorconfig`](.editorconfig): UTF-8, LF line endings, 4-space indentation.
- Style rules are in [`config/checkstyle/checkstyle.xml`](config/checkstyle/checkstyle.xml). They are not yet enforced by the build, but new code should comply.
- Validate inputs at boundaries (`Objects.requireNonNull`, `Validators`), and prefer immutable value objects.
- Never build OS commands by string concatenation — pass argument lists to `ProcessBuilder`.
- Never log or print passwords, password hashes, or full query histories.
- HTML output must be escaped (see `BlockPageServer.escapeHtml`).
- Public classes get a short Javadoc describing their responsibility.

### Tests

- Every bug fix includes a test that fails without the fix.
- Every new service, parser or detector includes unit tests in the same module (`src/test/java`, mirroring the package).
- Tests must not need Administrator rights, Npcap, or Internet access. Use fakes (see `FakeDiscoveryStrategy`) and loopback sockets.
- Put test fixtures under `src/test/resources`.

---

## Branches and commits

- Branch from `main` using `feature/<short-name>`, `fix/<short-name>`, or `docs/<short-name>`.
- Write commit messages in the [Conventional Commits](https://www.conventionalcommits.org/) style already used in the history:

```text
<type>(<scope>): <imperative summary>

feat(cli): add device <ip> command for per-device inspection
fix(blocking): block observed subdomains bidirectionally
docs(readme): document configuration flags
```

Types: `feat`, `fix`, `docs`, `test`, `refactor`, `perf`, `build`, `ci`, `chore`.
Common scopes: `core`, `cli`, `dns`, `filtering`, `discovery`, `detection`, `persistence`, `blocking`, `ui`, `catalog`, `report`.

- Keep commits focused; do not mix refactoring with behaviour changes.
- Do not commit `*.db` files, build output, IDE settings, or secrets.

---

## Pull request checklist

Before opening a PR against `main`:

- [ ] `.\gradlew.bat build` passes locally
- [ ] New or changed behaviour is covered by tests
- [ ] Module dependency rules are respected
- [ ] README / `docs/` updated for user-visible changes (commands, flags, ports, catalog counts)
- [ ] `CHANGELOG.md` has an entry under **Unreleased**
- [ ] The PR description explains *what* and *why*, and links the related issue

CI (GitHub Actions) must pass, and at least one maintainer review is required before merge.
Fill in the [pull request template](.github/PULL_REQUEST_TEMPLATE.md).

---

## Extending the application catalog

1. Add rows to `ipmanager-application/src/main/resources/data/app_catalog.csv` in the form
   `domain_pattern,app_name,category`, using an existing `UsageCategory` value
   (`AI`, `SOCIAL_MEDIA`, `STREAMING`, ...).
2. Use the registrable domain (`example.com`), not a single host, unless only that host should match — rules apply to all subdomains.
3. Copy the same file to `ipmanager-infrastructure/src/main/resources/data/app_catalog.csv` so both stay identical.
4. Update the category counts in the README if they change.

---

## Licensing of contributions

By submitting a contribution you agree that it is licensed under the project's
[MIT License](LICENSE).

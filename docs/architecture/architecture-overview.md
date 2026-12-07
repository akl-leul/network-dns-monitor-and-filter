# Architecture Overview

The **Network IP Address Monitor & DNS Filtering System** is structured into four Gradle modules enforcing strict dependency boundaries:

1. `ipmanager-core`: Pure Java 21 domain models (`IPAddress`, `MacAddress`, `Subnet`, `Device`, `BlockRule`, `Alert` hierarchy), utilities (`CidrUtils`, `Validators`), and port interfaces. Zero external framework dependencies.
2. `ipmanager-application`: Use-case orchestration, filtering engine, anomaly detectors, usage analytics, security/consent services, and the interactive CLI daemon (`NetworkMonitorApplication`).
3. `ipmanager-infrastructure`: Adapters for OS ARP/ping discovery, UDP DNS proxy server, HTTP block-page server, SQLite JDBC persistence, log parsers, and CSV/PDF report exporters.
4. `ipmanager-ui`: JavaFX 21 desktop interface (`MainApp`, `AppBootstrap`, FXML views, controllers, and viewmodels).

# Component Diagram

```mermaid
flowchart LR
    UI["ipmanager-ui"] --> App["ipmanager-application"]
    App --> Core["ipmanager-core"]
    Infra["ipmanager-infrastructure"] --> Core
    App --> Infra
```

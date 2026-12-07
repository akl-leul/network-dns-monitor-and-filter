# UI Class Diagram

```mermaid
classDiagram
    class MainApp
    class AppBootstrap
    class Navigator
    class MainLayoutController
    class DashboardController
    MainApp --> AppBootstrap
    MainApp --> Navigator
    Navigator --> MainLayoutController
    Navigator --> DashboardController
```

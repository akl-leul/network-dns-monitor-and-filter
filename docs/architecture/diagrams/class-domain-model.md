# Domain Model Class Diagram

```mermaid
classDiagram
    class Device {
        +IPAddress ipAddress
        +MacAddress macAddress
        +String hostname
        +DeviceStatus status
    }
    class Alert {
        <<abstract>>
        +String id
        +AlertType type
        +AlertSeverity severity
        +acknowledge()
    }
    Alert <|-- DuplicateIpAlert
    Alert <|-- UnknownDeviceAlert
    Alert <|-- DeviceOfflineAlert
```

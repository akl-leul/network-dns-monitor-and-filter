# Packaging

## Building Distributions
Run:
```bash
gradle :ipmanager-application:distZip
gradle :ipmanager-ui:distZip
```
Archives are generated under `<module>/build/distributions/` containing launch scripts for Windows (`.bat`) and Linux/macOS.

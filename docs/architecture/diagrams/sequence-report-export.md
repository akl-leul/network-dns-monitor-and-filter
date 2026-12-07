# Report Export Sequence Diagram

```mermaid
sequenceDiagram
    Admin->>ReportService: buildNetworkAndDnsReport(subnet)
    ReportService-->>Admin: Report
    Admin->>ReportFactory: create(format)
    ReportFactory-->>Admin: Exportable (CsvReport / PdfReport)
    Admin->>Exportable: export(report, destination)
```

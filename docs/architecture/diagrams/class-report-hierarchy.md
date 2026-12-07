# Report Hierarchy Class Diagram

```mermaid
classDiagram
    class Exportable {
        <<interface>>
        +export(Report, Path)
    }
    class CsvReport
    class PdfReport
    class ReportFactory
    CsvReport ..|> Exportable
    PdfReport ..|> Exportable
    ReportFactory --> Exportable
```

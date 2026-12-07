package com.sit.ipmanager.infrastructure.report;

import com.sit.ipmanager.core.model.ReportFormat;
import com.sit.ipmanager.core.port.Exportable;
import java.util.Objects;

/** Factory returning the appropriate {@link Exportable} implementation for a {@link ReportFormat}. */
public final class ReportFactory {

    private ReportFactory() {
    }

    public static Exportable create(ReportFormat format) {
        Objects.requireNonNull(format, "format must not be null");
        return switch (format) {
            case CSV -> new CsvReport();
            case PDF -> new PdfReport();
        };
    }
}

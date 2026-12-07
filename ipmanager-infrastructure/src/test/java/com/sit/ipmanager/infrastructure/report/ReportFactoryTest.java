package com.sit.ipmanager.infrastructure.report;

import com.sit.ipmanager.core.model.ReportFormat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReportFactoryTest {

    @Test
    void createsExporterForEachFormat() {
        assertTrue(ReportFactory.create(ReportFormat.CSV) instanceof CsvReport);
        assertTrue(ReportFactory.create(ReportFormat.PDF) instanceof PdfReport);
    }
}

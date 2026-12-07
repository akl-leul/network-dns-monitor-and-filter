package com.sit.ipmanager.infrastructure.report;

import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.core.report.ReportSection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PdfReportTest {

    @Test
    void writesValidPdfHeaderAndFooter(@TempDir Path tempDir) throws Exception {
        Report report = new Report("PDF Audit", Instant.now(), List.of(
                new ReportSection("Summary", List.of("Metric", "Value"), List.of(List.of("Devices", "5")))));
        Path out = tempDir.resolve("report.pdf");
        new PdfReport().export(report, out);

        byte[] bytes = Files.readAllBytes(out);
        String text = new String(bytes);
        assertTrue(text.startsWith("%PDF-1.4"));
        assertTrue(text.contains("%%EOF"));
    }
}

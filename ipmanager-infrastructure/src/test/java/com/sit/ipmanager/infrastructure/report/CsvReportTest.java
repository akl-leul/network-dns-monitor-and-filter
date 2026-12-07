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

class CsvReportTest {

    @Test
    void writesRfc4180CsvFile(@TempDir Path tempDir) throws Exception {
        Report report = new Report("Test Report", Instant.now(), List.of(
                new ReportSection("Devices", List.of("IP", "Host"), List.of(List.of("192.168.1.10", "lab-pc")))));
        Path out = tempDir.resolve("report.csv");
        new CsvReport().export(report, out);

        String content = Files.readString(out);
        assertTrue(content.contains("Test Report"));
        assertTrue(content.contains("192.168.1.10,lab-pc"));
    }
}

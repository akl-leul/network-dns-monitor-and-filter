package com.sit.ipmanager.infrastructure.report;

import com.sit.ipmanager.core.port.Exportable;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.core.report.ReportSection;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Pure-Java PDF 1.4 report exporter rendering {@link Report} sections as readable text pages.
 */
public class PdfReport implements Exportable {

    @Override
    public void export(Report report, Path destination) throws IOException {
        Objects.requireNonNull(report, "report must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        if (destination.getParent() != null) {
            Files.createDirectories(destination.getParent());
        }
        byte[] pdfBytes = renderBytes(report);
        Files.write(destination, pdfBytes);
    }

    public byte[] renderBytes(Report report) {
        Objects.requireNonNull(report, "report must not be null");
        List<String> lines = buildLines(report);
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 10 Tf\n50 760 Td\n14 TL\n");
        int maxLines = Math.min(lines.size(), 48);
        for (int i = 0; i < maxLines; i++) {
            stream.append("(").append(escapePdfText(lines.get(i))).append(") Tj T*\n");
        }
        stream.append("ET\n");
        byte[] streamBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(out, "%PDF-1.4\n");

        offsets.add(out.size());
        writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
                + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "5 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
        out.writeBytes(streamBytes);
        writeAscii(out, "endstream\nendobj\n");

        int xrefOffset = out.size();
        writeAscii(out, "xref\n0 6\n0000000000 65535 f \n");
        for (int offset : offsets) {
            writeAscii(out, String.format("%010d 00000 n \n", offset));
        }
        writeAscii(out, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n");
        return out.toByteArray();
    }

    private List<String> buildLines(Report report) {
        List<String> lines = new ArrayList<>();
        lines.add(report.title());
        lines.add("Generated: " + report.generatedAt());
        lines.add("------------------------------------------------------------");
        for (ReportSection section : report.sections()) {
            lines.add("");
            lines.add("[" + section.title() + "]");
            if (!section.headers().isEmpty()) {
                lines.add(String.join(" | ", section.headers()));
            }
            for (List<String> row : section.rows()) {
                lines.add(String.join(" | ", row));
            }
        }
        return lines;
    }

    private String escapePdfText(String text) {
        return text.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }

    private void writeAscii(ByteArrayOutputStream out, String s) {
        out.writeBytes(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}

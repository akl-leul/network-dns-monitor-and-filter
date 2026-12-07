package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.report.Report;
import java.io.IOException;
import java.nio.file.Path;

/** Port for exporting a structured {@link Report} to a file. */
public interface Exportable {
    void export(Report report, Path destination) throws IOException;
}

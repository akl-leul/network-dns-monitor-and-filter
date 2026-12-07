package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DnsLogEntry;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Port for parsing external DNS or HTTP proxy log files into {@link DnsLogEntry} records. */
public interface LogParser {
    List<DnsLogEntry> parse(Path filePath) throws IOException;
    String formatName();
}

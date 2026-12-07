package com.sit.ipmanager.infrastructure.discovery;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OsCommandRunnerTest {

    @Test
    void runsSimpleEchoCommand() {
        OsCommandRunner runner = new OsCommandRunner();
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        List<String> cmd = windows ? List.of("cmd", "/c", "echo", "hello") : List.of("echo", "hello");
        CommandResult result = runner.run(cmd, Duration.ofSeconds(5));
        assertEquals(0, result.exitCode());
        assertTrue(result.stdout().toLowerCase().contains("hello"));
    }
}

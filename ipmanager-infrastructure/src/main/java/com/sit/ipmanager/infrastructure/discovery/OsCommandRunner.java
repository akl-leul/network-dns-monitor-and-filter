package com.sit.ipmanager.infrastructure.discovery;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Executes native OS commands with bounded timeouts and stream capture for
 * network discovery utilities.
 */
public class OsCommandRunner {

    public CommandResult run(List<String> command, Duration timeout) {
        if (command == null || command.isEmpty()) {
            throw new IllegalArgumentException("command must not be empty");
        }
        Objects.requireNonNull(timeout, "timeout must not be null");

        ProcessBuilder builder = new ProcessBuilder(command);
        try {
            Process process = builder.start();
            boolean finished = process.waitFor(Math.max(100L, timeout.toMillis()), TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new CommandResult(-1, "", "Command timed out after " + timeout.toMillis() + "ms", true);
            }
            String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            return new CommandResult(process.exitValue(), stdout, stderr, false);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new CommandResult(-1, "", "Command interrupted", false);
        } catch (IOException e) {
            return new CommandResult(-1, "", e.getMessage(), false);
        }
    }
}

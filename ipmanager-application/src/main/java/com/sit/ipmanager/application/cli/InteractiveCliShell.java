package com.sit.ipmanager.application.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Interactive REPL shell for operating the Network IP Monitor and DNS Filter
 * directly from the command line.
 */
public class InteractiveCliShell {

    private final CliCommandProcessor processor;
    private final InputStream in;
    private final PrintStream out;

    public InteractiveCliShell(CliCommandProcessor processor, InputStream in, PrintStream out) {
        this.processor = Objects.requireNonNull(processor, "processor must not be null");
        this.in = Objects.requireNonNull(in, "in must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    public InteractiveCliShell(CliCommandProcessor processor) {
        this(processor, System.in, System.out);
    }

    public void runLoop() {
        out.println("\nInteractive CLI ready. Type 'help' for commands, 'exit' to quit.");
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        while (true) {
            String user = processor.getAuthenticatedUser();
            out.print(user != null ? "ndmf (" + user + ")> " : "ndmf> ");
            out.flush();
            String line;
            try {
                line = reader.readLine();
            } catch (IOException e) {
                out.println("Input error: " + e.getMessage());
                break;
            }
            if (line == null) {
                break;
            }
            CliCommandProcessor.CommandOutcome outcome = processor.execute(line);
            if (!outcome.output().isBlank()) {
                out.println(outcome.output());
            }
            if (outcome.shouldExit()) {
                break;
            }
        }
    }
}

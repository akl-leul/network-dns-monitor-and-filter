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

    private static final String GREEN = "\u001B[92m";
    private static final String ORANGE = "\u001B[38;5;208m";
    private static final String DIM = "\u001B[90m";
    private static final String RESET = "\u001B[0m";

    public void runLoop() {
        printWelcomeBanner();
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

    private void printWelcomeBanner() {
        out.println();
        out.println(GREEN + "   _   _ " + ORANGE + "\\  " + GREEN + " ____  " + ORANGE + "\\  " + GREEN + " __  __ " + ORANGE + "\\  " + GREEN + " _____ " + ORANGE + "\\" + RESET);
        out.println(GREEN + "  | \\ | |" + ORANGE + " \\ " + GREEN + "|  _ \\ " + ORANGE + " \\ " + GREEN + "|  \\/  |" + ORANGE + " \\ " + GREEN + "|  ___|" + ORANGE + " \\" + RESET);
        out.println(GREEN + "  |  \\| |" + ORANGE + "  |" + GREEN + "| | | |" + ORANGE + "  |" + GREEN + "| |\\/| |" + ORANGE + "  |" + GREEN + "| |_   " + ORANGE + "  |" + RESET);
        out.println(GREEN + "  | |\\  |" + ORANGE + "  |" + GREEN + "| |_| |" + ORANGE + "  |" + GREEN + "| |  | |" + ORANGE + "  |" + GREEN + "|  _|  " + ORANGE + "  |" + RESET);
        out.println(GREEN + "  |_| \\_|" + ORANGE + " / " + GREEN + "|____/ " + ORANGE + " / " + GREEN + "|_|  |_|" + ORANGE + " / " + GREEN + "|_|    " + ORANGE + " /" + RESET);
        out.println(ORANGE + "   \\___\\_/   \\____/    \\___\\_/   \\__|/" + RESET);
        out.println(ORANGE + "  ==================================================" + RESET);
        out.println(GREEN + "   Network IP Monitor & DNS Filtering CLI" + DIM + " (v0.1.0)" + RESET);
        out.println(DIM + "   Type " + ORANGE + "'help'" + DIM + " for commands, " + GREEN + "'login <user> <pass>'" + DIM + " to sign in, " + ORANGE + "'exit'" + DIM + " to quit." + RESET);
        out.println();
    }
}

package com.sit.ipmanager.application.cli;

import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DnsQuery;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Interactive two-column REPL shell:
 * Left column shows live DNS log activity; right column shows numbered devices,
 * selected device details, command output, and the interactive prompt.
 */
public class InteractiveCliShell {

    private static final String GREEN = "\u001B[92m";
    private static final String ORANGE = "\u001B[38;5;208m";
    private static final String DIM = "\u001B[90m";
    private static final String RESET = "\u001B[0m";
    private static final int LEFT_WIDTH = 52;
    private static final int RIGHT_WIDTH = 56;
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private final CliCommandProcessor processor;
    private final InputStream in;
    private final PrintStream out;
    private final Object renderLock = new Object();
    private volatile String lastOutput = "Type 'help' for commands or 'devices [1]' to inspect a device.";
    private volatile boolean running = true;

    public InteractiveCliShell(CliCommandProcessor processor, InputStream in, PrintStream out) {
        this.processor = Objects.requireNonNull(processor, "processor must not be null");
        this.in = Objects.requireNonNull(in, "in must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    public InteractiveCliShell(CliCommandProcessor processor) {
        this(processor, System.in, System.out);
    }

    public void runLoop() {
        ScheduledExecutorService refresher = null;
        if (System.console() != null) {
            refresher = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "ndmf-live-feed");
                t.setDaemon(true);
                return t;
            });
            refresher.scheduleAtFixedRate(this::refreshLeftPaneIfIdle, 2, 2, TimeUnit.SECONDS);
        }

        renderScreen();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        try {
            while (running) {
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
                if (outcome.shouldExit()) {
                    running = false;
                    synchronized (renderLock) {
                        out.println("\n" + ORANGE + outcome.output() + RESET);
                    }
                    break;
                }
                if (!outcome.output().isBlank()) {
                    lastOutput = outcome.output();
                }
                renderScreen();
            }
        } finally {
            running = false;
            if (refresher != null) {
                refresher.shutdownNow();
            }
        }
    }

    private void refreshLeftPaneIfIdle() {
        if (!running) {
            return;
        }
        synchronized (renderLock) {
            List<String> leftLines = buildLeftColumn();
            out.print("\u001B[s"); // save cursor
            int startRow = 11;
            for (int i = 0; i < leftLines.size(); i++) {
                out.print("\u001B[" + (startRow + i) + ";1H");
                out.print(leftLines.get(i));
            }
            out.print("\u001B[u"); // restore cursor
            out.flush();
        }
    }

    private void renderScreen() {
        synchronized (renderLock) {
            if (System.console() != null) {
                out.print("\u001B[2J\u001B[H");
            }
            printWelcomeBanner();
            List<String> left = buildLeftColumn();
            List<String> right = buildRightColumn();
            int rows = Math.max(left.size(), right.size());

            out.println(GREEN + padRight("LIVE DNS LOGS (who accesses what)", LEFT_WIDTH)
                    + ORANGE + " | "
                    + GREEN + "INTERACTIVE CONTROL (" + processor.getActiveSubnet().getCidr() + ")" + RESET);
            out.println(DIM + "-".repeat(LEFT_WIDTH) + "-+-" + "-".repeat(RIGHT_WIDTH) + RESET);

            for (int i = 0; i < rows; i++) {
                String l = i < left.size() ? left.get(i) : padRight("", LEFT_WIDTH);
                String r = i < right.size() ? right.get(i) : "";
                out.println(l + ORANGE + " | " + RESET + r);
            }
            out.println(DIM + "-".repeat(LEFT_WIDTH) + "-+-" + "-".repeat(RIGHT_WIDTH) + RESET);
            printPrompt();
        }
    }

    private List<String> buildLeftColumn() {
        List<String> lines = new ArrayList<>();
        List<DnsQuery> queries = processor.getLiveQueries(14);
        if (queries.isEmpty()) {
            lines.add(padRight("(no live DNS queries yet)", LEFT_WIDTH));
            lines.add(padRight("Waiting for client DNS traffic...", LEFT_WIDTH));
        } else {
            for (DnsQuery q : queries) {
                String time = TIME_FMT.format(q.getTimestamp());
                String tag = q.isBlocked() ? "BLK" : "OK ";
                String raw = time + " " + q.getClientIp() + " " + tag + " " + q.getDomain();
                String color = q.isBlocked() ? ORANGE : GREEN;
                lines.add(color + padRight(raw, LEFT_WIDTH) + RESET);
            }
        }
        while (lines.size() < 12) {
            lines.add(padRight("", LEFT_WIDTH));
        }
        return lines;
    }

    private List<String> buildRightColumn() {
        List<String> lines = new ArrayList<>();
        List<Device> devices = processor.getTrackedDevices();
        Device selected = processor.getSelectedDevice();

        lines.add(ORANGE + "Devices (use 'devices [1]' to select):" + RESET);
        if (devices.isEmpty()) {
            lines.add("  (no tracked devices)");
        } else {
            for (int i = 0; i < Math.min(devices.size(), 5); i++) {
                Device d = devices.get(i);
                boolean isSel = selected != null && selected.getMacAddress().equals(d.getMacAddress());
                String prefix = isSel ? GREEN + "*[" + (i + 1) + "] " : " [" + (i + 1) + "] ";
                String host = d.getHostname().isBlank() ? d.getMacAddress().toString() : d.getHostname();
                lines.add(truncate(prefix + d.getIpAddress() + " (" + host + ")" + RESET, RIGHT_WIDTH + 10));
            }
        }
        lines.add("");
        lines.add(ORANGE + "Command Output:" + RESET);
        for (String outLine : lastOutput.split("\\R")) {
            lines.add(truncate(outLine, RIGHT_WIDTH));
        }
        return lines;
    }

    private void printPrompt() {
        String user = processor.getAuthenticatedUser();
        out.print(user != null
                ? GREEN + "ndmf" + ORANGE + " (" + user + ")> " + RESET
                : GREEN + "ndmf" + ORANGE + "> " + RESET);
        out.flush();
    }

    private static String padRight(String text, int width) {
        String clean = text == null ? "" : text;
        if (clean.length() > width) {
            return clean.substring(0, width - 3) + "...";
        }
        return clean + " ".repeat(width - clean.length());
    }

    private static String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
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

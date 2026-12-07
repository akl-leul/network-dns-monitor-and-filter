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
 * Fullscreen-aware two-column REPL shell:
 * Left column shows live DNS log activity; right column shows numbered devices,
 * selected device details, command output, and the interactive prompt inside the right pane.
 */
public class InteractiveCliShell {

    private static final String GREEN = "\u001B[92m";
    private static final String ORANGE = "\u001B[38;5;208m";
    private static final String DIM = "\u001B[90m";
    private static final String RESET = "\u001B[0m";
    private static final int LEFT_WIDTH = 122;
    private static final int RIGHT_WIDTH = 58;
    private static final int RIGHT_COL_START = LEFT_WIDTH + 4; // after " | "
    private static final int PANE_ROWS = 22;
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private final CliCommandProcessor processor;
    private final InputStream in;
    private final PrintStream out;
    private final Object renderLock = new Object();
    private volatile String lastOutput = "Type 'help' for commands or 'devices [1]' to inspect a device.";
    private volatile boolean running = true;
    private volatile int bodyStartRow = 18;
    private volatile int promptRow = 40;

    public InteractiveCliShell(CliCommandProcessor processor, InputStream in, PrintStream out) {
        this.processor = Objects.requireNonNull(processor, "processor must not be null");
        this.in = Objects.requireNonNull(in, "in must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    public InteractiveCliShell(CliCommandProcessor processor) {
        this(processor, System.in, System.out);
    }

    public void runLoop() {
        ScheduledExecutorService refresher = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ndmf-live-feed");
            t.setDaemon(true);
            return t;
        });
        refresher.scheduleAtFixedRate(this::refreshLeftPaneIfIdle, 2, 2, TimeUnit.SECONDS);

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
                        out.print("\u001B[" + (bodyStartRow + PANE_ROWS + 1) + ";1H\n" + ORANGE + outcome.output() + RESET + "\n");
                        out.flush();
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
            refresher.shutdownNow();
        }
    }

    private void refreshLeftPaneIfIdle() {
        if (!running) {
            return;
        }
        synchronized (renderLock) {
            List<String> leftLines = buildLeftColumn();
            out.print("\u001B[s"); // save cursor at right-pane prompt
            for (int i = 0; i < leftLines.size(); i++) {
                out.print("\u001B[" + (bodyStartRow + i) + ";1H");
                out.print(leftLines.get(i));
            }
            out.print("\u001B[u"); // restore cursor to right-pane prompt
            out.flush();
        }
    }

    private void renderScreen() {
        synchronized (renderLock) {
            out.print("\u001B[2J\u001B[H");
            printWelcomeBanner();
            int deviceRows = printDevicesBannerTable();
            this.bodyStartRow = 13 + deviceRows;

            List<String> left = buildLeftColumn();
            List<String> right = buildRightColumn();

            String filterTag = processor.getLiveFeedFilter().isBlank() ? "" : " [filter: " + processor.getLiveFeedFilter() + "]";
            String scrollTag = processor.getLiveFeedOffset() > 0 ? " [offset: " + processor.getLiveFeedOffset() + "]" : "";
            out.println(GREEN + padRight("LIVE DNS & APP FEED" + filterTag + scrollTag + " ('up'/'down'/'top')", LEFT_WIDTH)
                    + ORANGE + " | "
                    + GREEN + "INTERACTIVE CONTROL (" + processor.getActiveSubnet().getCidr() + ")" + RESET);
            out.println(DIM + "-".repeat(LEFT_WIDTH) + "-+-" + "-".repeat(RIGHT_WIDTH) + RESET);

            for (int i = 0; i < PANE_ROWS; i++) {
                String l = i < left.size() ? left.get(i) : padRight("", LEFT_WIDTH);
                String r = i < right.size() ? right.get(i) : "";
                out.println(l + ORANGE + " | " + RESET + r);
            }
            out.println(DIM + "-".repeat(LEFT_WIDTH) + "-+-" + "-".repeat(RIGHT_WIDTH) + RESET);

            // Fixed prompt row inside the right column so output never overlaps it
            this.promptRow = bodyStartRow + PANE_ROWS;
            out.print("\u001B[" + promptRow + ";" + RIGHT_COL_START + "H\u001B[K");
            printPrompt();
        }
    }

    private int printDevicesBannerTable() {
        int fullWidth = LEFT_WIDTH + 3 + RIGHT_WIDTH;
        List<Device> devices = processor.getTrackedDevices();
        Device selected = processor.getSelectedDevice();

        out.println(ORANGE + "CONNECTED DEVICES (use 'devices [1]' to inspect)" + RESET);
        out.println(GREEN + String.format("%-4s | %-15s | %-17s | %-34s | %-10s",
                "#", "IP Address", "MAC Address", "Hostname", "Status") + RESET);
        out.println(DIM + "-".repeat(fullWidth) + RESET);

        int printed = 3;
        if (devices.isEmpty()) {
            out.println("  (no tracked devices in " + processor.getActiveSubnet().getCidr() + ")");
            printed++;
        } else {
            int maxShow = Math.min(devices.size(), 5);
            for (int i = 0; i < maxShow; i++) {
                Device d = devices.get(i);
                boolean isSel = selected != null && selected.getMacAddress().equals(d.getMacAddress());
                String idx = (isSel ? "*" : " ") + "[" + (i + 1) + "]";
                String host = d.getHostname().isBlank() ? "-" : padOrFit(d.getHostname(), 34);
                String color = isSel ? GREEN : RESET;
                out.println(color + String.format("%-4s | %-15s | %-17s | %-34s | %-10s",
                        idx, d.getIpAddress(), d.getMacAddress(), host, d.getStatus()) + RESET);
                printed++;
            }
        }
        out.println(DIM + "-".repeat(fullWidth) + RESET);
        return printed + 1;
    }

    private List<String> buildLeftColumn() {
        List<String> lines = new ArrayList<>();
        String header = String.format("%-8s | %-15s | %-16s | %-17s | %-28s | %-11s | %-7s",
                "Time", "IP", "Device", "MAC", "Content", "App", "Status");
        lines.add(ORANGE + padRight(header, LEFT_WIDTH) + RESET);
        lines.add(DIM + padRight("-".repeat(8) + "-+-" + "-".repeat(15) + "-+-" + "-".repeat(16)
                + "-+-" + "-".repeat(17) + "-+-" + "-".repeat(28) + "-+-" + "-".repeat(11)
                + "-+-" + "-".repeat(7), LEFT_WIDTH) + RESET);

        List<DnsQuery> queries = processor.getLiveQueries(PANE_ROWS);
        if (queries.isEmpty()) {
            lines.add(padRight("(no live DNS queries yet)", LEFT_WIDTH));
            lines.add(DIM + padRight(processor.getCaptureStatus(), LEFT_WIDTH) + RESET);
            lines.add(DIM + padRight("Install Npcap (npcap.com) for automatic port 53,", LEFT_WIDTH) + RESET);
            lines.add(DIM + padRight("or use 'log-add <ip> <domain>' to test live.", LEFT_WIDTH) + RESET);
        } else {
            for (DnsQuery q : queries) {
                if (lines.size() >= PANE_ROWS) {
                    break;
                }
                String time = TIME_FMT.format(q.getTimestamp());
                String ip = q.getClientIp().toString();
                String dev = padOrFit(processor.resolveDeviceNameForIp(q.getClientIp()), 16);
                String mac = processor.resolveMacForIp(q.getClientIp());
                String app = processor.resolveAppName(q.getDomain());
                String appCol = app.equalsIgnoreCase(q.getDomain()) ? "-" : app;
                String tag = q.isBlocked() ? "BLOCKED" : "ALLOWED";
                String color = q.isBlocked() ? ORANGE : GREEN;

                List<String> contentChunks = wrapText(q.getDomain(), 28);
                for (int c = 0; c < contentChunks.size(); c++) {
                    if (lines.size() >= PANE_ROWS) {
                        break;
                    }
                    String row = c == 0
                            ? String.format("%-8s | %-15s | %-16s | %-17s | %-28s | %-11s | %-7s",
                                    time, ip, dev, mac, contentChunks.get(c), padOrFit(appCol, 11), tag)
                            : String.format("%-8s | %-15s | %-16s | %-17s | %-28s | %-11s | %-7s",
                                    "", "", "", "", contentChunks.get(c), "", "");
                    lines.add(color + padRight(row, LEFT_WIDTH) + RESET);
                }
            }
        }
        while (lines.size() < PANE_ROWS) {
            lines.add(padRight("", LEFT_WIDTH));
        }
        return lines;
    }

    private static String padOrFit(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max);
    }

    private List<String> buildRightColumn() {
        List<String> lines = new ArrayList<>();
        var interfaces = processor.getAvailableInterfaces();
        String activeCidr = processor.getActiveSubnet().getCidr();
        lines.add(ORANGE + "Networks (use 'subnet [1]' to switch):" + RESET);
        if (interfaces.isEmpty()) {
            lines.add("  (no active interfaces)");
        } else {
            for (int i = 0; i < Math.min(interfaces.size(), 4); i++) {
                var info = interfaces.get(i);
                boolean isActive = activeCidr.equals(info.subnet().getCidr());
                String prefix = isActive ? GREEN + "*[" + (i + 1) + "] " : " [" + (i + 1) + "] ";
                lines.add(prefix + info.subnet().getCidr() + " (" + info.localIp() + ")" + RESET);
            }
        }
        lines.add("");
        lines.add(ORANGE + "Command Output:" + RESET);
        for (String outLine : lastOutput.split("\\R")) {
            for (String wrapped : wrapText(outLine, RIGHT_WIDTH)) {
                if (lines.size() >= PANE_ROWS - 1) {
                    break;
                }
                lines.add(wrapped);
            }
        }
        while (lines.size() < PANE_ROWS - 1) {
            lines.add("");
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
        if (clean.length() >= width) {
            return clean.substring(0, width);
        }
        return clean + " ".repeat(width - clean.length());
    }

    private static List<String> wrapText(String text, int width) {
        if (text == null || text.isEmpty()) {
            return List.of("");
        }
        List<String> out = new ArrayList<>();
        int idx = 0;
        while (idx < text.length()) {
            int end = Math.min(idx + width, text.length());
            out.add(text.substring(idx, end));
            idx = end;
        }
        return out;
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
